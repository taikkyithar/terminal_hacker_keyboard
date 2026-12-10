---
name: "Keygrid — Terminal IME"
description: "Monochrome Swiss-grid design system for Keygrid, an Android terminal keyboard and macro editor for Linux sysadmins, DevOps engineers, and hackers."
---

## Overview

Keygrid is an Android soft keyboard (IME) and keymap studio engineered for Linux terminal users—field sysadmins, DevOps responders, and security researchers working in Termux, SSH, tmux, and serial consoles. The interface follows a dark monochrome Swiss-grid aesthetic: a flat carbon near-black ground, crisp high-contrast ink, hairline grid dividers, and inverted white tiles for active keycaps and selected controls. Form serves scan speed and tactile precision, with zero decorative color, zero gradients, and zero drop shadows.

## Colors

The palette is a flat carbon-and-ink monochrome system. Primary surfaces sit on deep carbon (`#141314`) with stepped tonal containers (`#1C1B1C`, `#201F20`, `#2A2A2A`) for grouped panels and keyboard keycaps. Active selections, toggled modifiers, and primary actions invert to crisp light ink (`#E5E2E2`) with dark foreground text (`#141314`). Hairline grid dividers use `outline-variant` (`#47464B`), and status hues (`error`) are reserved strictly for destructive actions or invalid keycode warnings.

```yaml
colors:
  primary: "#E5E2E2"
  on-primary: "#141314"
  primary-container: "#303037"
  on-primary-container: "#E3E1EA"
  secondary: "#C8C5C9"
  on-secondary: "#1B1B1E"
  secondary-container: "#2A2A2A"
  on-secondary-container: "#E5E2E2"
  background: "#141314"
  on-background: "#E5E2E2"
  surface: "#141314"
  surface-container-lowest: "#0E0E0E"
  surface-container-low: "#1C1B1C"
  surface-container: "#201F20"
  surface-container-high: "#2A2A2A"
  surface-container-highest: "#353435"
  on-surface: "#E5E2E2"
  on-surface-variant: "#919095"
  outline: "#77767C"
  outline-variant: "#47464B"
  inverse-surface: "#E5E2E2"
  inverse-on-surface: "#141314"
  error: "#FFB4AB"
  on-error: "#690005"
  error-container: "#93000A"
  on-error-container: "#FFDAD6"
```

## Typography

A two-family pairing balances clean neo-grotesque structure with technical monospace precision: **Inter** (regular and medium weights) handles headings, navigation, and form labels, while **IBM Plex Mono** renders keycap legends, escape sequences, tmux/shell commands, and micro-index metadata. Every level larger than `32px` defines a `-mobile` counterpart.

```yaml
typography:
  display-lg:
    fontFamily: "Inter"
    fontSize: 40px
    fontWeight: 400
    lineHeight: 44px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Inter"
    fontSize: 28px
    fontWeight: 400
    lineHeight: 32px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Inter"
    fontSize: 24px
    fontWeight: 500
    lineHeight: 28px
    letterSpacing: -0.2px
  headline-md:
    fontFamily: "Inter"
    fontSize: 18px
    fontWeight: 500
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Inter"
    fontSize: 15px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
  body-md:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0px
  mono-lg:
    fontFamily: "IBM Plex Mono"
    fontSize: 15px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
  mono-md:
    fontFamily: "IBM Plex Mono"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 18px
    letterSpacing: 0px
  mono-sm:
    fontFamily: "IBM Plex Mono"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0.4px
  label-lg:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "IBM Plex Mono"
    fontSize: 10px
    fontWeight: 500
    lineHeight: 12px
    letterSpacing: 0.6px
```

## Layout & Spacing

Mobile-first single-column layout at `390px` width with a `16px` outer gutter and edge-to-edge hairline-divided bands. Inside the editor, controls snap to equal-width CSS Grid tracks (`grid-cols-3`, `grid-cols-4`, or `grid-cols-10` for the QWERTY row) with `4px` keycap seams or `1px` hairline cell dividers. Spacing follows a strict `4px` base step.

```yaml
spacing:
  gutter-2xs: 2px
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 32px
```

## Elevation & Depth

Surfaces are flat print planes with zero drop shadows and zero backdrop blur. Hierarchy is conveyed solely through tonal steps (`surface` -> `surface-container-low` -> `surface-container` -> `surface-container-high`), `1px` hairline borders (`outline-variant`), and high-contrast inversion (`inverse-surface` / `inverse-on-surface`) for selected keycaps and active modes.

## Shapes

Every tile, keycap, input field, badge, and button uses a strict `0px` corner radius for sharp, architectural grid alignment.

```yaml
rounded:
  none: 0px
  DEFAULT: 0px
  sm: 0px
  md: 0px
  lg: 0px
```

## Motion & Micro-interaction

Interactions are immediate and mechanical. Keycap taps, modifier toggles, and slot selections respond within `80ms` using color inversion or border contrast, while panel or profile switches settle in `150ms`. Nothing loops or bounces.

```yaml
motion:
  key-tap:
    duration: 80ms
    delay: 0ms
    timingFunction: ease-out
  panel-switch:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

- **Tone**: Terse, technical, and unambiguous—written for engineers who read man pages. Avoid marketing fluff or conversational filler.
- **Capitalisation**: Sentence case for headings and action buttons (`Record chord`, `Apply binding`); uppercase monospace for micro-metadata and gesture slots (`TAP`, `HOLD`, `SWIPE UP`, `EXTRA BAR`).
- **Terminology**: Use `profile` (not theme/preset), `chord` (for modifier+key combinations like `Ctrl+B %`), `slot` (for an extra-key or QWERTY position), and `sequence` (for raw escape codes or macro strings).
- **Empty & error states**: State the exact missing binding (`Unassigned`) or invalid sequence (`Unknown keysym`) with a single direct action.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
