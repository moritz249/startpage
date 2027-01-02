# Ideas and research

[← Documentation](README.md)

As of 1 Jan 2027. Ideas that are recorded but not scheduled. Routines, the optional “when” and the “I'll continue here” note are built.
Planning for the native app is in [native-app.md](native-app.md).

## 1. Routines

Prompted by the app *Routinery* (12 Dec 2026). **In the web app since 18 Dec 2026** (version 77): Routines tab on the
iPhone, “Routines” in the board header and on the home screen (once there is one), key R; run view step by step with its
own timer; synced ([sync-format.md](sync-format.md#5-payload)). The Kotlin core merges them; the native apps don't show them yet.

- **Part of Mono, not a separate app.** Mono stays simple; routines are optional. Anyone who creates none sees nothing of them.
- **A routine is a task with steps**, optionally with a duration per step. Unlike a normal task it does not disappear when
  completed; it stays to be used again.
- **Its own Routines tab**, separate from the board (board = one-off tasks, routines = recurring). The tab is the library:
  build your own routines, perhaps start from templates.
- **Running one:** start it in the tab → it runs step by step in the large focus view, with the timer.
- **A fixed trigger** (“after getting up”) when creating a routine, see the [research](forschung.md#kernfunktionen).
  **No strict streaks** that drop to zero after one missed day.
- **Routines are synced** (decided 12 Dec 2026). The [sync format](sync-format.md) has to be extended so that older
  clients (web or app without routines) don't destroy the data.

**Compatibility (being solved):** the web app used to build its payload from a fixed list of fields and would have
deleted `routines` from the server on its next save. Since 13 Dec 2026 ([PR #4](https://github.com/moritz249/startpage/pull/4))
it keeps unknown fields, sends them back unchanged and writes a version field `v`
([sync-format.md](sync-format.md#5-payload)). Installed PWAs only pick this up after their next update, so routines
should ship some time after that.

Decided 24 Dec 2026: routines are part of the first iPhone version ([parity.md](parity.md)).

## 2. Ideas from the research

- ~~**“I'll continue here” note.**~~ Built 23 Dec 2026 (version 140): when the Now task is switched without being completed,
  a notice offers to note one line on where to pick up. Basis: ready-to-resume plans reduce attention residue (Leroy & Glomb).
- **“Keep going in flow” option for the timer.** The break never starts by itself, but once a focus phase has ended there is no direct way to carry on with it.
  Basis: mixed results on fixed Pomodoro breaks (Biwer et al. 2023, Smits et al. 2025).
- ~~**Optional “when” for Next/Someday.**~~ Built 23 Dec 2026: due date with reminder (versions 134, 135, 137). A concrete
  plan for an open task removes the intrusive thoughts it causes (Masicampo & Baumeister 2011).

## 3. Research

The research behind Mono's features now has its own page: [Forschung hinter Mono](forschung.md) (German). For each feature it
lists the finding, how certain it is, its limits, what follows for the app, and the source.

## 4. Android as a packaged web app (Capacitor test)

Noted 29 Dec 2026, not scheduled. Mo's idea: only Apple native, everything else through the web app. That would leave two
interfaces to maintain instead of three.

- **The test:** package the web app as an Android app with [Capacitor](https://capacitorjs.com) and compare it with the
  native Android app (Alpha 8) on the Galaxy S10e.
- **Still needs its own Android code:** widget, timer notification and blocking. The packaged web app does not bring these along.
- **Windows, Mac, Linux:** the installed web app is enough, no framework needed.
- **iPhone:** stays native.
- **Open decision:** whether Android stays native. To be decided after the test; until then nothing changes.

## 5. Signed Fedora package

Put on hold on 1 Jan 2027 (Mo), not scheduled. Built and tested with a throwaway key in
[PR #152](https://github.com/moritz249/startpage/pull/152), commit `71810cc`, then taken out again because the key is missing.

- **What it does:** the release build signs the RPM, and anyone can check it with `rpmkeys -Kv`.
- **Mo's part, about five minutes:** create the key and store it as the repository secret `MONO_FEDORA_KEY`.
- **Then:** bring the commit back, raise `linux/version`, and add the public key (`deploy/download/mono-fedora.asc`) and its
  fingerprint (`@FINGERPRINT@` in `linux/SETUP.md` and `linux/RELEASE.md`). The log of the `sign` job shows both.
- **Until then:** `dnf install` works with a notice; `rpm -i` refuses the package on Fedora 45.

## 6. Mono in the terminal

Noted 1 Jan 2027 (Mo), not scheduled: the web app comes first.

- **Smallest useful version:** single commands such as `mono`, `mono add "Text"`, `mono done` and `mono sync <code>`, with the same
  tasks as in the web app. No routines, themes or notes.
- **Already there:** the Kotlin core ([`shared/`](../shared)) runs on the JVM with board, timer, storage and encrypted sync;
  [`SyncTool.kt`](../shared/src/jvmMain/kotlin/mono/tools/SyncTool.kt) already shows, adds and completes tasks.
- **Effort (estimate):** about an hour of work for Claude; a full-screen view with keyboard control and a running timer three to four times that.
- **Main risk:** upkeep, one more client that has to follow changes to the sync format. The simple version needs Java; a build
  without it has not been looked into.
- **Order:** commands first, then decide about the full-screen view.

## 7. Elements from Framework7

Noted 2 Jan 2027 (Mo tried [Framework7](https://framework7.io) on a [test page](https://moritz249.github.io/startpage/f7/), code in
[`deploy/f7/`](../deploy/f7)). Not scheduled. Mono does not use the framework: single elements are rebuilt in plain JavaScript.

- **Done:** swipe a board row to the right = done; the highlight in the tab bar glides (both version 191).
- **Ring around the timer:** shows at a glance how much time is left. Risk: less calm during focus, so make it optional.
- **The view moves back when “New task” opens:** looks only. Risk: the keyboard on the iPhone.
- **Already in Mono:** swipe left to delete, swipe back, wheels for the timer lengths.
