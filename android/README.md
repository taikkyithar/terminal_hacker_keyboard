# Keygrid — Android app (Kotlin)

Native Android implementation of the Keygrid prototype: a terminal-oriented
soft keyboard (`InputMethodService`) plus a Compose settings app for the extra
bar, the snippet vault, and keyboard behaviour.

Kotlin rather than Flutter: an Android IME must be an `InputMethodService`
that returns a real `View` from `onCreateInputView()`. Flutter draws into its
own engine surface and has no supported path for hosting a system keyboard, so
the keyboard itself has to be native either way.

## Requirements

| | |
| --- | --- |
| JDK | 17 (`JAVA_HOME` already points at one here) |
| Android SDK | platform 36 + build-tools, via Android Studio or `sdkmanager` |
| Gradle | 9.1.0 (a distribution is already cached under `~/.gradle`) |

Point the build at your SDK with `android/local.properties`:

```properties
sdk.dir=D\:\\sdk\\android
```

(`ANDROID_HOME` works too. The path currently in the environment does not
exist yet — install the SDK before the first build.)

## Build and install

The Gradle wrapper is not committed. Generate it once (or just open `android/`
in Android Studio, which does it on import):

```sh
cd android
gradle wrapper --gradle-version 9.1.0
```

Then:

```sh
./gradlew assembleDebug          # APK at app/build/outputs/apk/debug/
./gradlew installDebug           # to a connected device
```

Then: open Keygrid → **Setup** → enable the keyboard in system settings →
pick it in the input picker. Long-press the space bar to switch back.

## Module map

```
app/src/main/kotlin/com/keygrid/ime/
  ime/
    KeygridImeService.kt   IME entry point, modifier state, text commitment
    KeyPanelView.kt        canvas key grid: layout, touch, repeat, long press
    Layouts.kt             ALPHA / SYMBOL / FN planes, rows weighted to 10 units
    Catalog.kt             id-addressable actions for extra-bar slots
    KeyModel.kt            KeyDef, KeyAction, Mod, Layer
    KeyTheme.kt            design-system colours and metrics
    SnippetPanelView.kt    in-keyboard snippet list
  data/
    KeygridStore.kt        SharedPreferences store shared by IME and UI
    Snippet.kt             snippet model + defaults
  ui/                      Compose settings app (Setup, Extra bar, Snippets, Config)
```

## Terminal behaviour

- **Ctrl** commits the raw control character — `Ctrl+C` → `0x03`, `Ctrl+D` →
  `0x04`, `Ctrl+[` → `0x1B`. Switchable to `META_CTRL_ON` key events in Config
  for apps that expect hardware-style modifiers.
- **Alt** prefixes `ESC`, which is what a terminal reads as Meta (`Alt+b` →
  `ESC b`, word-back in readline). Also switchable.
- **Modifiers are sticky**: tap once for one-shot (hairline outline), twice to
  lock (inverted cap), three times to clear.
- **Esc / Tab** commit `0x1B` / `0x09` directly.
- **Arrows, Home/End, PgUp/PgDn, F1–F12** are sent as key events so the meta
  state travels with them; they auto-repeat.
- **Ctrl+Backspace** sends `0x17` (kill previous word).
- **Enter** performs the editor action when the field declares one, otherwise
  sends `KEYCODE_ENTER`.
- **Extra bar** is a scrolling strip of configurable slots, stored as action
  ids. Custom slots accept escapes: `\e`, `\t`, `\n`, `\xNN` — e.g. a tmux
  pane split is `\x02%`.

## Not implemented here

The prototype's SSH client, SFTP browser, tunnel manager, and USB-OTG console
are separate surfaces; this module covers the keyboard, its editor, and the
snippet vault. Clipboard history is likewise still prototype-only — treat any
future implementation of it as sensitive storage.
