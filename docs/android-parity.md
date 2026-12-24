# Android app: feature parity with the web app

[← Documentation](README.md) · [Native app](native-app.md) · [Android app](../androidApp/README.md)

As of 14 Dec 2026 (alpha 6). Goal: the native Android app ([`androidApp/`](../androidApp)) can do everything the web app
([`deploy/index.html`](../deploy/index.html)) does, so it can replace the WebView shell ([`android/`](../android)).
This list compares the two feature by feature and says in which step each gap is closed. Tick a row off in the same PR
that closes it.

## Already in the Android app

Focus screen (task, up next, note, rename by tapping), Done → pause → next task, undo, focus timer with start / pause / skip / reset,
durations at the timer, progress bar, calm view, task size (Aa, pinch), keep the screen on, end of a phase as an exact alarm
(also with the app closed), board with Now / Next / Someday, drag & drop, action menu (focus, move, colour, rename, note,
complete, delete), clear Next, Done list with restore, suggestions from the Done list while adding, new-day board,
sync (code, QR, link, camera scan), focus lock (sites, whole device), share text into Mono, 38 themes in light and dark
with the Bauhaus styles, help (“How it works”), timer on/off.

## Gaps

**Step** says where the gap is closed: **1** sync and core, **2** everyday functions, **3** appearance, **4** first start.
**–** means deliberately not planned for the phone.

| # | Web app | Android today | Step |
|---|---|---|---|
| 1 | Writes its own sync format version `v: 1`; uploads nothing over a payload with a higher `v` | ✓ done (core: `PayloadCodec.FORMAT`, `SyncSession.newer`) | 1 |
| 2 | Device list in sync (PR #15: name, last seen, rename, remove) | ✓ done (alpha 7): adds itself, lists, renames, removes, signs out | 1 |
| 3 | Column names Now / Next / Someday | ✓ done: `Column.NEXT` / `Column.SOMEDAY` (JSON keys stay `backlog` / `later`) | 1 |
| 4 | Language switch German / English in the settings | ✓ done (alpha 6): phone / Deutsch / English | 2 |
| 5 | Continue on another device: tasks as a link `#take=…` and QR code, no server | ✓ done (alpha 6): sends and opens such links (`TaskLink` in the core) | 2 |
| 6 | Reset everything (tap twice, undo afterwards) | ✓ done (alpha 6) | 2 |
| 7 | Share the app (WhatsApp, Telegram, mail, copy link) | ✓ done (alpha 6): Android share sheet | 2 |
| 8 | “New version available” notice | ✓ done (alpha 6): settings show a newer alpha from GitHub releases | 2 |
| 9 | Notification at the end of a phase can be switched off | ✓ done (alpha 6): also sound and vibration | 2 |
| 10 | Accent colour per theme | Theme's own accent only | 3 |
| 11 | Font per theme, including the easy-to-read ones (Atkinson, Lexend, OpenDyslexic) | Theme's own font only | 3 |
| 12 | Wallpaper (gradient, blobs, waves, dots, rings, halftone, crosses, mountains, stars, bubbles, northern lights; slowly moving) | Missing | 3 |
| 13 | Light / dark per theme (`looks`) | One setting for all themes | 3 |
| 14 | Button size and timer size | Task size only | 3 |
| 14a | Tapping the task on Start opens the full “Edit task” page (web version 142) | Tapping only renames | 2 |
| 15 | Layout: align left (grid), shapes instead of symbols ● ▲ ■, emoji instead of icons, no icons at all | Missing | 3 |
| 16 | Drawn theme extras (grain on Papier, viewfinder corners on Taktik, Bauhaus bars) | Missing | 3 |
| 17 | Own themes: save, rename, delete, sync (`custom`, `syncThemes`), same look on all devices (`look`) | Synced ones are kept but not shown | 3 |
| 18 | Welcome (pick a theme) and tour on the very first start | Missing (import from the shell instead) | 4 |
| 19 | Board hint on first open, fold Someday | Hint yes, folding no | 4 |
| 21 | New and restored tasks always go to Next, also when Now is empty (web version 141) | Still become the focus if Now is empty (`Board.add`, `MonoModel.add`) | 2 |
| 24 | On phones one large button at the bottom: start focus, then Done; the other two quiet in a row below (web version 154) | Timer above the task, + as before | 2 |
| 25 | Help starts with a picture of the workflow: collect, pick three, do one (web version 148) | List only | 2 |
| 26 | Routines, Someday and “Up next” each have a switch, a note on Start can be folded away, calm view by double tap (web version 152) | Missing | 3 |
| 20 | Keyboard shortcuts, compact view `?mini`, several windows | – (phone; the share sheet covers quick capture) | – |
| 21 | Focus lock of the whole device in the preview | Needs device owner, so only in the release build that replaces the shell | release |
| 22 | Simple mode: one task list, no focus, timer or routines (`simple`), with its list options (`simpleLater`, `simpleHist`, `simpleNew`, `simpleSize`) | Missing | 3 |
| 23 | Clear the Done list (`historyDel`) | Takes over a clearing from another device, own button missing | 2 |

## Steps

1. **Sync and core** (`shared/`): `v` (#1), column names (#3), then the device list (#2) once PR #15 is merged.
   Checked against [sync-testdata.json](sync-testdata.json).
2. **Everyday functions** (#4–#9).
3. **Appearance** (#10–#17): the per-theme look (`looks`) first, the rest builds on it; generated from the web app where possible,
   like the themes ([design-tokens.md](design-tokens.md)).
4. **First start** (#18, #19).

Each step is one or more PRs and a new alpha; the info page and the README follow automatically
([release-links.mjs](../tests/release-links.mjs)).
