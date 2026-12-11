package com.keygrid.ime.ime

/** A sticky modifier that can be off, one-shot, or locked. */
enum class Mod { CTRL, ALT, SHIFT }

enum class ModState { OFF, ONE_SHOT, LOCKED }

/** Which key plane the main grid is showing. */
enum class Layer { ALPHA, SYMBOL, FN }

/** Visual weight of a keycap, per the Keygrid design system. */
enum class KeyStyle { NORMAL, SPECIAL, MODIFIER }

/** What a keycap does when it fires. */
sealed interface KeyAction {
    /** Commit literal text. Honours CTRL/ALT when the text is a single char. */
    data class Text(val text: String) : KeyAction

    /** Commit text verbatim, ignoring modifiers (escape sequences, snippets). */
    data class Raw(val text: String) : KeyAction

    /** Send a hardware key event, carrying the active modifiers as meta state. */
    data class Code(val keyCode: Int) : KeyAction

    /** Toggle a sticky modifier. */
    data class Toggle(val mod: Mod) : KeyAction

    /** Switch the main grid to another layer. */
    data class SwitchLayer(val layer: Layer) : KeyAction

    data object Backspace : KeyAction
    data object Enter : KeyAction
    data object Space : KeyAction
    data object Snippets : KeyAction
    data object SwitchIme : KeyAction
    data object HideKeyboard : KeyAction
    data object Settings : KeyAction

    /** A blank cell used to indent a row. */
    data object Noop : KeyAction
}

/**
 * One keycap. [weight] is the share of the row it takes; [sub] is the small
 * corner legend shown for the long-press action.
 */
data class KeyDef(
    val id: String,
    val label: String,
    val action: KeyAction,
    val sub: String? = null,
    val longAction: KeyAction? = null,
    val weight: Float = 1f,
    val style: KeyStyle = KeyStyle.NORMAL,
    val repeatable: Boolean = false,
    val mono: Boolean = true,
) {
    /** Specials and modifiers fire on touch-down; characters commit on release. */
    val fireOnDown: Boolean
        get() = repeatable || action is KeyAction.Toggle || action is KeyAction.SwitchLayer

    /** Which modifier this cap reflects, so the view can invert it when active. */
    val reflectsMod: Mod?
        get() = (action as? KeyAction.Toggle)?.mod
}
