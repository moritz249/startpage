# Web, iPhone, Android: what each app can do

[← Documentation](README.md) · [Native app](native-app.md) · [iPhone app](../iosApp/README.md) · [Android app](../androidApp/README.md)

As of 25 Dec 2026. The goal is the same scope everywhere. The web app ([`deploy/index.html`](../deploy/index.html)) is the reference.

**Rule:** a pull request that adds or changes a feature updates this table. If one of the apps doesn't get it in the same PR, its
column says **open** and the row is the to-do list. Board, timer, routines and sync rules belong in the core ([`shared/`](../shared)), so
that both phone apps get them at once; only the web app has its own copy, checked against [sync-testdata.json](sync-testdata.json).
Themes, icons and routine templates are generated from the web app ([design-tokens.md](design-tokens.md)).

✓ there · **open** still to be built · – deliberately not, see [below](#deliberate-differences)

## Everyday

| Feature | Web | iPhone | Android |
|---|---|---|---|
| Start with the task, up next, note; Done, pause, next task, undo | ✓ | ✓ | ✓ |
| ⋯ on Start: timer, note, date and next task on and off | **open** (only in the settings) | ✓ | **open** |
| “Done” on Start on and off; hidden, it is in ⋯. The same for the completed tasks at the end of the board | **open** | ✓ | **open** |
| Note right away while adding a task | **open** | ✓ | **open** |
| Lists, bold, underlined and struck through text in notes | **open** (shows the marks) | ✓ | **open** (shows the marks) |
| Circle to complete a task in the lists on and off; changing its icon there | **open** | ✓ | **open** |
| ⋯ on the board and the list: icons, note and date in the rows on and off, sort by date or name, only what is due today or this week | **open** | ✓ | **open** |
| Board with three different surfaces instead of counters, + at the bottom right | **open** | ✓ | **open** |
| Colour already while adding; one tap for today, tomorrow or in a week, a calendar for the rest | **open** | ✓ | **open** |
| Running routine: only the step, back / done / skip below it, own text size, timer and next step on and off | **open** | ✓ | **open** |
| Tab bar with icons only | **open** | ✓ | **open** |
| Swiping sideways between Start, board and routines | – | ✓ | **open** |
| Tapping the task on Start opens “Edit task” | ✓ | ✓ | **open** (only renames) |
| One large button at the bottom of Start: start focus, then Done; below it the running time at the left, “New” at the right | ✓ | changed: see the next line | **open** |
| Timer off at first; when on, its time as a small button below the task; at the bottom always Done and + in one row | **open** | ✓ | **open** |
| Switch the timer off at its time, and on again | ✓ below the task | ✓ with ⋯ | **open** |
| Focus timer with start, pause, skip, reset; minutes at the timer | ✓ | ✓ | ✓ |
| Board with Now / Next / Someday, drag & drop, task menu, colours, notes | ✓ | ✓ | ✓ |
| Icons for tasks | ✓ | ✓ | **open** |
| Due dates, also typed in the text (“tomorrow 3 pm”), with a reminder | ✓ | ✓ | **open** |
| New and restored tasks go to Next, also when Now is empty | ✓ | ✓ | **open** |
| Done list with restore, suggestions while adding | ✓ | ✓ | ✓ |
| Clear the Done list | ✓ | ✓ | **open** (only takes it over from another device) |
| Routines: templates, editor, run, short version, days, reminder, reading aloud | ✓ | ✓ | **open** |
| Start link of a routine | ✓ | ✓ own address `mono-focus:` | **open** |
| Simple mode: one list, without focus, and its options | ✓ | ✓ | **open** |
| Switches for routines, Someday and “Up next”; folding Someday and the note | ✓ | ✓ | **open** |
| Calm view | ✓ | ✓ | ✓ (**open**: by double tap) |
| Notifications: end of a phase, sound, each kind on its own | ✓ | ✓ | ✓ end of a phase and sound; the rest comes with routines and due dates |
| Keep the display on | ✓ | ✓ | ✓ |
| Running timer outside the app | – | ✓ Dynamic Island and Lock Screen | **open** |
| Pause and resume outside the app | – | ✓ Lock Screen, Dynamic Island, widget | **open** |
| Widget with the current task and its icon | – | ✓ Home Screen (with the wallpaper) and Lock Screen | **open** |
| Number of open tasks outside the app | – | ✓ Lock Screen | **open** |
| New task without looking for the app | – | ✓ Lock Screen, Control Center, Action button, Shortcuts | **open** |
| Focus lock for sites and apps | with the Windows and Android shells | – | ✓ (whole device: release build only) |

## Appearance

| Feature | Web | iPhone | Android |
|---|---|---|---|
| All built-in themes, light and dark | ✓ | ✓ | ✓ |
| Light / dark, style, accent colour, wallpaper and font per theme | ✓ | ✓ | **open** |
| Strength and speed of the wallpaper | ✓ | ✓ | **open** |
| Easy-to-read fonts: Atkinson, Lexend, OpenDyslexic | ✓ | ✓ | **open** |
| Own themes: build, change, delete, sync | ✓ | ✓ | **open** (kept, not shown) |
| Same look on all devices | ✓ | ✓ | **open** |
| App icon: dark and tinted form, choice of colours | – | ✓ | **open** |
| Size of the task | ✓ | ✓ | ✓ |
| Size of buttons and timer; align left; shapes; emoji; no icons | ✓ | ✓ | **open** |
| Drawn extras: grain on Papier, viewfinder corners on Taktik, Bauhaus bars | ✓ | – | **open** |

## Devices, first start, the rest

| Feature | Web | iPhone | Android |
|---|---|---|---|
| Sync with code, QR and link; device list | ✓ | ✓ | ✓ |
| Copy the tasks once by link or QR, without sync | ✓ | ✓ | ✓ |
| Welcome on the very first start, focus explained once | ✓ | ✓ | **open** |
| Begins as a simple list; focus, board and routines are added in the settings when wanted | ✓ | ✓ | **open** |
| Short tour on Start: add, start, board | ✓ | ✓ can be shown again under Help & feedback | **open** |
| Help with a picture of the workflow | ✓ | ✓ | **open** (list only) |
| German and English, switch | ✓ | ✓ in the iOS settings, linked from Mono | ✓ |
| Reset everything with undo, recommend the app | ✓ | ✓ | ✓ |
| Send feedback | ✓ | ✓ | **open** |
| Board greeting on a new day | – | – | ✓ |

## Deliberate differences

- **Only in the web app:** keyboard shortcuts, the compact view `?mini`, several windows, installing from the browser and the side list
  on wide screens. A phone has no use for them.
- **Web, timer outside the app and widget:** a website can't offer either.
- **App icon:** a web page can't change the icon of an installed app, so this is only for the phone apps.
- **iPhone, focus lock:** written, but switched off. Apple only allows it with a paid account ([iosApp/README.md](../iosApp/README.md#focus-lock)).
- **iPhone, locking Mono itself:** iOS does this for every app since iOS 18 (hold the icon, “Require Face ID”), so Mono has no lock of its own.
- **iPhone, links:** links to the web app (sync, copied tasks) open the web app, not Mono. Opening them in the app needs a paid account.
  Until then: scan the QR code in the app or paste the link there. For the start link of a routine the app has its own address.
- **iPhone, drawn extras:** at the edges of the screen they would collide with the status bar and the tab bar.
- **iPhone, options where they are used:** the simple list has its options in a menu of its own, and “Up next” can be hidden by holding it.
  Both are also in the settings, as in the web app.
- **iPhone, updates:** Xcode, later the App Store, brings new versions; the app doesn't look for them itself.
- **iPhone, Basteleur and OpenDyslexic:** their licence reserves the font name, so the unchanged web files are used. If an iOS version
  can't read them, Kiosk shows Fraunces and OpenDyslexic is missing from the list.
- **iPhone, “Same look on all devices” off:** own themes are still synced, only the choice stays on the device.

## Order for Android

1. **Everyday:** new tasks to Next, “Edit task”, one large button, clear Done, icons, due dates, then routines and simple mode.
   The core has all of this already.
2. **Appearance:** the look per theme first ([`SharedLook.kt`](../shared/src/commonMain/kotlin/mono/look/SharedLook.kt)), the rest builds on it.
3. **First start:** welcome, tour, the workflow picture, folding Someday.

Each step is one or more PRs and a new alpha; the info page and the README follow automatically
([release-links.mjs](../tests/release-links.mjs)).
