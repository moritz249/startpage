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
6. **Never more text than needed.** People don't read it. Leave out first, then shorten. Explain only what would otherwise go wrong, or when data leaves the device.

## 2. Navigation

| Level | Example | Top bar |
|---|---|---|
| Tab (root) | Routines, Board, Options | Large title on the left, at most one primary action on the right (the round **+**). On Board and Options it scrolls away with the content and a small title appears in the middle (`bigTitle()`) |
| Page (pushed) | New routine, a template, a routine | Back chevron on the left, ⋯ for rare actions on the right. The page starts with a large title; the small title in the bar appears once it has scrolled away |
| Dialog / sheet | One step of a routine, new task, note | Short, single-object input. Close on top, **Done** at the bottom |

- **Back is a chevron, without the word "Back"** (HIG Toolbars: "use the standard Back and Close buttons … don't use
  a text label that says Back"). It has an `aria-label`.
- **Exactly one prominent action per screen.** In a bar it sits on the trailing side (HIG: "Only specify one primary
  action, and put it on the trailing side"). On a detail page it is the main thing you do there (Start, Use all) and
  stays at the bottom while the page scrolls, next to at most one round secondary button (+).
- **Rare or destructive actions go behind ⋯** (HIG Toolbars: "Add a More menu to contain additional actions").
- **Done always has an alternative** (HIG Sheets): on a pushed page that is Back, in a sheet the close button. Both
  save, like iOS Settings; deleting offers Undo.
- **Longer tasks are pages, not floating dialogs** (HIG Sheets: "For complex or prolonged user flows, consider
  alternatives to sheets"). A page takes exactly the place of its tab view: the tab bar stays visible, on wide
  screens it is the same 760 px column.
- **Pages slide in from the right**, tabs fade. With "reduce motion" both appear without animation.
- **Tapping the active tab again** returns to its root (closes pushed pages) or scrolls to the top.
- **Choosing from many options on a phone is a sheet** (icons): grabber, title, close, pull down to close. Never a popover
  that can end up behind the keyboard. Short action menus (⋯) stay popovers.
- Titles are short (HIG: under 15 characters), never the app name.
- **Adding is the same everywhere:** a round 44 pt **+** on the trailing side of the top bar (Start, Board, Routines),
  with an `aria-label` that names the object ("New task", "New routine"). It is coloured only when it is the next step.
- **Something that runs belongs to Start, not to a modal.** A running routine is the content of the Start tab. The arrow
  at the top or pulling the step down leads to the board while it keeps running: a step can be “write the to-do list”. While
  you are on another tab, a mini bar above the tab bar shows the step and time (like the mini player in iOS Music, or a Live
  Activity). Tapping it returns to Start. Ending is explicit, behind ⋯.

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
- **Tab roots look like the Board** (21.12.2026): the Routines tab uses the Board's sections (icon · name · count above
  one card), the same card fill and row height, a plain trailing button (▶ like ⋯) and swipe left to delete with Undo. On the Board, swipe right = done.
  Pages one level deeper (New routine, templates) keep the grouped list above.

## 3b. Detail pages

A detail page shows one thing so it can be read at a glance and acted on:

1. Large title (the name; editable in place where it can be changed), icon tile on the left.
2. One muted summary line below (schedule · total time). Tapping it opens the details (the schedule fields) in place.
3. The parts as cards: number · icon · name · minutes. Tapping a card opens that part on its own (a sheet).
4. The main action at the bottom, with the useful consequence as a second line ("ends at 8:36", "2 steps · 30 min").

Templates follow the same pattern: name, short description and source, the steps with a round + to pick single ones,
and **Use all** (or **Use 2 steps**) at the bottom. Picking never changes anything until that button is pressed.

## 4. Buttons

| Kind | Look | Use |
|---|---|---|
| Primary | Filled, `--step` colour (`.rGo` / `.isStep`) | The one next step or Done. One per screen |
| Secondary | Neutral pill (`.pill`) | Other actions, e.g. Start, Start link |
| Destructive | Red text (`--danger`), no fill colour, behind ⋯ or next to Duplicate in a sheet | Delete, Remove. Deleting a routine offers Undo |
| Round secondary | 60 px circle, neutral fill | One frequent secondary action next to the main one, e.g. + step |
| Add (bar) | 44 px circle with +, `.addBtn` | Adding on a tab root: task, routine |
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
- Page padding: 20 px on phones, 28 px from 601 px width. Views and pages are one 760 px column on wide screens.
- Corners follow the theme (`--br`, `--brs`); a group uses `--br` + 2 px so rows look concentric.

## 7. Colour

- Exactly one coloured action per screen: the next step (see [Design](design.md#rules)).
- Icon tiles may carry a routine's or task's colour, tinted at 16 % behind the symbol. That is content, not an action.
  A running routine is the exception (30.12.2026): water, icons and mini bar have the accent colour chosen in Appearance.
- Red only for destructive actions and errors.
- Contrast at least 4.5 : 1 in every theme, light and dark, for normal, muted and red text, on the background and on
  windows (checked by `tests/checks.js`, TC1, TC20, TC23). Symbols and control edges at least 3 : 1 (WCAG 1.4.11).

## 8. Checklist for a new or reworked screen

- [ ] Does the screen have one job? Is everything else one level deeper?
- [ ] One primary action, on the trailing side of the top bar or as the one coloured button?
- [ ] Back is a chevron; Done has an alternative?
- [ ] Lists grouped, separators inset, chevron for drill-in?
- [ ] No more than four type sizes; spacing from the scale?
- [ ] Phone and desktop, light and dark, keyboard only, `tests/checks.js` on both widths?

## Applied so far

- **Routines (20.12.2026):** list shows only your own routines in grouped lists, **+ New routine** at the top right;
  templates on the "New routine" page, each with its own template page (pick steps or use all); a routine is a
  detail page the size of the Routines view (large title, schedule line, step cards, Start with end time, + step,
  ⋯ for start link and delete); a step opens as a sheet (icon, name, duration, optional, move, duplicate, remove,
  Done); history hidden for now (the data is still recorded). Layout ideas came from looking at Routinery; nothing
  of its look, names or content was copied.
- **Whole app (20.12.2026):** checked against the HIG and the BFIT-Bund guide *Barrierefreie mobile Apps* (WCAG 2.1 AA
  / EN 301 549). A running routine stays on Start with a mini bar on the other tabs; one round + for adding on every
  tab; muted and red text raised to 4.5 : 1 in Standard light, Alucard, Catppuccin Latte, Nord light and anksbanks.
- **Start on the iPhone (21.12.2026):** the round + sits at the bottom right, right above Done, within thumb reach;
  the task is centred between the button row (or Up next) at the top and the + at the bottom.
- **Timer on the iPhone (23.12.2026):** the timer is a bar across the width right above Done. The whole bar starts and pauses, and it
  fills up as the time passes; the time opens the durations, skip and reset sit on the right. The bar stays neutral even when starting
  is the next step, so no large coloured block sits below the task. The line below the task shows only in the calm view. The round +
  (64 px) sits at the right above the bar. Tapping the time opens a sheet with a wheel each for
  focus and break, without a keyboard; it saves when it closes. The Undo toast sits above the +. Wider windows have the time below
  the task (since 29.12.2026, as in the iPhone app), with the small duration panel.
- **Board and Routines on the iPhone (22.12.2026):** their round + sits at the bottom right as on Start, but lower
  (just under 20 px above the tab bar), as there is no Done below it. It stays in the
  accent colour, solid, because the list scrolls underneath; the end of the list scrolls clear of it, and the Undo toast
  sits above it. Since 29.12.2026 wider windows have it there too.
- **One layout at every width (30.12.2026):** Start, Board and tabs look like the iPhone app in narrow windows and in the browser on a
  phone too: Done and + in one row, the time as a small button below the task, ⋯ at the top right, the floating tab bar. This
  replaces the timer bar and the round + above Done of 21. and 23.12.; the sheet with the wheels stays.
- **Routines like the focus screen (25.12.2026):** a running routine shows the step, the progress line and what comes next;
  below it one large button (Done) at the bottom, and one quiet row (pause with the time, Skip). A minute more or
  less, the previous step, reading aloud and ending are behind ⋯. The end screen folds the times away. A routine's page has Start
  as the large button with “+ Step” below it; moving, duplicating and removing a step are behind ⋯. A list row says when and how
  long, nothing else. Optional steps say “optional” instead of being set in italics. The same on every screen size.
- **Running routine as in the iPhone app (30.12.2026):** at the top an arrow, a dash per step and ⋯; the time as a small button below the
  step; at the bottom back, Done and skip in one row. The tab bar is gone meanwhile: the arrow leads to the board, the bar there leads
  back. Timer, next step, reading aloud and text size are in ⋯. This replaces the quiet row below Done.
- **iPhone after the HIG check (26.12.2026):** Undo stays in ⋯ and on shaking the iPhone until the tasks change again; with VoiceOver
  its notice has no time limit. The task sheet has Cancel next to Save: only what is saved changes the task, pulling it down still
  saves. A sheet for something new asks before typed text is thrown away and can't be pulled down then. Quiet and red text on the
  tinted card of Now is mixed with the text colour up to 4.5 : 1; “Increase Contrast” shows quiet text in the text colour, with
  stronger lines. Whatever holding something down offers is also in ⋯ or on its page.
