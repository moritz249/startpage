# Web app

[← Documentation](README.md)

The whole app is `deploy/index.html`: first the CSS, then the HTML for every view and dialog, and a `<script>` at the end.
There are no modules and no libraries; even the QR code encoder is hand-written. Code comments are in English.

## Sections of the script

Sections are headed `/* ---------- Name ---------- */`; searching for them is faster than going by line numbers.

| Section (as in the code) | Contents |
|---|---|
| Loading and `state` | `load()`, defaults, migrating old data (`state.v`), `save()` |
| Language | `I18N.de` / `I18N.en`, `tr()`, translating the `data-t…` attributes |
| Tick every second | Day change and timer display |
| Themes, Custom themes, Font | Theme table `THEMES`, accent colours, light/dark, saving and sharing custom themes. `FONTS_EASY` (Atkinson, Lexend, OpenDyslexic): own row in the font picker; `body.easyRead` puts them on all text, also where a theme sets its own font |
| Rendering | `render()` builds the home view from `state`; `updateStep()` marks the next step |
| Note | Note below the current task: shown formatted (`#noteV`), a click turns it into its text (`#noteT`, on phones `#noteOv`) |
| Markdown in notes | `noteLines()` reads the lines, `mdInline()` bold, italics and links (DOM nodes, never HTML), `drawNote()` draws the note on Start, on the board and on the task's page. `tickStep()` ticks a step off. With steps, Start shows only the next one (`state.noteAll` = all). With steps or points, the task's page (`#teNoteR`) and the note sheet (`#noteR`) edit entry by entry (`noteRows…`, `rowEl()`, `rowDrag()`; `box.rows` is the model, `rowsText()` writes the Markdown). `mdFormat()` serves the bar (`.mdBar`) and Ctrl/⌘ + B, I |
| Done → pause | 5-second pause after completing a task, then the next one moves up |
| Undo | Remember the state before deleting or completing, show a toast with “Undo”. On touch it can be swiped away (left, right or down) |
| Done list, Suggestions | History (at most 300) as a page with a timeline, one section per day (`#histOv`, `renderHistory()`, `dayText()`; “Clear list” in its ⋯), and suggestions while adding |
| Pomodoro timer | Start, pause, skip, reset, focus time per task |
| Notifications, Keep the screen awake | `signal(kind, …)`: sound and system notification for focus end, break end, routine step, planned routine and task reminder; each can be switched off (settings page `notes`). Wake lock while the timer runs |
| Push | iPhone and iPad only: `pushItems()` lists the coming notifications, `pushNow()` encrypts them and leaves them with the server ([sync-worker/README.md](../sync-worker/README.md)), `push` in `sw.js` shows them |
| Android app | Lock view and calls to `MonoAndroid` (also used by the Windows app) |
| Task list beside the current task | `renderSide()`: the three sections compact on the right of Start in wide windows (from 1000 px, settings `side` and `sidePos`: right or below; size set at its edges: `sideW`, `sideH`, `sideBH`, `null` = automatic). Rows can be dragged within the list or onto the big task (`sideDragStart`, `#focusDrop`) |
| Due date and reminder | `state.due`, `dueChip()` (date in the lists and on Start), `dueTick()` (reminder while open, notice for missed ones). On the iPhone `pushItems()` plans them, at most 14 days ahead, renewed whenever Mono is opened |
| New task | `addTask()`: always to the end of Next, also when Now is empty, and also for tasks brought back from the Done list. Start then offers “Continue with …” (`#next`), which moves the first one to Now and starts the timer. The dialog (`openAdd`, `submitAdd`) also takes icon, colour, note, day and reminder; “As focus” puts the task at the front of Now |
| Date in the text of a new task | `findDate()` reads “morgen 15 Uhr” or “Friday 3pm” (German and English) out of the text; `addRead()` shows it as one button (`#addHit`) instead of Today/Tomorrow/Date, a tap removes it. Unclear cases (two dates, ranges, “jeden …”, “vom …”) are left alone. No regex lookbehind (older Safari) |
| Arrange Start | Page `arrOv` (`openArr`, `renderArr`), from ⋯ on Start and the focus settings. `modOn()`/`setMod()` read and write the switch of each module (`timerOn`, `startNote`, `startDue`, `upNext`, `startToday`), `state.startOrder` holds their order around `task`, `applyOrder()` puts the elements in `#current` in that order. At most `MOD_MAX` (3) |
| ⋯ at the top right of Start and of the board | `dotsMenu()` builds the menu from the state each time it opens. What it shows and hides is kept per device (`SHOWS`: `startNote`, `startDue`, `rowCircle`, `rowNote`, `rowDue`, `boardDone`; off = `body.no-…`; the circle also in the settings, `.circleOn`). `sortTasks()` sorts by date or name, with undo |
| Board, Action menu, Dragging | Three sections, menu (⋯ / right-click / Enter), drag with mouse and touch, keyboard. A click or tap on a task opens it, in the list beside the current task too |
| Edit a task | Page `taskOv` (`openEdit`, `teSync`), opened from the board or by tapping the task on Start; closing leads back to where it was opened: icon, name, note, due date with reminder, colour, section, order; everything is saved right away, the name when the page closes |
| Overlays, Settings | Dialogs, settings with sub-pages (`setGo`; `SET_UP` names the parent of pages two levels deep, e.g. the five below Appearance; `renderLookNav` writes the current choice into its rows) |
| Routines | Library (Today by time, templates in their own box), editor (icon + colour, weekdays + time, step menu), run view step by step with its own timer, voice, short version, history `log`, start link `#routine=<id>`, reminder while open, `mergeRoutines` for sync |
| Tabs | Four tabs at the bottom on every screen: Start · Board · Routines · Options (`showView`, `syncTabs`) |
| Simple mode | `state.simple`: only the task list and Options (`applySimple`, `body.simple`); the three sections stay in the data and are drawn as one list (`flatRows`, `moveFlat`). `state.simpleLater` (off by default, this device only) keeps Someday as its own section below it (`flat`, `areas`). Also this device only: `simpleHist` (button for completed tasks), `simpleNew` (`'top'` = new tasks first, `addTask`), `simpleSize` (`'big'` = larger rows) |
| Install from the browser | Phones and tablets only (`instCan()`): entry in Options and on the welcome screen, link `…/#install`. Android browsers with `beforeinstallprompt` show their own dialog, all others and iOS the steps (`#instOv`). `instKind()` tells which browser can install: on iOS Safari, Chrome, Edge and Firefox (16.4 or newer), on Android all but DuckDuckGo and browsers built into apps; the others are told to open Mono in Safari or Chrome, with the link to copy. In Safari and in Chrome on iOS the steps are a small drawn film (`instFilm()`, `instDraw(t)`), with the path of the Safari version on the device (`instPath()`: 27 page menu left of the address, 26 •••, older “Share” in the bar, iPad at the top); a tap pauses it, with reduced motion it is a plain list. An arrow points to Safari's real button only when the bar's height says it is there (`instPoints()`). On iOS the home screen app has its own storage: opened with `#sync=<code>`, the page names `install.webmanifest` (no `start_url`, so the app starts at that address, code included) and shows the steps; the app then asks once whether to load the tasks (`mono-icon` remembers the code). The code stays in the address only while the steps are open. Fallback without typing: “Copy code” in Safari, “Paste code” in the app (`#conOv`) |
| Continue on another device | Tasks compressed into a link `#take=…`, no server |
| QR code | Encoder (byte mode, level M, versions 1–10) |
| Sync | see [Sync format](sync-format.md) |
| Updates | Register the service worker, “New version available” notice |
| Tour, Startup | First launch, welcome, choice of five routines (`welcomeStep()`, templates with `top`), tour |

## Stored data

| Storage | Key | Contents |
|---|---|---|
| `localStorage` | `startpage-v1` | the whole `state` as JSON |
| `localStorage` | `startpage-sync` | sync session `{ code, rev, last, at, extra, devices }` |
| `localStorage` | `mono-push` | iPhone: random id for planned notifications and the last plan sent (only this device) |
| `localStorage` | `mono-device` | this device's id and optional own name for the device list in sync `{ id, name? }` |
| `localStorage` | `mono-icon` | installed iPhone app: the sync code its icon carries, once used, so it doesn't ask again |
| `localStorage` | `startpage-sync-url` | testing only: a different sync server |
| `sessionStorage` | `mono-reset` | state before “Reset everything”, for undo |

Fields in `state` (defaults are at `let state = Object.assign(…)`):

| Group | Fields | Synced? |
|---|---|---|
| Tasks | `now`, `backlog`, `later`, `doneText`, `history`, `historyDel`, `colors`, `icons`, `spent`, `notes`, `due` (yes); `dueRang` = reminders already shown (no) | partly |
| Routines | `routines`, `routinesDel` (yes); `rrun` = running routine `{ id, idx, short, redo, i, t0, endsAt, left, marks, st, s0, pz, pAt, rang }`, `rvoice`, `rremind` (no) | partly |
| Timer | `timer`, `focusMin`, `breakMin` (yes); `timerOn`, `notify`, `sound`, `noteOff`, `awake` (no) | partly |
| Look | `theme`, `looks`, `lookBase`, `variants`, `accents`, `lookAt` (time of the choice), `syncThemes` (switch, per device) | the selected theme with its choices, unless `syncThemes` is off |
| Sizes and layout | `taskScale`, `btnScale`, `timerScale`, `grid`, `shapes`, `emoji`, `emojiAnks`, `noIcons`, `upNext`, `startToday`, `startOrder`, `noteFold`, `noteAll`, `side`, `sidePos`, `sideW`, `sideH`, `sideBH`, `startNote`, `startDue`, `rowCircle`, `rowNote`, `rowDue`, `boardDone` | no |
| Custom themes | `custom`, `customDel` (own background colours in `bgs`, icon choice in `look.icons`) | yes, unless `syncThemes` is off |
| Lock (apps) | `siteBlock`, `lockArm`, `blockOff`, `blockCustom` | no |
| Onboarding | `tour`, `welcomed`, `boardTip`, `glowed`, `laterOpen`, `introSeen` | no |
| Other | `simple`, `routOn`, `laterOn`, `lang`, `lastDay`, `v` | no |

- **Tasks have no IDs.** The text is the key for colour, time and note; duplicate texts are rejected when adding.
  `save()` removes colours, times and notes whose task no longer exists.
- **Old data:** `state.v` counts migrations; on load, old fields are moved over (e.g. `mode`, `wallpaper`, `font`,
  `highlight`, `kioskColor`, `details`, `current`). Append new migrations there, never remove old ones.

- **Several windows:** open Mono tabs and the extension popup pick up each other's changes via the `storage` event instead of
  overwriting them on the next save.

## Compact view (`?mini`)

With `?mini` in the address, Mono shows only the current task, the timer with pause and done, and a field for new tasks.
The browser extension's popup uses this view; Mono reports its height to the popup via `postMessage`, and ↗ asks the popup to
bring the full Mono tab to the front. See [Apps](apps.md#chrome-and-edge-new-tab-and-popup).

## Languages

- German and English, starting with the browser language, switchable in the settings.
- Texts in the HTML carry `data-t` (content), `data-t-aria`, `data-t-title`, `data-t-ph` (placeholder) or `data-t-tip` (text behind the info button).
- In the script: `tr('key', …)`. If an English text is missing, the German one is used.
- Always add new texts to `I18N` in **both** languages.

## Offline and updates

- `deploy/sw.js` loads from the network first and falls back to the last loaded version when offline.
- **Bump `VERSION` in `sw.js` on every change to shipped files.** That is how the app detects a new version and shows
  “New version available”.
- New files that should work offline go into `ASSETS` in `sw.js`.

## Info page

`deploy/info/index.html` is a separate page with an introduction and downloads.
One screen with one button for the visitor's device, below it the three steps. The waves are those of the app's welcome screen (`.wWaves` in `deploy/index.html`); the motion is CSS only and off with reduced motion. The three shapes play once, the circle stays. Colours and logo are the same as on the welcome screen; change them in both files.
“Los geht’s” and “Mono öffnen” lead there with a view transition (`view-transition-name: sea`): the water flows over into the app's waves. Browsers without it just open the app.
The app links to the page under Options → Website (`#lnkGet`).
The download rows (one per device, with steps to unfold) are generated by
`node tests/release-links.mjs` from the repository (alpha number in `androidApp/preview.properties`, app versions, file sizes,
dates of the last commit); the workflow `links.yml` fails if they are out of date. When the page loads, it also asks the GitHub
API for the newest `android-preview-N` release and shows its date and size (or a newer alpha), so the Android alpha link is
right even before the page is regenerated. The list of all devices stays hidden until “Andere Geräte”, the address `info/#download` or a download opens it, with the visitor's own device on top. See [Development](development.md#building-and-shipping-the-apps).
