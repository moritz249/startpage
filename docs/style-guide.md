# Style guide

[← Documentation](README.md) · Rules that apply everywhere: [Design](design.md)

How a screen in Mono is put together: navigation, lists, buttons, type, spacing. It builds on two sources:

- **Apple Human Interface Guidelines** (iOS and macOS), checked on 20.12.2026 against the pages
  [Toolbars](https://developer.apple.com/design/human-interface-guidelines/toolbars),
  [Lists and tables](https://developer.apple.com/design/human-interface-guidelines/lists-and-tables) and
  [Sheets](https://developer.apple.com/design/human-interface-guidelines/sheets).
  Mono is a web app, so it borrows the *behaviour* and *structure* of the system controls, not Apple's look or symbols.
- **Classic graphic design** as taught in *Handbuch Grafikdesign* (Theo Inglis), which also inspired the themes Raster,
  Quadrat and Stijl: a grid, a clear hierarchy, reduction, and white space instead of lines and boxes.

When this guide and [Design](design.md) disagree, Design wins (one coloured next step, little text, calm).

## 1. Principles

1. **One screen, one job.** A screen shows what the user has, and one way to add more. Catalogues, history and
   settings get their own page one level deeper.
2. **Hierarchy through size, weight and space, not colour.** Big title, small section headings, rows. Colour marks
   only the one primary action and destructive actions.
3. **Group by proximity.** Things that belong together sit in one group; groups are separated by space, not by boxes
   with dashed borders.
4. **One left edge.** Title, section headings and row text line up on a small number of vertical lines.
5. **Leave things out.** If a piece of information is not needed for the next step, it moves one level deeper or goes.

## 2. Navigation

| Level | Example | Top bar |
|---|---|---|
| Tab (root) | Routines, Board, Options | Large title on the left, at most one primary action on the right (e.g. **+ New routine**) |
| Page (pushed) | New routine, routine editor | Back chevron on the left, short title in the middle, primary action (**Done**) on the right |
| Dialog | New task, note, menus | Only for short, single-step input. Cancel/close on one side, Done on the other |

- **Back is a chevron, without the word "Back"** (HIG Toolbars: "use the standard Back and Close buttons … don't use
  a text label that says Back"). It has an `aria-label`.
- **Exactly one prominent action per bar, on the trailing side** (HIG: "Only specify one primary action, and put it on
  the trailing side").
- **Done always has an alternative** (HIG Sheets): on a pushed page that is Back. Back saves, like iOS Settings, and
  the toast offers Undo.
- **Longer tasks are pages, not floating dialogs** (HIG Sheets: "For complex or prolonged user flows, consider
  alternatives to sheets"). A page takes exactly the place of its tab view: the tab bar stays visible, on wide
  screens it is the same 760 px column.
- **Pages slide in from the right**, tabs fade. With "reduce motion" both appear without animation.
- **Tapping the active tab again** returns to its root (closes pushed pages) or scrolls to the top.
- Titles are short (HIG: under 15 characters), never the app name.

## 3. Lists

Use the **inset grouped** list (iOS Settings style):

- Section heading above the group: 12 px, uppercase, letter-spacing .12em, muted (`.secT`).
- Rows in one rounded group with a faint fill (`--fg` at 5 %). Separators are 1 px `--line` and start at the text,
  not at the edge (left inset 64 px when the row has an icon tile).
- Optional note below the group: 13 px, muted, one sentence (`.rGrpNote`). Explanations go here or behind an **i**,
  never inside the rows.
- Row: icon tile 40 px · title 16 px / 600 · one meta line 13 px muted · trailing control. Minimum height 60 px.
- **Trailing control:** a chevron (›) when the row opens a page (HIG: "use a disclosure indicator" to drill in);
  a single action button (e.g. ▶ start) when the row has one direct action. Never both.
- A row title wraps instead of being cut off. Keep it short in the data.
- Empty list: one muted sentence that says where to start.

## 4. Buttons

| Kind | Look | Use |
|---|---|---|
| Primary | Filled, `--step` colour (`.rGo` / `.isStep`) | The one next step or Done. One per screen |
| Secondary | Neutral pill (`.pill`) | Other actions, e.g. Start, Start link |
| Destructive | Full-width row at the very end, red text (`--danger`), no fill colour | Delete. Always with Undo in the toast |
| Bar icon | Symbol only, no border, 44 px touch area | Back, close, info |

- Touch targets at least 44 pt (see [Design](design.md#accessibility)).
- Text buttons and symbol buttons don't touch each other in a bar (HIG: "Keep actions with text labels separate").
- Labels are verbs or the object: "Start", "Delete routine", "+ New routine".

## 5. Type

At most four sizes on one screen:

| Role | Size / weight |
|---|---|
| Large title (tab root) | 30 px / 700, letter-spacing −.02em |
| Page title (pushed page) | 17 px / 600, centred |
| Row title, field text | 16 px / 600 (rows), 16 px / 400 (fields, keeps iOS from zooming) |
| Meta, notes, section headings | 13 px muted; headings 12 px uppercase |

The theme decides the font (see [THEMES.md](../THEMES.md)); sizes and weights stay the same across themes.

## 6. Spacing and grid

- Spacing scale: **4 · 8 · 12 · 16 · 24 · 28** px. Inside a group 8–12, between groups 24.
- Page padding: 16 px on phones, 28 px from 601 px width. Views and pages are one 760 px column on wide screens.
- Corners follow the theme (`--br`, `--brs`); a group uses `--br` + 2 px so rows look concentric.

## 7. Colour

- Exactly one coloured action per screen: the next step (see [Design](design.md#rules)).
- Icon tiles may carry a routine's or task's colour, tinted at 16 % behind the symbol. That is content, not an action.
- Red only for destructive actions and errors.
- Contrast at least 4.5 : 1 in every theme, light and dark (checked by `tests/checks.js`).

## 8. Checklist for a new or reworked screen

- [ ] Does the screen have one job? Is everything else one level deeper?
- [ ] One primary action, on the trailing side of the top bar or as the one coloured button?
- [ ] Back is a chevron; Done has an alternative?
- [ ] Lists grouped, separators inset, chevron for drill-in?
- [ ] No more than four type sizes; spacing from the scale?
- [ ] Phone and desktop, light and dark, keyboard only, `tests/checks.js` on both widths?

## Applied so far

- **Routines (20.12.2026):** list shows only your own routines in grouped lists, **+ New routine** at the top right;
  templates and famous routines on the "New routine" page; the editor is a pushed page the size of the Routines view
  with Back · title · Done, delete as a red row at the end; history hidden for now (the data is still recorded).
