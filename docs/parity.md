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
| Done in the middle of the screen, with + beside it | ✓ | **open** | **open** |
| ⋯ on Start: timer, note, date and next task on and off | ✓ note, date and next task under “Arrange Start” | ✓ | ✓ |
| Arrange Start: up to three modules (date, timer, note, up next, done today) above or below the task | ✓ | – | – |
| “Done” on Start on and off; hidden, it is in ⋯. The same for the completed tasks at the end of the board | ✓ | ✓ | ✓ |
| Note right away while adding a task | ✓ | ✓ | ✓ |
| Lists, bold, underlined and struck through text in notes | ✓ | ✓ | ✓ |
| Steps to tick off in a note (`- [ ]`), Start and the board show the next one; headings, italics and links in notes | ✓ | – (shows the marks) | – (shows the marks) |
| Edit a note with steps entry by entry: write, add, remove, drag to sort, without visible marks | ✓ | – | – |
| Circle to complete a task in the lists on and off; changing its icon there | circle ✓; changing the icon there: in ⋯ of the task | ✓ | ✓ |
| ⋯ on the board and the list: icons, note and date in the rows on and off, sort by date or name, only what is due today or this week | ✓ but without the filter by due date (**open**) | ✓ | ✓ |
| Board with three different surfaces instead of counters, + at the bottom right | ✓ | ✓ | ✓ |
| Colour already while adding; one tap for today, tomorrow or in a week, a calendar for the rest | ✓ | ✓ | ✓ |
| Running routine: only the step, back / done / skip below it, own text size, timer and next step on and off | ✓ | ✓ | ✓ |
| Tab bar with icons only | ✓ | ✓ | ✓ |
| Running routine: the arrow at the top or pulling it down leads to the board, the routine keeps running and the bar leads back | ✓ | ✓ | ✓ |
| Swiping sideways between Start, board and routines | – | ✓ | ✓ |
| Tapping the task on Start opens “Edit task” | ✓ | ✓ | ✓ |
| “Make it my focus” while adding a task | ✓ | ✓ | ✓ |
| Timer off at first; when on, its time as a small button below the task; at the bottom always Done and + in one row | ✓ but on at first | ✓ | ✓ |
| Switch the timer off at its time, and on again | ✓ with ⋯ | ✓ with ⋯ | ✓ |
| Focus timer with start, pause, skip, reset; minutes at the timer | ✓ | ✓ | ✓ |
| Board with Now / Next / Someday, drag & drop, task menu, colours, notes | ✓ | ✓ | ✓ |
| Icons for tasks | ✓ | ✓ | ✓ |
| Due dates, also typed in the text (“tomorrow 3 pm”), with a reminder | ✓ | ✓ | ✓ |
| New and restored tasks go to Next, also when Now is empty | ✓ | ✓ | ✓ |
| Done list with restore, suggestions while adding | ✓ | ✓ | ✓ |
| Clear the Done list | ✓ | ✓ | ✓ |
| Done list as its own page with a timeline by day | ✓ | – | – |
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
| Theme store: seven fixed themes, ten more to add or try out | ✓ | **open** ¹ | **open** ¹ |
| Readable version number with “What’s new” | ✓ | **open** | **open** |
| Light / dark, style, accent colour, wallpaper and font per theme | ✓ | ✓ | ✓ |
| Strength and speed of the wallpaper | ✓ | ✓ | ✓ |
| Fonts to choose from, among them Inter, Nunito, Oswald, Bitter and Caveat | ✓ | ✓ | ✓ |
| Easy-to-read fonts: Atkinson, Lexend, OpenDyslexic | ✓ | ✓ | ✓ |
| Own themes: build, change, delete, sync | ✓ | ✓ | ✓ |
| Same look on all devices | ✓ | ✓ | ✓ |
| App icon: dark and tinted form, choice of colours | – | ✓ | tinted ✓ (Android 13), choice of colours **open** |
| Size of the task | ✓ | ✓ | ✓ |
| Default icon for new tasks | ✓ | **open** | **open** |
| Size of buttons and timer; align left; shapes; emoji; no icons | ✓ | ✓ | ✓ |
| Drawn extras: grain on Papier, viewfinder corners on Taktik, Bauhaus bars | ✓ | – | **open** |

¹ Until then all 17 themes are in one list. The store is written for both, but held back until the native apps are worked on again:
`git revert 38a2316` brings it in. It passed the Android tests; the iPhone part was never built.

## Devices, first start, the rest

| Feature | Web | iPhone | Android |
|---|---|---|---|
| Sync with code, QR and link; device list | ✓ | ✓ | ✓ |
| Sync page: devices first, the code only under “Add device”; copy the code; “New code” and deleting the data on the server, both after a question | ✓ | ✓ | ✓ |
| Copy the tasks once by link or QR, without sync | ✓ | ✓ | ✓ |
| Welcome on the very first start, focus explained once | ✓ | ✓ | ✓ |
| On the very first start: choose one of five routines, or go on without | ✓ | **open** | **open** |
| Begins with focus and the field for the first task; the simple list and routines are in the settings | ✓ | ✓ | ✓ |
| Short tour on Start: add, start, board | ✓ | ✓ can be shown again under Help & feedback | ✓ can be shown again under General |
| Help with a picture of the workflow | ✓ | ✓ | ✓ |
| German and English, switch | ✓ | ✓ in the iOS settings, linked from Mono | ✓ |
| Reset everything with undo | ✓ | ✓ | ✓ |
| Share Mono from the settings: the app or its info page | ✓ | ✓ | ✓ |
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
- **iPhone, the five newer fonts** (Inter, Nunito, Oswald, Bitter, Caveat): the code is in `main` since 1 Jan 2027, but its test run was stopped, so
  they were never built or tried on an iPhone. Check this first when the native apps are next. On Android they passed the tests, but nobody has looked at them on a phone.
- **iPhone, “Same look on all devices” off:** own themes are still synced, only the choice stays on the device.
- **Android, sorting the steps of a routine:** with “Move up” and “Move down” in the menu ⋯ of a step, on the iPhone by dragging.

- **Android, fonts:** Basteleur and OpenDyslexic are the makers' own TTF and OTF files, because Android can't read the web's format
  ([sources](../deploy/fonts/LICENSE.md)). Android has no font like Palatino, so “Elegant” is a lighter form of the serif font.

## Order for Android

Everyday, the appearance and what belongs to Android itself are done (28 Dec 2026). Still open, both small: a choice of colours for
the app icon, and the drawn extras of Papier, Taktik and Bauhaus.

Each step is one or more PRs; the info page and the README follow the next alpha automatically
([release-links.mjs](../tests/release-links.mjs)).
