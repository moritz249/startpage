# Web, iPhone, Android: what each app can do

[← Documentation](README.md) · [Native app](native-app.md) · [iPhone app](../iosApp/README.md) · [Android app](../androidApp/README.md)

As of 29 Dec 2026. The goal is the same scope everywhere. The web app ([`deploy/index.html`](../deploy/index.html)) is the reference.

**Rule:** a pull request that adds or changes a feature updates this table. If one of the apps doesn't get it in the same PR, its
column says **open** and the row is the to-do list. Board, timer, routines and sync rules belong in the core ([`shared/`](../shared)), so
that both phone apps get them at once; only the web app has its own copy, checked against [sync-testdata.json](sync-testdata.json).
Themes, icons and routine templates are generated from the web app ([design-tokens.md](design-tokens.md)).

✓ there · **open** still to be built · – deliberately not, see [below](#deliberate-differences)

## Everyday

| Feature | Web | iPhone | Android |
|---|---|---|---|
| Start with the task, up next, note; Done, pause, next task, undo | ✓ | ✓ | ✓ |
| ⋯ on Start: timer, note, date and next task on and off | ✓ in windows from 601 px, on phones **open** | ✓ | ✓ |
| “Done” on Start on and off; hidden, it is in ⋯. The same for the completed tasks at the end of the board | ✓ in windows from 601 px, on phones **open** | ✓ | ✓ |
| Note right away while adding a task | **open** | ✓ | ✓ |
| Lists, bold, underlined and struck through text in notes | **open** (shows the marks) | ✓ | ✓ |
| Circle to complete a task in the lists on and off; changing its icon there | circle ✓ in windows from 601 px, on phones **open**; changing the icon there: in ⋯ of the task | ✓ | ✓ |
| ⋯ on the board and the list: icons, note and date in the rows on and off, sort by date or name, only what is due today or this week | ✓ in windows from 601 px, but without the filter by due date (**open**); on phones **open** | ✓ | ✓ |
| Board with three different surfaces instead of counters, + at the bottom right | ✓ in windows from 601 px, on phones **open** | ✓ | ✓ |
| Colour already while adding; one tap for today, tomorrow or in a week, a calendar for the rest | **open** | ✓ | ✓ |
| Running routine: only the step, back / done / skip below it, own text size, timer and next step on and off | **open** | ✓ | ✓ |
| Tab bar with icons only | ✓ in windows from 601 px, on phones **open** | ✓ | ✓ |
| Running routine: pulling it down leads to the board, the routine keeps running and the bar leads back | ✓ | ✓ also with the arrow at the top | ✓ also with the arrow at the top |
| Swiping sideways between Start, board and routines | – | ✓ | ✓ |
| Tapping the task on Start opens “Edit task” | ✓ | ✓ | ✓ |
| One large button at the bottom of Start: start focus, then Done; below it the running time at the left, “New” at the right | ✓ on phones; in windows from 601 px as in the next line | changed: see the next line | changed: see the next line |
| Timer off at first; when on, its time as a small button below the task; at the bottom always Done and + in one row | in windows from 601 px ✓, but on at first; on phones **open** | ✓ | ✓ |
| Switch the timer off at its time, and on again | ✓ with ⋯, on phones below the task | ✓ with ⋯ | ✓ |
| Focus timer with start, pause, skip, reset; minutes at the timer | ✓ | ✓ | ✓ |
| Board with Now / Next / Someday, drag & drop, task menu, colours, notes | ✓ | ✓ | ✓ |
| Icons for tasks | ✓ | ✓ | ✓ |
| Due dates, also typed in the text (“tomorrow 3 pm”), with a reminder | ✓ | ✓ | ✓ |
| New and restored tasks go to Next, also when Now is empty | ✓ | ✓ | ✓ |
| Done list with restore, suggestions while adding | ✓ | ✓ | ✓ |
| Clear the Done list | ✓ | ✓ | ✓ |
| Routines: templates, editor, run, short version, days, reminder, reading aloud | ✓ | ✓ | ✓ |
| Start link of a routine | ✓ | ✓ own address `mono-focus:` | ✓ |
| Simple mode: one list, without focus, and its options | ✓ | ✓ | ✓ |
| Switches for routines, Someday and “Up next”; folding Someday and the note | ✓ | ✓ | ✓ |
| Calm view | ✓ | ✓ | ✓ |
| Notifications: end of a phase, sound, each kind on its own | ✓ | ✓ | ✓ |
| Keep the display on | ✓ | ✓ | ✓ |
| Running timer outside the app | – | ✓ Dynamic Island and Lock Screen | ✓ notification, from Android 16 also at the top of the screen |
| Pause and resume outside the app | – | ✓ Lock Screen, Dynamic Island, widget | ✓ notification, widget |
| Widget with the current task and its icon | – | ✓ Home Screen (with the wallpaper) and Lock Screen | ✓ home screen (with the wallpaper) |
| Number of open tasks outside the app | – | ✓ Lock Screen | ✓ in the widget |
| New task without looking for the app | – | ✓ Lock Screen, Control Center, Action button, Shortcuts | ✓ widget, quick settings, holding the app icon |
| Focus lock for sites and apps | with the Windows and Android shells | – | ✓ (whole device: release build only) |

## Appearance

| Feature | Web | iPhone | Android |
|---|---|---|---|
| All built-in themes, light and dark | ✓ | ✓ | ✓ |
| Light / dark, style, accent colour, wallpaper and font per theme | ✓ | ✓ | ✓ |
| Strength and speed of the wallpaper | ✓ | ✓ | ✓ |
| Easy-to-read fonts: Atkinson, Lexend, OpenDyslexic | ✓ | ✓ | ✓ |
| Own themes: build, change, delete, sync | ✓ | ✓ | ✓ |
| Same look on all devices | ✓ | ✓ | ✓ |
| App icon: dark and tinted form, choice of colours | – | ✓ | tinted ✓ (Android 13), choice of colours **open** |
| Size of the task | ✓ | ✓ | ✓ |
| Size of buttons and timer; align left; shapes; emoji; no icons | ✓ | ✓ | ✓ |
| Drawn extras: grain on Papier, viewfinder corners on Taktik, Bauhaus bars | ✓ | – | **open** |

## Devices, first start, the rest

| Feature | Web | iPhone | Android |
|---|---|---|---|
| Sync with code, QR and link; device list | ✓ | ✓ | ✓ |
| Copy the tasks once by link or QR, without sync | ✓ | ✓ | ✓ |
| Welcome on the very first start, focus explained once | ✓ | ✓ | ✓ |
| Begins as a simple list; focus, board and routines are added in the settings when wanted | ✓ | ✓ | ✓ |
| Short tour on Start: add, start, board | ✓ | ✓ can be shown again under Help & feedback | ✓ can be shown again under General |
| Help with a picture of the workflow | ✓ | ✓ | ✓ |
| German and English, switch | ✓ | ✓ in the iOS settings, linked from Mono | ✓ |
| Reset everything with undo, recommend the app | ✓ | ✓ | ✓ |
| Send feedback | ✓ | ✓ | ✓ |
| Board greeting on a new day | – | – | ✓ |

## Deliberate differences

- **Only in the web app:** keyboard shortcuts, the compact view `?mini`, several windows, installing from the browser, the link to the downloads in the settings and the side list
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
- **Android, sorting the steps of a routine:** with “Move up” and “Move down” in the menu ⋯ of a step, on the iPhone by dragging.

- **Android, fonts:** Basteleur and OpenDyslexic are the makers' own TTF and OTF files, because Android can't read the web's format
  ([sources](../deploy/fonts/LICENSE.md)). Android has no font like Palatino, so “Elegant” is a lighter form of the serif font.

## Order for Android

Everyday, the appearance and what belongs to Android itself are done (28 Dec 2026). Still open, both small: a choice of colours for
the app icon, and the drawn extras of Papier, Taktik and Bauhaus.

Each step is one or more PRs; the info page and the README follow the next alpha automatically
([release-links.mjs](../tests/release-links.mjs)).
