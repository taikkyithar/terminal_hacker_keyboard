package com.keygrid.ime.ime

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import com.keygrid.ime.data.KeygridStore
import com.keygrid.ime.ui.MainActivity

/**
 * Keygrid soft keyboard. Characters are committed as text; navigation and
 * editing keys are sent as key events so terminal emulators receive the
 * meta state. Ctrl and Alt follow terminal conventions by default: Ctrl+key
 * commits the raw control character, Alt+key commits ESC then the character.
 */
class KeygridImeService : InputMethodService() {

    private lateinit var store: KeygridStore

    private var rootView: LinearLayout? = null
    private var extraBarScroll: HorizontalScrollView? = null
    private var extraBarPanel: KeyPanelView? = null
    private var mainPanel: KeyPanelView? = null
    private var contentFrame: FrameLayout? = null
    private var snippetPanel: SnippetPanelView? = null

    private var layer: Layer = Layer.ALPHA
    private val mods = mutableMapOf(
        Mod.CTRL to ModState.OFF,
        Mod.ALT to ModState.OFF,
        Mod.SHIFT to ModState.OFF,
    )

    private val charMap: KeyCharacterMap by lazy {
        KeyCharacterMap.load(KeyCharacterMap.VIRTUAL_KEYBOARD)
    }

    private val prefsListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> applySettings() }

    override fun onCreate() {
        super.onCreate()
        store = KeygridStore(this)
        store.registerListener(prefsListener)
    }

    override fun onDestroy() {
        store.unregisterListener(prefsListener)
        super.onDestroy()
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    // ---------------------------------------------------------------- views

    override fun onCreateInputView(): View {
        val density = resources.displayMetrics.density

        val extraPanel = KeyPanelView(this).apply {
            modStateProvider = { mods[it] ?: ModState.OFF }
            onKey = ::handleKey
        }
        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(KeyTheme.background)
            addView(
                extraPanel,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )
        }

        val divider = View(this).apply { setBackgroundColor(KeyTheme.outlineVariant) }

        val panel = KeyPanelView(this).apply {
            modStateProvider = { mods[it] ?: ModState.OFF }
            onKey = ::handleKey
        }

        val frame = FrameLayout(this).apply {
            addView(
                panel,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(KeyTheme.background)
            addView(
                scroll,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )
            addView(
                divider,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    maxOf(1, (density).toInt()),
                ),
            )
            addView(
                frame,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )
        }

        rootView = root
        extraBarScroll = scroll
        extraBarPanel = extraPanel
        mainPanel = panel
        contentFrame = frame

        applySettings()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        layer = Layer.ALPHA
        mods.keys.forEach { mods[it] = ModState.OFF }
        closeSnippets()
        applySettings()
    }

    private fun applySettings() {
        val density = resources.displayMetrics.density
        val rowHeight = (store.keyHeightDp * density).toInt()

        mainPanel?.apply {
            rowHeightPx = rowHeight
            longPressMs = store.longPressMs
            hapticsEnabled = store.haptics
            rows = Layouts.rows(layer)
            refresh()
        }

        extraBarPanel?.apply {
            rowHeightPx = (rowHeight * 0.76f).toInt()
            fixedKeyWidthPx = (54 * density).toInt()
            longPressMs = store.longPressMs
            hapticsEnabled = store.haptics
            rows = listOf(store.extraBar.mapNotNull { Catalog.key(it) })
            refresh()
        }

        extraBarScroll?.visibility = if (store.showExtraBar) View.VISIBLE else View.GONE
    }

    private fun renderLayer() {
        mainPanel?.apply {
            rows = Layouts.rows(layer)
            refresh()
        }
    }

    // --------------------------------------------------------------- input

    private fun handleKey(key: KeyDef, action: KeyAction) {
        val ic = currentInputConnection
        when (action) {
            is KeyAction.Noop -> Unit
            is KeyAction.Toggle -> cycleMod(action.mod)
            is KeyAction.SwitchLayer -> {
                layer = if (layer == action.layer) Layer.ALPHA else action.layer
                renderLayer()
            }

            is KeyAction.Text -> commitChar(ic, action.text)
            is KeyAction.Raw -> {
                ic?.commitText(action.text, 1)
                clearOneShots()
            }

            is KeyAction.Code -> sendCode(ic, action.keyCode)
            KeyAction.Space -> commitChar(ic, " ")
            KeyAction.Backspace -> {
                if (mods[Mod.CTRL] != ModState.OFF) {
                    ic?.commitText("\u0017", 1) // kill previous word
                    clearOneShots()
                } else {
                    sendCode(ic, KeyEvent.KEYCODE_DEL)
                }
            }

            KeyAction.Enter -> sendEnter(ic)
            KeyAction.Snippets -> toggleSnippets()
            KeyAction.SwitchIme -> showImePicker()
            KeyAction.HideKeyboard -> requestHideSelf(0)
            KeyAction.Settings -> openSettings()
        }
        mainPanel?.invalidate()
        extraBarPanel?.invalidate()
    }

    private fun cycleMod(mod: Mod) {
        mods[mod] = when (mods[mod]) {
            ModState.OFF -> ModState.ONE_SHOT
            ModState.ONE_SHOT -> ModState.LOCKED
            else -> ModState.OFF
        }
    }

    private fun active(mod: Mod) = mods[mod] != ModState.OFF

    private fun clearOneShots() {
        mods.keys.forEach { if (mods[it] == ModState.ONE_SHOT) mods[it] = ModState.OFF }
    }

    private fun metaState(): Int {
        var meta = 0
        if (active(Mod.CTRL)) meta = meta or KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON
        if (active(Mod.ALT)) meta = meta or KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON
        if (active(Mod.SHIFT)) meta = meta or KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON
        return meta
    }

    private fun commitChar(ic: InputConnection?, raw: String) {
        if (ic == null) return
        var text = raw
        if (active(Mod.SHIFT)) text = text.uppercase()

        val first = text.firstOrNull()
        if (active(Mod.CTRL) && first != null) {
            if (store.ctrlAsControlChar) {
                val control = controlChar(first)
                if (control != null) {
                    ic.commitText(control.toString(), 1)
                    clearOneShots()
                    return
                }
            } else {
                sendCharAsEvent(ic, first, metaState())
                clearOneShots()
                return
            }
        }

        if (active(Mod.ALT) && store.altAsEscPrefix) {
            ic.commitText("\u001B", 1)
        } else if (active(Mod.ALT) && first != null) {
            sendCharAsEvent(ic, first, metaState())
            clearOneShots()
            return
        }

        ic.commitText(text, 1)
        clearOneShots()
    }

    /** ASCII control code for a key, as a terminal expects from Ctrl+key. */
    private fun controlChar(c: Char): Char? = when {
        c in 'a'..'z' -> (c - 'a' + 1).toChar()
        c in 'A'..'Z' -> (c - 'A' + 1).toChar()
        c == '@' || c == ' ' -> '\u0000'
        c == '[' -> '\u001B'
        c == '\\' -> '\u001C'
        c == ']' -> '\u001D'
        c == '^' || c == '6' -> '\u001E'
        c == '_' || c == '-' || c == '/' -> '\u001F'
        c == '?' -> '\u007F'
        else -> null
    }

    private fun sendCharAsEvent(ic: InputConnection, c: Char, meta: Int) {
        val events = charMap.getEvents(charArrayOf(c))
        if (events == null) {
            ic.commitText(c.toString(), 1)
            return
        }
        events.forEach { e ->
            ic.sendKeyEvent(
                KeyEvent(
                    e.downTime, e.eventTime, e.action, e.keyCode,
                    e.repeatCount, e.metaState or meta,
                ),
            )
        }
    }

    private fun sendCode(ic: InputConnection?, keyCode: Int) {
        if (ic == null) return
        val meta = metaState()
        val now = SystemClock.uptimeMillis()
        ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, meta))
        ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0, meta))
        clearOneShots()
    }

    private fun sendEnter(ic: InputConnection?) {
        if (ic == null) return
        val info = currentInputEditorInfo
        val editorAction = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val noEnterAction =
            (info?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) ?: 0) != 0
        val hasAction = editorAction != EditorInfo.IME_ACTION_NONE &&
            editorAction != EditorInfo.IME_ACTION_UNSPECIFIED
        if (hasAction && !noEnterAction && !active(Mod.CTRL) && !active(Mod.ALT)) {
            ic.performEditorAction(editorAction)
            clearOneShots()
        } else {
            sendCode(ic, KeyEvent.KEYCODE_ENTER)
        }
    }

    // ------------------------------------------------------------- panels

    private fun toggleSnippets() {
        if (snippetPanel != null) closeSnippets() else openSnippets()
    }

    private fun openSnippets() {
        val frame = contentFrame ?: return
        val panel = SnippetPanelView(
            context = this,
            onPick = { snippet ->
                currentInputConnection?.commitText(snippet.body, 1)
                closeSnippets()
            },
            onClose = { closeSnippets() },
        )
        panel.submit(store.snippets)
        val height = (mainPanel?.height ?: 0).takeIf { it > 0 }
            ?: (store.keyHeightDp * 4 * resources.displayMetrics.density).toInt()
        frame.addView(panel, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height))
        snippetPanel = panel
        mainPanel?.visibility = View.INVISIBLE
    }

    private fun closeSnippets() {
        val panel = snippetPanel ?: return
        contentFrame?.removeView(panel)
        snippetPanel = null
        mainPanel?.visibility = View.VISIBLE
    }

    private fun showImePicker() {
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
    }

    private fun openSettings() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
