package com.keygrid.ime.ime

import android.util.Base64
import android.view.KeyEvent

/** One assignable action, as listed in the extra-bar editor. */
data class CatalogEntry(val id: String, val label: String, val group: String, val key: KeyDef)

/**
 * The id-addressable set of actions an extra-bar slot can hold. Slots are
 * persisted as ids, so a stored bar survives layout changes.
 */
object Catalog {

    const val GROUP_TERMINAL = "Terminal"
    const val GROUP_NAV = "Navigation"
    const val GROUP_SYMBOL = "Symbols"
    const val GROUP_CHORD = "Chords"
    const val GROUP_FN = "Function"
    const val GROUP_ACTION = "Actions"

    private fun entry(
        id: String,
        label: String,
        group: String,
        action: KeyAction,
        style: KeyStyle = KeyStyle.SPECIAL,
        repeatable: Boolean = false,
    ) = CatalogEntry(id, label, group, KeyDef(id, label, action, style = style, repeatable = repeatable))

    private fun symbol(c: String) =
        CatalogEntry("ch:$c", c, GROUP_SYMBOL, KeyDef("ch:$c", c, KeyAction.Text(c)))

    private fun chord(label: String, code: Char, note: String) = CatalogEntry(
        id = "chord:$label",
        label = "$label  $note",
        group = GROUP_CHORD,
        key = KeyDef("chord:$label", label, KeyAction.Raw(code.toString()), style = KeyStyle.SPECIAL),
    )

    val entries: List<CatalogEntry> = buildList {
        add(entry("key:esc", "ESC", GROUP_TERMINAL, KeyAction.Raw("\u001B")))
        add(entry("key:tab", "TAB", GROUP_TERMINAL, KeyAction.Raw("\t")))
        add(entry("mod:ctrl", "CTRL", GROUP_TERMINAL, KeyAction.Toggle(Mod.CTRL), KeyStyle.MODIFIER))
        add(entry("mod:alt", "ALT", GROUP_TERMINAL, KeyAction.Toggle(Mod.ALT), KeyStyle.MODIFIER))
        add(entry("mod:shift", "SHIFT", GROUP_TERMINAL, KeyAction.Toggle(Mod.SHIFT), KeyStyle.MODIFIER))
        add(entry("key:enter", "ENTER", GROUP_TERMINAL, KeyAction.Enter))
        add(entry("key:bksp", "DEL", GROUP_TERMINAL, KeyAction.Backspace, repeatable = true))

        add(entry("key:arrow${KeyEvent.KEYCODE_DPAD_LEFT}", "◀", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_DPAD_LEFT), repeatable = true))
        add(entry("key:arrow${KeyEvent.KEYCODE_DPAD_DOWN}", "▼", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_DPAD_DOWN), repeatable = true))
        add(entry("key:arrow${KeyEvent.KEYCODE_DPAD_UP}", "▲", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_DPAD_UP), repeatable = true))
        add(entry("key:arrow${KeyEvent.KEYCODE_DPAD_RIGHT}", "▶", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_DPAD_RIGHT), repeatable = true))
        add(entry("key:home", "HOME", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_MOVE_HOME)))
        add(entry("key:end", "END", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_MOVE_END)))
        add(entry("key:pgup", "PGUP", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_PAGE_UP), repeatable = true))
        add(entry("key:pgdn", "PGDN", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_PAGE_DOWN), repeatable = true))
        add(entry("key:ins", "INS", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_INSERT)))
        add(entry("key:fdel", "FDEL", GROUP_NAV, KeyAction.Code(KeyEvent.KEYCODE_FORWARD_DEL), repeatable = true))

        listOf("|", "~", "/", "\\", "-", "_", "+", "=", "*", "&", "^", "%", "$", "#", "@", "!",
            ":", ";", "'", "\"", "`", "?", ",", ".", "<", ">", "(", ")", "[", "]", "{", "}")
            .forEach { add(symbol(it)) }

        add(chord("^C", '\u0003', "interrupt"))
        add(chord("^D", '\u0004', "eof"))
        add(chord("^Z", '\u001A', "suspend"))
        add(chord("^L", '\u000C', "clear"))
        add(chord("^A", '\u0001', "line start"))
        add(chord("^E", '\u0005', "line end"))
        add(chord("^K", '\u000B', "kill to end"))
        add(chord("^U", '\u0015', "kill line"))
        add(chord("^W", '\u0017', "kill word"))
        add(chord("^R", '\u0012', "history search"))
        add(chord("^B", '\u0002', "tmux prefix"))

        (1..12).forEach { n ->
            add(entry("fn:$n", "F$n", GROUP_FN, KeyAction.Code(KeyEvent.KEYCODE_F1 + n - 1)))
        }

        add(entry("act:snippets", "SNIP", GROUP_ACTION, KeyAction.Snippets))
        add(entry("act:ime", "IME", GROUP_ACTION, KeyAction.SwitchIme))
        add(entry("act:hide", "HIDE", GROUP_ACTION, KeyAction.HideKeyboard))
        add(entry("act:settings", "CFG", GROUP_ACTION, KeyAction.Settings))
        add(entry("layer:sym", "?123", GROUP_ACTION, KeyAction.SwitchLayer(Layer.SYMBOL)))
        add(entry("layer:fn", "FN", GROUP_ACTION, KeyAction.SwitchLayer(Layer.FN)))
    }

    private val byId: Map<String, CatalogEntry> = entries.associateBy { it.id }

    /** Encode a user-defined literal sequence as a slot id. */
    fun customId(label: String, text: String): String =
        "custom:" + b64(label) + ":" + b64(text)

    fun isCustom(id: String) = id.startsWith("custom:")

    fun customParts(id: String): Pair<String, String>? {
        if (!isCustom(id)) return null
        val parts = id.split(":")
        if (parts.size != 3) return null
        return unb64(parts[1]) to unb64(parts[2])
    }

    private fun b64(s: String) =
        Base64.encodeToString(s.toByteArray(Charsets.UTF_8), Base64.NO_WRAP or Base64.URL_SAFE)

    private fun unb64(s: String) =
        String(Base64.decode(s, Base64.NO_WRAP or Base64.URL_SAFE), Charsets.UTF_8)

    /** Resolve a stored slot id to a keycap, or null if the id is unknown. */
    fun key(id: String): KeyDef? {
        customParts(id)?.let { (label, text) ->
            return KeyDef(id, label, KeyAction.Raw(text), style = KeyStyle.SPECIAL)
        }
        return byId[id]?.key
    }

    fun label(id: String): String =
        customParts(id)?.first ?: byId[id]?.label ?: "Unassigned"

    val DEFAULT_EXTRA_BAR: List<String> = listOf(
        "key:esc", "key:tab", "mod:ctrl", "mod:alt",
        "key:arrow${KeyEvent.KEYCODE_DPAD_LEFT}",
        "key:arrow${KeyEvent.KEYCODE_DPAD_DOWN}",
        "key:arrow${KeyEvent.KEYCODE_DPAD_UP}",
        "key:arrow${KeyEvent.KEYCODE_DPAD_RIGHT}",
        "ch:|", "ch:~", "ch:/", "ch:-",
        "key:home", "key:end", "key:pgup", "key:pgdn",
        "chord:^C", "act:snippets",
    )
}
