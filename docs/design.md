# Design

[← Documentation](README.md)

## Rules

1. **The next step is obvious at a glance.** Exactly one thing is coloured: the next step (class `.isStep`,
   set by `updateStep()`). All other buttons are neutral.
2. **Little text.** Explanations never appear as body text in the UI; they sit behind a small **i**
   (`.info` with `data-t-tip`). Short feedback (“✓ added”, “Now is full”) may stay visible.
3. **Usable when tired or distracted.** Large touch targets, few choices at once, nothing mysterious
   (no icon without a recognisable meaning), no words broken mid-word.
4. **Keep it simple.** Small usability improvements are welcome; new features or bigger redesigns get proposed first.
5. **Calm while working.** During focus time everything fades out after a while, only the task remains.

How these rules turn into screens (navigation, lists, buttons, type, spacing): [Style guide](style-guide.md).

## Accessibility

- Text contrast at least **4.5 : 1** in every theme, light and dark
- Touch targets at least **44 pt** on touch devices
- Fully usable with the keyboard, visible focus; board with arrow keys, shortcuts behind ⋯ → Help and shortcuts
- Buttons without text have an `aria-label` (via `data-t-aria`)
- Pinch-to-zoom stays allowed

This is checked by [`tests/checks.js`](../tests/checks.js), see [Development](development.md#testing).

## Themes

- 17 themes, each light and dark; light/dark/automatic, font, accent colour, background pattern and size are set per theme.
- Colour roles as CSS variables: `--bg`, `--fg`, `--muted`, `--line`, `--panel`, `--accent2` / `--step`, `--danger`.
- All values and fonts: [THEMES.md](../THEMES.md). Fonts live in `deploy/fonts/` (OFL).
- The native apps take these values from the web app through generated [design tokens](design-tokens.md), never by hand.
- Custom themes save the current adjustments of a theme under a name of your own and are shared via sync.

## Tabs and screen widths

- Four tabs at the bottom on every screen, like in the apps: Start · Board · Routines · Options. Help lives in Options → Help & feedback
- Simple mode (a choice in Options; new users start with focus, existing users keep what they had): only two tabs, Tasks and Options; the board is one list without sections. The choice stands at the top of Options; below it are the options of the list: Someday as its own section (off by default), the button for completed tasks, new tasks at the top or bottom, row size
- A floating capsule at the bottom, icons only (names as tooltips and for screen readers), up to 600 px as wide as the window; Board, Routines and Options are a calm column (760 px) in the middle
- Every width is built like the iPhone app: on Start the time below the task, Done and + in one row above the tabs, everything else behind ⋯ (`dotsMenu`); on the board three surfaces instead of counters and + at the bottom right. What only a desktop has stays: the list beside the task, keyboard, right-click, dragging with the mouse
- From 1000 px, Start shows all tasks beside the current one (Now · Next · Someday, circle = done, click = menu): on the right, or below as three columns (from 720 px height; lower windows fall back to the right). Switch with the button at the top right of the list or under Options → Start, where the list can also be switched off. The list is as tall as its tasks; drag its edges (or use the arrow keys on them) to resize it, double-click for the automatic size. Drag a row to sort it, or onto the big task to make it the focus (`#focusDrop`, only visible while dragging)

## Narrow screens (iPhone)

- The note opens in a field right above the keyboard, so iOS doesn't shift the layout
- Tests run at iPhone width with touch and on desktop (both runs of `checks.js`)
