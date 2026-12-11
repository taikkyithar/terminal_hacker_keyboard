# Keygrid — Terminal IME

A dark, monochrome Swiss-grid design concept for **Keygrid**: an Android soft keyboard (IME) and keymap studio built for Linux terminal users — field sysadmins, DevOps responders, and security researchers working in Termux, SSH, tmux, and serial consoles.

This repository holds the **UI prototype**: a browser-runnable app shell plus a set of standalone screen mockups, all static HTML + Tailwind (CDN). There is no build step and no backend — the SSH shell, transfers, and device access are simulated in the browser.

## Running it

Open `terminal_hacker_keyboard_ui/keygrid_app/index.html` in a browser, or serve the folder:

```sh
python3 -m http.server 8000
# then visit http://localhost:8000/terminal_hacker_keyboard_ui/keygrid_app/
```

Each screen under `terminal_hacker_keyboard_ui/<screen>/code.html` also opens on its own.

## Screens

| Folder | Screen |
| --- | --- |
| `keygrid_app/` | Main app shell — simulated SSH session, on-screen keyboard, tmux tabs |
| `live_terminal_keyboard_overlay/` | Keyboard overlay over a live terminal view |
| `android_ime_setup_flow/` | Three-step IME enablement and permissions flow |
| `keymap_macro_editor/` | Keymap and macro editor for the extra-bar slots |
| `command_snippet_payload_vault/` | Saved command snippets, searchable and categorised |
| `ssh_connection_manager/` | Connection profiles |
| `ssh_key_agent_manager/` | Key agent and identity management |
| `ssh_port_tunnel_manager/` | Local/remote port forwarding |
| `sftp_remote_file_browser/` | Remote file browser |
| `secure_clipboard_history/` | Masked clipboard history |
| `keyboard_theme_studio/` | Keycap and layout theming |
| `terminal_theme_customizer/` | Terminal colour and font settings |
| `language_layout_switcher/` | Layout and language switching |
| `settings_config_sync/` | Settings and config sync |
| `usb_otg_serial_console/` | USB-OTG serial console |

## Android app

`android/` holds the native Kotlin implementation of the keyboard itself: an
`InputMethodService` with a canvas-drawn key grid, plus a Compose app for the
extra-bar editor, snippet vault, and behaviour settings. See
[`android/README.md`](android/README.md) for build steps and the terminal key
semantics (control characters, ESC-prefixed Meta, sticky modifiers).

## Design system

`terminal_hacker_keyboard_ui/keygrid_design_system.md` is the source of truth for colour, typography, spacing, and component tokens: flat carbon near-black surfaces, crisp light ink, hairline dividers, square corners, inverted white keycaps for active state. No gradients, no shadows, no decorative colour — `error` is the only hue, reserved for destructive actions and invalid keycodes.

Type pairing is **Inter** for UI text and **IBM Plex Mono** for keycap legends, escape sequences, and shell commands.

## Note on sample data

Screens contain placeholder values only — the token-shaped strings in the clipboard history screen are fabricated examples, not real credentials.
