# Design tokens for the native apps

[← Documentation](README.md) · [Design](design.md) · [Themes](../THEMES.md)

The web app is the reference for how Mono looks. The native apps don't copy its colours by hand: a script reads them from
`deploy/index.html` and writes them out, so a theme changed in the web app only needs one command to reach Android (and later iOS).

```
deploy/index.html ──► tests/design-tokens.mjs ──► docs/design-tokens.json      (for any platform, e.g. iOS later)
   THEMES, TILES,                              └─► androidApp/…/ui/ThemeTokens.kt  (Compose)
   FONT_W
```

- `node tests/design-tokens.mjs` regenerates both files; `--check` fails if they are out of date (runs in CI, `core.yml`).
- Colours, tiles and task font weights come straight from the web app's code. Corners, neutral buttons, the timer's
  background and fonts per style are what the CSS does; they sit in `STYLES` and `EXTRA` in the script, measured from
  the web app at phone width. When a theme's CSS changes, update them there.
- Fonts: the web app's `deploy/fonts/*.woff2` as TTF in `androidApp/src/main/res/font/` (same OFL licence; Basteleur and OpenDyslexic from their makers, see `deploy/fonts/LICENSE.md`).
  Basteleur has a Reserved Font Name and is not converted; Revue uses Fraunces in the apps.

## One theme

Every concrete theme (38: 19 looks, each light and dark) has:

| Group | Values | Used for |
|---|---|---|
| Colours | `bg`, `fg`, `muted`, `line`, `panel`, `tint`, `tint2` | Background, text, secondary text, hairlines, windows, surfaces |
| | `step`, `stepFg` | **The next step**, the only coloured thing on screen (Papier/Kiosk: `accent2`, else `accent`) |
| | `button`, `buttonBorder` | Neutral buttons (Done before it's the step, New task, Board) |
| | `timer`, `timerBorder` | Timer pill |
| | `tag`, `tagFg` | Number badge of the focus task in the board |
| | `outline`, `hard`, `keyShadow` | Papier's window outline and hard shadow, anksbanks' keycap edge |
| Shape | `button`, `small`, `timer`, `card` (dp) | Corner radius of buttons, small square buttons, timer, board groups |
| | `cardBorder`, `panelBorder`, `panelShadow` | Hairline around groups (Papier, Kiosk), Papier's window border and shadow |
| Fonts | `display`, `label`, `timerMono` | Task and titles; labels and buttons (Taktik: Space Mono in capitals); timer in monospace (Papier) |
| Task | `weight`, `letterSpacing` (em), `uppercase` | Lettering of the large task |

The iPhone app gets `page` (behind the rows of a list) and `edge` (outlines) in addition. For it, `panel`, `line`, `button` and `muted` are
strengthened where needed: rows stand out from the page by at least 1.14:1, lines 1.4:1, outlines 2.2:1, secondary text 4.5:1.

## Rules that are formulas

These follow from the colours above and are computed in the app (`MonoTokens` in `Theme.kt`), as in the web app's CSS:

- Done when it isn't the next step yet: `step` at 18 % as fill, text `fg` mixed 35 % towards `step` (anksbanks and Latte: `fg`).
- Board: “Now” filled with `step` at 13 % and a 1.5 dp edge at 50 %; Next and Someday with `fg` at 6 %.
- Selected tab and segment: `fg` at 9 %. Done list button: `fg` at 5 %. Switches: `fg`, never the step colour.

## Not yet in the native app

Decorations that are drawn rather than coloured: Papier's grain and hard window shadow, Taktik's viewfinder corners,
the Bauhaus bars and red stripe, the edge ornaments of Ultra, Flieder, Signal and Revue, background patterns, custom highlight colours and custom themes.
