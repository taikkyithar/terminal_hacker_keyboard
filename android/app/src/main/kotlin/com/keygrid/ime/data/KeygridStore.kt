package com.keygrid.ime.data

import android.content.Context
import android.content.SharedPreferences
import com.keygrid.ime.ime.Catalog
import org.json.JSONArray

/**
 * Single store shared by the IME service and the settings UI. Both run in the
 * same process, so a change listener is enough to keep the keyboard live.
 */
class KeygridStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var keyHeightDp: Int
        get() = prefs.getInt(KEY_HEIGHT, 52)
        set(v) = prefs.edit().putInt(KEY_HEIGHT, v.coerceIn(36, 80)).apply()

    var haptics: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(v) = prefs.edit().putBoolean(KEY_HAPTICS, v).apply()

    var longPressMs: Int
        get() = prefs.getInt(KEY_LONG_PRESS, 320)
        set(v) = prefs.edit().putInt(KEY_LONG_PRESS, v.coerceIn(150, 800)).apply()

    var showExtraBar: Boolean
        get() = prefs.getBoolean(KEY_EXTRA_BAR_ON, true)
        set(v) = prefs.edit().putBoolean(KEY_EXTRA_BAR_ON, v).apply()

    /** true: Ctrl+key commits the raw control character (terminal). false: send a meta key event. */
    var ctrlAsControlChar: Boolean
        get() = prefs.getBoolean(KEY_CTRL_MODE, true)
        set(v) = prefs.edit().putBoolean(KEY_CTRL_MODE, v).apply()

    /** true: Alt+key commits ESC then the character, as terminals expect for Meta. */
    var altAsEscPrefix: Boolean
        get() = prefs.getBoolean(KEY_ALT_MODE, true)
        set(v) = prefs.edit().putBoolean(KEY_ALT_MODE, v).apply()

    var extraBar: List<String>
        get() {
            val raw = prefs.getString(KEY_EXTRA_BAR, null) ?: return Catalog.DEFAULT_EXTRA_BAR
            return runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { arr.getString(it) }
            }.getOrDefault(Catalog.DEFAULT_EXTRA_BAR)
        }
        set(v) {
            val arr = JSONArray()
            v.forEach { arr.put(it) }
            prefs.edit().putString(KEY_EXTRA_BAR, arr.toString()).apply()
        }

    var snippets: List<Snippet>
        get() = if (prefs.contains(KEY_SNIPPETS)) {
            Snippet.listFromJson(prefs.getString(KEY_SNIPPETS, null))
        } else {
            Snippet.DEFAULTS
        }
        set(v) = prefs.edit().putString(KEY_SNIPPETS, Snippet.listToJson(v)).apply()

    fun resetExtraBar() = prefs.edit().remove(KEY_EXTRA_BAR).apply()

    fun registerListener(l: SharedPreferences.OnSharedPreferenceChangeListener) =
        prefs.registerOnSharedPreferenceChangeListener(l)

    fun unregisterListener(l: SharedPreferences.OnSharedPreferenceChangeListener) =
        prefs.unregisterOnSharedPreferenceChangeListener(l)

    companion object {
        private const val FILE = "keygrid"
        private const val KEY_HEIGHT = "key_height_dp"
        private const val KEY_HAPTICS = "haptics"
        private const val KEY_LONG_PRESS = "long_press_ms"
        private const val KEY_EXTRA_BAR_ON = "extra_bar_on"
        private const val KEY_EXTRA_BAR = "extra_bar"
        private const val KEY_CTRL_MODE = "ctrl_as_control_char"
        private const val KEY_ALT_MODE = "alt_as_esc_prefix"
        private const val KEY_SNIPPETS = "snippets"
    }
}
