package com.keygrid.ime.ime

import android.view.KeyEvent

/**
 * Static key planes. Every row is weighted to a total of 10 units so the
 * grid stays square-aligned at any width.
 */
object Layouts {

    private fun ch(c: String, sub: String? = null): KeyDef = KeyDef(
        id = "ch:$c",
        label = c,
        action = KeyAction.Text(c),
        sub = sub,
        longAction = sub?.let { KeyAction.Text(it) },
    )

    private fun gap(weight: Float) =
        KeyDef("gap", "", KeyAction.Noop, weight = weight, style = KeyStyle.NORMAL)

    private fun special(
        id: String,
        label: String,
        action: KeyAction,
        weight: Float = 1f,
        repeatable: Boolean = false,
        style: KeyStyle = KeyStyle.SPECIAL,
        mono: Boolean = true,
    ) = KeyDef(id, label, action, weight = weight, style = style, repeatable = repeatable, mono = mono)

    val CTRL = special("mod:ctrl", "CTRL", KeyAction.Toggle(Mod.CTRL), 1.3f, style = KeyStyle.MODIFIER)
    val ALT = special("mod:alt", "ALT", KeyAction.Toggle(Mod.ALT), 1.3f, style = KeyStyle.MODIFIER)
    val SHIFT = special("mod:shift", "SHIFT", KeyAction.Toggle(Mod.SHIFT), 1.5f, style = KeyStyle.MODIFIER)
    val BKSP = special("key:bksp", "DEL", KeyAction.Backspace, 1.5f, repeatable = true)
    val ENTER = special("key:enter", "ENTER", KeyAction.Enter, 1.5f)
    val SPACE = KeyDef(
        id = "key:space",
        label = "",
        action = KeyAction.Space,
        weight = 3.4f,
        longAction = KeyAction.SwitchIme,
    )
    val ESC = special("key:esc", "ESC", KeyAction.Raw("\u001B"))
    val TAB = special("key:tab", "TAB", KeyAction.Raw("\t"))

    private val toSymbol = special("layer:sym", "?123", KeyAction.SwitchLayer(Layer.SYMBOL), 1.5f)
    private val toAlpha = special("layer:abc", "ABC", KeyAction.SwitchLayer(Layer.ALPHA), 1.5f)
    private val toFn = special("layer:fn", "FN", KeyAction.SwitchLayer(Layer.FN), 1.5f)

    private fun bottomRow(switch: KeyDef, lastChar: String): List<KeyDef> =
        listOf(switch, CTRL, ALT, SPACE, ch(lastChar), ENTER)

    private val alpha: List<List<KeyDef>> = listOf(
        listOf(
            ch("q", "1"), ch("w", "2"), ch("e", "3"), ch("r", "4"), ch("t", "5"),
            ch("y", "6"), ch("u", "7"), ch("i", "8"), ch("o", "9"), ch("p", "0"),
        ),
        listOf(
            gap(0.5f),
            ch("a", "~"), ch("s", "/"), ch("d", "-"), ch("f", "|"), ch("g", "\\"),
            ch("h", ":"), ch("j", ";"), ch("k", "'"), ch("l", "\""),
            gap(0.5f),
        ),
        listOf(
            SHIFT,
            ch("z", "?"), ch("x", "*"), ch("c", "&"), ch("v", "$"),
            ch("b", "#"), ch("n", "!"), ch("m", "%"),
            BKSP,
        ),
        bottomRow(toSymbol, "."),
    )

    private val symbol: List<List<KeyDef>> = listOf(
        listOf(
            ch("1"), ch("2"), ch("3"), ch("4"), ch("5"),
            ch("6"), ch("7"), ch("8"), ch("9"), ch("0"),
        ),
        listOf(
            ch("!"), ch("@"), ch("#"), ch("$"), ch("%"),
            ch("^"), ch("&"), ch("*"), ch("("), ch(")"),
        ),
        listOf(
            toFn,
            ch("`", "'"), ch("~", "\""), ch("|", "<"), ch("\\", ">"),
            ch("_", "+"), ch("-", "["), ch("=", "]"),
            BKSP,
        ),
        bottomRow(toAlpha, ","),
    )

    private fun fn(n: Int) = special("fn:$n", "F$n", KeyAction.Code(KeyEvent.KEYCODE_F1 + n - 1))

    private fun chord(label: String, code: Char) =
        special("chord:$label", label, KeyAction.Raw(code.toString()))

    private val fnLayer: List<List<KeyDef>> = listOf(
        (1..10).map { fn(it) },
        listOf(
            fn(11), fn(12),
            special("key:home", "HOME", KeyAction.Code(KeyEvent.KEYCODE_MOVE_HOME)),
            special("key:end", "END", KeyAction.Code(KeyEvent.KEYCODE_MOVE_END)),
            special("key:pgup", "PGUP", KeyAction.Code(KeyEvent.KEYCODE_PAGE_UP), repeatable = true),
            special("key:pgdn", "PGDN", KeyAction.Code(KeyEvent.KEYCODE_PAGE_DOWN), repeatable = true),
            special("key:ins", "INS", KeyAction.Code(KeyEvent.KEYCODE_INSERT)),
            special("key:fdel", "FDEL", KeyAction.Code(KeyEvent.KEYCODE_FORWARD_DEL), repeatable = true),
            ESC,
            TAB,
        ),
        listOf(
            arrow(KeyEvent.KEYCODE_DPAD_LEFT, "◀"),
            arrow(KeyEvent.KEYCODE_DPAD_DOWN, "▼"),
            arrow(KeyEvent.KEYCODE_DPAD_UP, "▲"),
            arrow(KeyEvent.KEYCODE_DPAD_RIGHT, "▶"),
            chord("^C", '\u0003'), chord("^D", '\u0004'),
            chord("^Z", '\u001A'), chord("^L", '\u000C'),
            BKSP.copy(weight = 2f),
        ),
        bottomRow(toAlpha, ":"),
    )

    fun arrow(code: Int, glyph: String) = KeyDef(
        id = "key:arrow$code",
        label = glyph,
        action = KeyAction.Code(code),
        style = KeyStyle.SPECIAL,
        repeatable = true,
    )

    fun rows(layer: Layer): List<List<KeyDef>> = when (layer) {
        Layer.ALPHA -> alpha
        Layer.SYMBOL -> symbol
        Layer.FN -> fnLayer
    }
}
