# Mono themes – overview for porting

All values come from `deploy/index.html`: `THEMES` with `mkTheme(...)` and the CSS blocks `body[data-style=…]`.
Fonts live in `deploy/fonts/` (all OFL, see `fonts/LICENSE.md`). Theme names below are the internal (German) ones; the English UI
shows e.g. Paper, Tactical, Grid and Square.

## Colour roles

| Role | Mono variable | Equivalent in smkfree |
|---|---|---|
| Background | `--bg` | `--paper` |
| Text | `--fg` | `--ink` |
| Muted text | `--muted` | `--muted` |
| Lines | `--line` | `--line` |
| Windows/cards | `--panel` | `--receipt` |
| Accent (“next step”) | `--accent2` / `--step` | `--blue` |
| Error/delete | `--danger` | – |
| Button corners | `--br` 10px, `--brs` 8px | – |

Ground rule: **only one thing is ever coloured, namely the next step.** All other buttons are neutral, filled with `color-mix(in srgb, var(--fg) 9%, transparent)`.

## Light and dark

Every theme exists in light and dark (Settings → Appearance → “Light or dark”: Light / Dark / Automatic, per theme).
New counterparts (Dec 2026): Kiosk dark (bg `#1b1b1b`, buttons `#333`, neon green stays), Taktik light (bg `#ecebe4`, olive accent `#6e6a3c`, viewfinder corners dark), anksbanks dark (bg `#16211e`, keys `#2a3a35`, lime and lavender stay), Standard light (bg `#eef1f2`), Nord light (Snow Storm `#eceff4`, accent `#5e81ac`), Raster/Quadrat/Stijl dark (bg almost black, red `#e2553f` or `#e0402f`, Stijl bars light `#e8e8e8`).

## Always there or in the theme store

Fixed (`BASE_TILES`): Papier, Kiosk, Bauhaus, Ultra, anksbanks, tokyonight, Desert. All others (`STORE_TILES`) are added in Appearance → Theme store; the
same lists are in `Theme.swift` and `ui/Look.kt`. Never delete a theme's values: custom themes built on it would get lost when syncing.

## Mono's own themes

Glut and Atelier were removed in version 64 (a saved choice → Papier). Since then, Standard uses blue as its accent (dark `#6d93ff`, light `#2457e6`).

### Papier (light) – default
New users start with Papier in Automatic (light/dark follows the device), accent blue (`#2f5fd0`, dark `#86a8f0`), wallpaper Wellen (moving) and font Grotesk.
- Colours: bg `#fafaf9`, text `#0a0a0a`, muted `#6b6b6b`, line `#e5e5e5`, window `#ffffff`, error `#b42318`.
- Font: **Space Grotesk**, task with `letter-spacing: -.035em`; timer in the system monospace font.
- Accent: selectable highlight colour (lilac `#9b7fd4`, dark red `#8f1d2c`, light yellow `#e6c229`, sage `#4f7a52`, blue `#2f5fd0`); black without a highlight.
- Look: retro. Fine grain (SVG `feTurbulence` as background), windows with a 1.5px black border, 4px corners and a hard shadow `6px 6px 0 #0a0a0a`, buttons with 6px corners.
- **Fits smkfree best**, which already has hard shadows and the receipt look.

### Papier dark
- Colours: bg `#0a0a0a`, text `#fafaf9`, muted `#a1a1a1`, line `#262626`, window `#141414`, error `#f97066`.
- Highlight colours in lighter variants: `#c4b0f0`, `#e0707f`, `#f5e36b`, `#9cc49a`, `#86a8f0`.
- Border `#3a3a3a`, hard shadow in black, grain in white.

### Kiosk – the most intuitive
- Colours: bg `#f1f1f1`, text `#111111`, muted `#5e5e5e`, line `#d9d9d9`, window `#f7f7f7`, buttons `#e3e3e3` (hover `#d4d4d4`).
- Font: **Instrument Serif** for task and titles.
- Accent: one loud colour of your choice, green `#55f23e`, orange `#f05a28`, purple `#8b5cf6`, pink `#ff4fa3` or blue `#2a63f2`.
- Look: old desktop. Grey, filled buttons with 6px corners and emojis in front (➕ ✅ 🗂️, sections 🎯 ⏭️ 💤); task and routine icons are always the device's own emoji (anksbanks: on by default; other themes: Options → “Emojis instead of icons”); windows with a 1px border `#cfcfcf` and a soft shadow.

### Taktik
- Colours: bg `#000000`, text `#f2f2ee`, muted `#a3a39a`, line `#2e2e2a`, khaki `#c8bf8a` (main button), olive `#8a8650`.
- Font: **Syne** for the task in capitals; labels and buttons in **Space Mono** with `letter-spacing: .08em`.
- Look: completely square (0px). Viewfinder corners (16px long, 1.5px thick lines) at the screen edge and on every window; buttons `#1c1c19` with border `#3a3a34`.

### Ultra, Flieder, Signal, Revue – two inks
Inspired by the colour mood of contemporary poster design (100 beste Plakate, 2024 and 2025), without motifs or titles. Each theme
has two inks, and light and dark swap them. The accent is chosen so that it stays clean when it is mixed into the ground at
8–18 % (Done, “Now”, waves): no yellow on black (olive), no pink on green (grey).

| Theme | Light: bg / text / accent | Dark: bg / text / accent | Task font | Corners | Ornament at the top edge |
|---|---|---|---|---|---|
| Ultra | `#ffffff` / `#1a10d6` / `#2bee3b` | `#1a10c8` / `#ffffff` / `#2bee3b` | Space Grotesk | pill | bar |
| Flieder (Lilac) | `#d3b0e2` / `#35101b` / `#6d1230` | `#330e1a` / `#f3e3f7` / `#cf9fe6` | Fraunces | 4px | fine strokes |
| Signal | `#ffde17` / `#111111` / `#d3121f` | `#0d0d0d` / `#ffde17` / `#ff4438` | Syne | 0px | thick and thin line |
| Revue | `#f8bdd5` / `#0c3324` / `#c2185b` | `#0b3b2a` / `#ffc9de` / `#5fe3a1` | Basteleur | 16px | scallops |

The ornament is a `background-image` on `body`, because `body::after` is the dimming in calm view.

### coolnight, Desert, duckbones, tokyonight – terminal palettes
Taken from four terminal colour schemes, colours only (standard font and corners). Dark uses the palette's own background, text and
accent. The palettes have no light side, so **the light variants are derived**: same hues, accent dark enough for white text.
The accent is a palette colour that stays clean when mixed into the ground at up to 26 % (waves): no yellow or orange on dark.

| Theme | Dark: bg / text / muted / accent / error | From the palette | Light (derived): bg / text / accent |
|---|---|---|---|
| coolnight | `#010c18` / `#ecdef4` / `#a99fb8` / `#38ff9d` / `#ff3a3a` | accent = cursor, line = black | `#f6f0fa` / `#010c18` / `#00784a` |
| Desert | `#333333` / `#ffffff` / `#f5deb3` / `#87ceff` / `#ffa0a0` | accent = brightBlue, muted = white, error = cyan (its red is too dark on the grey) | `#faf0dc` / `#333333` / `#9a4f14` |
| duckbones | `#0e101a` / `#ebefc0` / `#b3b692` / `#00a3cb` / `#ff4821` | accent = blue, muted = brightWhite, error = brightRed | `#f3f5d9` / `#0e101a` / `#006a85` |
| tokyonight | `#1a1b26` / `#c0caf5` / `#a9b1d6` / `#7aa2f7` / `#f7768e` | accent = blue, muted = white, error = red | `#e4e6f1` / `#1f2335` / `#2f5cc4` |

## Don'ts

Design rules also say how *not* to use something. These apply to all themes:

- **Never two accents at once.** Only the next step is coloured. On the home screen only one element stands out; the only exception is a task's colour dot.
- **No accent on neutral buttons.** Board, help and settings stay filled with `color-mix(in srgb, var(--fg) 9%, transparent)`, even on hover.
- **No accent for errors.** Delete and errors only in `--danger`, never in the highlight colour.
- **The accent is the most colourful colour.** Everything else (background, windows, lines) leans towards grey; if the surface itself is vivid (e.g. anksbanks), the accent becomes light and clearly set apart.
- **Patterns only in `body::before`**, tinted only from the text colour, never with colours of their own and never behind text in windows.
- **One font for the task, one for labels.** No third font per theme (the timer's monospace font doesn't count).
- **Easy-to-read fonts win over the theme.** Atkinson, Lexend and OpenDyslexic (`FONTS_EASY`, `body.easyRead`) replace every font of the theme, and the task loses capitals and tight letter spacing.
- **Don't move fixed positions.** “Next” bottom right, help right next to it, task large in the middle (or on the left with Raster).
- **Help texts only behind the i**, never as visible body text.
- **Don't invent new corner, border or shadow values.** Each theme has exactly one set (e.g. Papier: 1.5px border, 4px corners, `6px 6px 0` shadow).

## Known palettes (colours only)

| Theme | bg | Text | Window | Accent | Accent 2 |
|---|---|---|---|---|---|
| Dracula | `#282A36` | `#F8F8F2` | `#21222C` | `#50FA7B` | `#BD93F9` |
| Alucard | `#FFFBEB` | `#1F1F1F` | `#EFEDDC` | `#14710A` | `#644AC9` |
| Catppuccin Mocha | `#1e1e2e` | `#cdd6f4` | `#181825` | `#a6e3a1` | `#cba6f7` |
| Catppuccin Latte | `#eff1f5` | `#4c4f69` | `#e6e9ef` | `#40a02b` | `#8839ef` |
| Nord | `#2e3440` | `#eceff4` | `#3b4252` | `#a3be8c` | `#88c0d0` |
| anksbanks | `#c7ebe1` | `#3b3550` | `#e3f5ef` | `#e1e65a` | `#cbb6ee` |

## Patterns (wallpaper)
The patterns are layers in `#wp` (z-index -1, up to three `span`s; the same markup as `.wpp` makes the small previews) and are tinted from the text colour via `color-mix`, so they fit every theme.
Available: gradient, blots, waves, dots, rings, halftone, crosses, mountains, stars, bubbles, northern lights. Dots and waves were the best received.
All of them move slowly on Start (switch “Move the background”, on by default). They stand still with "reduce motion", with the switch off, and while another tab or a routine covers them.
New patterns: animate only `transform` and `opacity` (no redrawing, easy on the battery), and keep overlapping layers at about 26 % accent like `--wpc`, so text stays readable.

## Customising and custom themes
Each theme can be adjusted on its own: light/dark, accent colour, wallpaper, font (`state.looks` per tile). Text on the accent colour is black or white, whichever has more contrast; every suggested colour reaches at least 4.5 : 1 (test TC22).
An adjustment can be saved as a custom theme (Settings → Appearance → “As your own theme” → Save), renamed, deleted and, if wanted, synced to other devices.
