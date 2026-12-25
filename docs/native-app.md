# Mono native: stack, requirements, design

[← Documentation](README.md) · [Project README](../README.md)

As of 25 Dec 2026 · Status: phase 1 (core) built in [`shared/`](../shared); phase 4 (native Android) built in [`androidApp/`](../androidApp),
alpha 6 published (fixed preview key since alpha 5, so later alphas install over it), alpha 2 confirmed on a phone. The iPhone app
(phase 2) is built in [`iosApp/`](../iosApp), tested on Macs since 24 Dec 2026 and, since 25 Dec, installed from Xcode on a first real
iPhone. What each app can do: [parity.md](parity.md). **Next: everyday use on the iPhone, then the App Store** ([steps](../iosApp/APP-STORE.md), German).
**Decided 14 Dec 2026:** the web app stays plain JavaScript and does not move onto the Kotlin core. Web app and core are kept in
step through the shared test vectors in [sync-testdata.json](sync-testdata.json), which both sides check in CI.
Recorded ideas are in [ideas.md](ideas.md), the research on the core features in [forschung.md](forschung.md) (German).
The sync format is specified in [sync-format.md](sync-format.md), with test vectors in [sync-testdata.json](sync-testdata.json).

**Goal:** a native iPhone app first, then Android, maybe desktop later. The existing web app keeps running and syncs with
the native apps through the existing Cloudflare Worker, so the native core must reproduce the sync format exactly.

## 1. Tech stack

### Languages

| Language | Used for |
|---|---|
| **Kotlin 2.x** | Shared core (`shared/`), Android app (`androidApp/`, Jetpack Compose) |
| **Swift 6** | iPhone UI, widget, Shortcuts, Live Activity, focus lock |
| Kotlin script (Gradle KTS) | Building the core |
| JavaScript | Web app and sync worker, unchanged |
| Java, C# | Existing Android and Windows shells until they are replaced; `BlockVpn` stays Java in the native Android app |

### Tools and libraries

| Area | Choice | Note |
|---|---|---|
| Core: JSON | `kotlinx.serialization` | Payload from sync-format.md as data classes, 1:1 |
| Core: concurrency | `kotlinx.coroutines` | `StateFlow` for state, debouncing sync |
| Core: HTTP | Ktor Client | Darwin engine on iOS, OkHttp/CIO on the JVM |
| Core: crypto | `cryptography-kotlin` | SHA-256 and AES-GCM; provider "optimal": JDK on the JVM, CryptoKit (AES-GCM) and CommonCrypto (SHA-256) on iOS |
| Core: files | `kotlinx-io` | One JSON file; on iOS in the app's own folder, in the App Group container once quick capture needs it |
| Core ↔ Swift | `CoreBridge` in `shared/src/iosMain` | Turns `StateFlow` and `suspend` into callbacks. SKIE was planned, but one small class does it without a compiler plugin that has to follow every Kotlin version |
| iOS UI | SwiftUI, `@Observable` | Hence minimum **iOS 17** |
| Notifications | UserNotifications | End of a focus or break phase or of a routine step, due tasks, planned routines |
| QR code | VisionKit (scan), Core Image (display) | |
| Quick capture | App Intents, Share Extension | Share the file through the App Group |
| Widget | WidgetKit | Built; reads a small copy from the App Group, not the file itself |
| Live Activity | ActivityKit | Running timer on the Lock Screen and in the Dynamic Island |
| Focus lock | FamilyControls, ManagedSettings, DeviceActivity | Needs an entitlement approved by Apple |
| Core tests | `kotlin.test` on the JVM | Runs on Windows, uses `sync-testdata.json` |
| iOS tests | XCTest (UI tests) | Also take the App Store screenshots |
| Build | Gradle, Xcode | Xcode requires a Mac |
| CI | GitHub Actions | Core tests on Linux; the iPhone app on a macOS runner (`ios.yml`) |

**Why Kotlin Multiplatform plus SwiftUI:** the core (model, board rules, timer, sync, encryption) is written once and shared with
Android later, and it can be built and tested without a Mac. SwiftUI keeps the iPhone app feeling native, and the Screen Time API
and Live Activities are only available from Swift anyway. Alternatives considered: Compose Multiplatform on iOS (less native feel,
still needs Swift for Screen Time), Rust (mobile tooling still rough), pure Swift (fastest to a first iPhone build, but the core
would have to be rewritten for Android).

## 2. Requirements

### Functional

**M** = part of the iPhone MVP (phase 2), **E** = extension (phase 3), **–** = not planned for now.

| ID | Requirement | |
|---|---|---|
| F-01 | The top task in Now is shown large in the middle | M |
| F-02 | Add a task: as focus (Now) or to Next; a duplicate text is rejected, with a hint where it already is | M |
| F-03 | Complete a task: it moves to the Done list (with its focus time), a short pause is shown, the next task moves up | M |
| F-04 | Board with Now (at most 3), Next, Someday: view, move (drag), reorder, delete with undo | M |
| F-05 | Rename a task; colour, note and focus time move with it | M |
| F-06 | Colour per task (6 colours or none) | M |
| F-07 | Note per task (at most 2000 characters) | M |
| F-08 | Focus timer: alternating focus and break, start, pause, skip, reset, adjustable lengths | M |
| F-09 | The end of a phase is announced with a notification, even when the app is closed | M |
| F-10 | Focus time is tracked per task | M |
| F-11 | View the Done list (at most 300 entries) | M |
| F-12 | Turn on sync: generate a code, show it as QR code and text | M |
| F-13 | Join with an existing code: scan the QR code, paste the link or the code | M |
| F-14 | Turn off sync, new code (the old blob is deleted) | M |
| F-15 | Appearance per device: light/dark following the system, a few themes, task size | M (few themes), E (all) |
| F-16 | English and German, following the system language | M |
| F-17 | Quick capture without opening the app: Shortcut/Siri, widget, share sheet | E |
| F-18 | Running timer as a Live Activity | E |
| F-19 | Focus lock: block selected apps and websites during focus | E |
| F-20 | Create and sync custom themes | M |
| F-21 | Icon per task, due date with an optional reminder, also recognised in the text (“tomorrow 3pm”) | M |
| F-22 | Routines: templates, editor, schedule with reminder, running step by step with timers | M |

### Non-functional

| ID | Requirement |
|---|---|
| N-01 | **Offline first:** everything works without a network; sync catches up once online |
| N-02 | **No account**, no ads, no tracking, no analytics |
| N-03 | **End-to-end encrypted:** neither the code nor the content leaves the device unencrypted |
| N-04 | **Compatible with the web app:** reads and writes exactly the format in sync-format.md; every case in `sync-testdata.json` passes |
| N-05 | Unknown payload fields (e.g. `themes`) are preserved when writing |
| N-06 | The timer is correct after the app is killed or the device restarts (it is derived from timestamps) |
| N-07 | Usable with VoiceOver and Dynamic Type, touch targets at least 44 pt, contrast at least 4.5:1 |
| N-08 | Launch to visible task under 1 second; capture via Shortcut under 2 seconds |
| N-09 | Core covered by tests (board, timer, sync, merge); core tests run without a Mac |
| N-10 | Help texts only behind an info button, no explanatory prose in the UI |

### Constraints

- A Mac with Xcode for anything iOS (there is one, but not always at hand; pull requests are also tested on GitHub's Macs);
  a paid developer account for TestFlight, Live Activities in the App Store and the focus lock. Until then, phase 1 (the core) needs no Mac.
- The sync server stays the existing worker; no new backend.
- Tasks have no IDs; the text is the key (because of the web app).

### App Store requirements

From the audit against the [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/) (version of 16 October 2026), on 22 Dec 2026:

- **Native UI, no wrapped web app** (4.2). Lead with task, board and focus, not with the timer: simple timers count as a saturated category (4.3 b).
- **Settings link to the privacy policy, support and licenses** (5.1.1, 1.5, 5.2): `deploy/privacy/`, `deploy/support/`, `deploy/licenses/`.
- **Sync data can be deleted in the app** (5.1.1), like “Delete data from the server” in the web app. Done, in the core since 24 Dec 2026.
- **No update check and no code loaded at runtime** (2.5.2). “Share app” points to the App Store; no mention of or links to other mobile platforms (2.3.10).
- **QR scan:** clear camera purpose string, and typing the code stays possible (5.1.1).
- **Focus lock** through the Screen Time API only, free of charge (4.10). Do not port the Android VPN: VPN apps need an organization account (5.4).
- **Routine templates** name living people (Tim Ferriss, Bill Gates). They stay for now; look at it again before submitting, it could read as an endorsement (5.2.1).
- **Name:** “Mono Task – Focus Day Planner” is already in the store; pick a distinct name (2.3.7, 4.1 c).
- **Sync capacity:** the free KV plan allows 1,000 writes a day for all users together; check before a public release (2.1).
- **Review notes** include a sync code with sample tasks (2.1).

## 3. Structure

```mermaid
flowchart TB
  subgraph iPhone
    app["iosApp (SwiftUI)"]
    ext["Widget · Shortcut · Share"]
    file[("mono.json<br/>App Group container")]
    defaults[("UserDefaults<br/>per-device appearance")]
  end
  subgraph shared["shared (Kotlin Multiplatform)"]
    ctrl["MonoController"]
    domain["Board · FocusTimer"]
    sync["SyncEngine · SyncCrypto · Merger · SyncApi"]
    store["FileStateStore"]
  end
  web["Web app (deploy/index.html)"]
  worker[("Cloudflare Worker<br/>encrypted blobs only")]

  app --> ctrl
  ext --> ctrl
  app --> defaults
  ctrl --> domain
  ctrl --> store --> file
  ctrl --> sync --> worker
  web --> worker
```

- **`shared`** contains everything that is synced, plus the rules for it. No UI and no platform APIs except file, HTTP and crypto.
- **`iosApp`** renders state and forwards input to the `MonoController`. Appearance, notifications, Live Activity and focus lock are iOS-only.
- **The widget** runs as a separate process and only reads a small copy (`glance.json`) that the app writes into the App Group container.
- **Shortcut and Share** (not built yet) run as separate processes. They use the same core and the same file in the App Group container;
  writes go through `NSFileCoordinator` so the app and its extensions never overwrite each other.

### Folders

```
shared/
  src/commonMain/kotlin/mono/
    model/    MonoState, Done, TimerState, TaskColor, Column
    board/    Board, TaskDetails (icon, due date), DateWords (“tomorrow 3pm”)
    routine/  Routine, RoutineRun
    look/     CustomTheme
    timer/    FocusTimer
    sync/     SyncCode, SyncCrypto (+ SyncKeys), PayloadCodec, Merger, SyncApi (+ HttpSyncApi), SyncEngine
    store/    StateStore (+ Persisted, MemoryStateStore, FileStateStore)
    Clock.kt, MonoController.kt
  src/commonTest/kotlin/   tests of board, timer, merge, engine, HTTP and controller
  src/jvmTest/kotlin/      test vectors from docs/sync-testdata.json, file storage
  src/jvmMain/kotlin/      mono/tools/SyncTool.kt: command-line sync check (no expect/actual needed so far)
androidApp/        native Android app (Compose), see androidApp/README.md
iosApp/
  Mono/            app, views, AppModel, services
  MonoWidget/      widget and Live Activity
  MonoShared/      data the app passes to them
  MonoIntents/     Shortcuts (App Intents)
  MonoShare/       share extension
  MonoShield/      focus lock (DeviceActivity extension)
```

## 4. Class diagram: core

`ByText<V>` stands for `Map<String, V>`, keyed by task text.

```mermaid
classDiagram
  direction LR

  class MonoState {
    +now: List~String~
    +backlog: List~String~
    +later: List~String~
    +doneText: String?
    +history: List~Done~
    +colors: ByText~TaskColor~
    +spent: ByText~Long~
    +notes: ByText~String~
    +timer: TimerState
    +focusMin: Int
    +breakMin: Int
    +extras: JsonObject
  }
  class Done {
    +t: String
    +at: Long
    +ms: Long?
  }
  class TimerState {
    +mode: TimerMode
    +running: Boolean
    +endsAt: Long
    +left: Long?
    +task: String?
    +at: Long
    +runFrom: Long
  }
  class TimerMode {
    <<enumeration>>
    FOCUS
    BREAK
  }
  class TaskColor {
    <<enumeration>>
    RED
    ORANGE
    YELLOW
    GREEN
    BLUE
    PURPLE
  }
  class Column {
    <<enumeration>>
    NOW
    NEXT
    SOMEDAY
  }
  MonoState *-- Done
  MonoState *-- TimerState
  TimerState --> TimerMode
  MonoState --> TaskColor

  class Board {
    <<object>>
    +MAX_NOW = 3
    +HISTORY_MAX = 300
    +add(s, text, col) AddResult
    +complete(s, now) MonoState
    +move(s, text, col, index) MonoState
    +rename(s, old, new) MonoState
    +remove(s, text) MonoState
    +setColor(s, text, color) MonoState
    +setNote(s, text, note) MonoState
  }
  class FocusTimer {
    <<object>>
    +start(s, now) MonoState
    +hold(s, now) MonoState
    +skip(s, now) MonoState
    +reset(s, now) MonoState
    +remaining(s, now) Long
    +creditFocus(s, now) MonoState
  }
  Board ..> MonoState
  Board ..> Column
  FocusTimer ..> MonoState

  class MonoController {
    +state: StateFlow~MonoState~
    +syncStatus: StateFlow~SyncStatus~
    +dispatch(action)
    +startSync(code)
    +stopSync()
  }
  class StateStore {
    <<interface>>
    +load() MonoState?
    +save(s)
  }
  class FileStateStore
  class Clock {
    <<interface>>
    +now() Long
  }
  StateStore <|.. FileStateStore
  MonoController --> StateStore
  MonoController --> Clock
  MonoController ..> Board
  MonoController ..> FocusTimer
  MonoController --> SyncEngine

  class SyncSession {
    +code: String
    +rev: Int
    +last: String?
    +at: Long
  }
  class SyncCode {
    <<object>>
    +generate() String
    +normalize(input) String
    +format(code) String
    +fromLink(url) String?
  }
  class SyncKeys {
    +id: String
    +key: ByteArray
    +derive(code)$ SyncKeys
  }
  class SyncCrypto {
    <<object>>
    +encrypt(key, text) String
    +decrypt(key, data) String
  }
  class PayloadCodec {
    <<object>>
    +encode(s) String
    +decode(json) MonoState
  }
  class Merger {
    <<object>>
    +merge(remote, local) MonoState
  }
  class SyncApi {
    +get(id) Remote
    +put(id, base, data) PutResult
    +delete(id)
  }
  class SyncEngine {
    +session: SyncSession?
    +syncNow(local) SyncOutcome
  }
  SyncEngine --> SyncApi
  SyncEngine --> SyncSession
  SyncEngine ..> SyncKeys
  SyncEngine ..> SyncCrypto
  SyncEngine ..> PayloadCodec
  SyncEngine ..> Merger
  SyncKeys ..> SyncCode
```

Notes:
- **Everything in `Board`, `FocusTimer`, `Merger` and `SyncCrypto` is a pure function:** state in, new state out, time passed as a
  parameter. That makes them easy to test and directly checkable against `sync-testdata.json`.
- `TimerState.runFrom` exists only locally; `PayloadCodec` drops it when writing (like `syncTimerOf` in the web app).
- `extras` holds unknown fields and writes them back unchanged (N-05). Icons, due dates, routines and custom themes live there too: `TaskDetails`,
  `Routines` and `CustomThemes` read and change single entries, so fields added by a newer client survive.
- `MonoController` is the only place with side effects: saving, triggering sync (debounced by 1.5 s), publishing state.

## 5. Class diagram: iPhone

```mermaid
classDiagram
  direction LR
  class MonoApp {
    <<App>>
  }
  class AppModel {
    <<Observable>>
    +state: MonoState
    +syncStatus: SyncStatus
    +add(text, asFocus)
    +complete()
    +startTimer()
  }
  class DeviceSettings {
    +theme: String
    +taskScale: Int
    +language: String
  }
  class FocusView
  class BoardView
  class AddTaskSheet
  class TimerView
  class SyncView
  class QRScannerView
  class NotificationScheduler {
    +schedulePhaseEnd(at, mode)
    +cancel()
  }
  class LiveActivityController {
    +start(task, endsAt)
    +update(state)
    +end()
  }
  class FocusShield {
    +requestAuthorization()
    +pickApps()
    +shieldOn()
    +shieldOff()
  }
  class MonoController {
    <<Kotlin>>
  }
  MonoApp --> AppModel
  MonoApp --> DeviceSettings
  AppModel --> MonoController
  AppModel --> NotificationScheduler
  AppModel --> LiveActivityController
  AppModel --> FocusShield
  FocusView --> AppModel
  BoardView --> AppModel
  AddTaskSheet --> AppModel
  TimerView --> AppModel
  SyncView --> AppModel
  SyncView --> QRScannerView
```

`AppModel` observes `MonoController.state` and reschedules the notification (`endsAt`) on every timer change. Live Activity and
widget (`Glance`) hook in at the same point, as does the focus lock (phase 3).

## 6. Flows

### 6.1 Quick capture via Shortcut (phase 3)

```mermaid
sequenceDiagram
  actor U as User
  participant I as AddTaskIntent
  participant C as MonoController
  participant B as Board
  participant F as FileStateStore
  participant S as SyncEngine
  U->>I: "Mono: prepare taxes"
  I->>C: dispatch(Add "prepare taxes", NEXT)
  C->>F: load()
  C->>B: add(state, text, NEXT)
  alt text already exists
    B-->>C: Duplicate(column)
    C-->>I: error
    I-->>U: "already in Next"
  else new
    B-->>C: Added(newState)
    C->>F: save(newState)
    C->>S: syncNow(newState)
    I-->>U: "Added to Next"
  end
```

### 6.2 Sync with a conflict

```mermaid
sequenceDiagram
  participant C as MonoController
  participant E as SyncEngine
  participant W as Worker
  C->>E: syncNow(local)
  E->>W: GET /v1/id
  W-->>E: rev 7, data
  alt rev 7 greater than session.rev
    E->>E: decrypt, Merger.merge(remote, local) if needed
    E->>E: session.rev = 7, last = remote
    E-->>C: apply new state
  end
  E->>W: PUT base 7, data
  alt another device was faster
    W-->>E: 409, rev 8, data
    E->>E: merge, retry (at most 3 attempts)
    E->>W: PUT base 8, data
  end
  W-->>E: rev 9
  E->>E: session.rev = 9, last = sent
  E-->>C: ok
```

### 6.3 Pairing via QR code

```mermaid
sequenceDiagram
  actor U as User
  participant P as Web app (PC)
  participant V as SyncView (iPhone)
  participant C as MonoController
  participant W as Worker
  U->>P: turn on sync
  P->>P: generate code, show QR with #sync=code
  U->>V: scan QR
  V->>C: startSync(SyncCode.fromLink(url))
  C->>W: GET /v1/id
  W-->>C: web app state
  C->>C: decrypt, merge with own tasks
  C->>W: PUT base rev
  C-->>V: connected
```

### 6.4 Timer

```mermaid
stateDiagram-v2
  [*] --> FocusReady
  FocusReady --> FocusRunning: start
  FocusRunning --> FocusPaused: hold
  FocusPaused --> FocusRunning: start
  FocusRunning --> BreakReady: endsAt reached / skip
  FocusPaused --> BreakReady: skip
  BreakReady --> BreakRunning: start
  BreakRunning --> FocusReady: endsAt reached / skip
  FocusRunning --> FocusReady: reset
  FocusPaused --> FocusReady: reset
  BreakRunning --> FocusReady: reset
```

- **Running:** `endsAt` is set; the remaining time is always recomputed as `endsAt − now`.
- **Paused:** `left` holds the remaining time, `endsAt` is 0.
- Every transition sets `timer.at`; during sync, the newer `at` wins.
- On pause, phase end, skip and reset, `creditFocus` adds the elapsed focus time to the task (`spent`).
- On start, the app schedules a notification for `endsAt` and cancels it on pause.

## 7. Roadmap

| Phase | Scope | Needs a Mac? | Done when … |
|---|---|---|---|
| **0 · Specification** | Sync format as its own document, test vectors generated from the web app | no | ✓ done: [sync-format.md](sync-format.md), [sync-testdata.json](sync-testdata.json) |
| **1 · Core** | `shared/` with model, board, timer, sync, store; tests on the JVM | no | ✓ built, see [Core status](#9-core-status); still open: a run against a deployed test worker |
| **2 · iPhone MVP** | Requirements marked M | yes | Built, first version runs on a real iPhone (25 Dec 2026, from Xcode); still open: sync with the web app and notifications confirmed there, TestFlight |
| **3 · iPhone extensions** | Live Activity and widget (built), quick capture, focus lock (written, switched off: [iosApp/README.md](../iosApp/README.md#focus-lock)) | yes, paid account | Family Controls entitlement approved |
| **4 · Native Android** | Jetpack Compose on the same core, replaces the WebView shell | no | Built, see [Android status](#10-android-status); still open: a real device, then replace `Mono.apk` |
| **5 · Desktop (maybe)** | Compose Multiplatform; the web app stays either way | – | – |

## 8. Open questions

- ~~Does the CryptoKit provider decrypt the web app's blobs?~~ Yes, `sync-testdata.json` runs in the iPhone simulator in CI
- ~~How routines extend the payload~~ solved 18.12.2026: fields `routines`/`routinesDel`, `v` stays 1 ([sync-format.md](sync-format.md#5-payload)); the core merges them, the iPhone app shows them, Android not yet
- ~~Minimum version, themes in the MVP~~ iOS 17; all 17 tiles, Bauhaus only as Raster
- Repository: keep building here or create a separate `mono` repository
- Keep the Android WebView shell until the native Android app reaches feature parity?
- ~~Routines in the iPhone MVP or after it~~ in it, built 24 Dec 2026
- Ideas from the research: “I'll continue here” note (built in the web app), “keep going in flow” timer option ([ideas.md](ideas.md#2-ideas-from-the-research))

## 9. Core status

Built in [`shared/`](../shared), as of 13 Dec 2026 (54 tests). Run the tests with `./gradlew :shared:jvmTest`; see [development.md](development.md#native-core).

**Checked against the web app**
- Every case in `sync-testdata.json` passes: codes, IDs, keys, normalising, decrypting the web app's blobs, and merging.
  The payload the core writes is byte for byte the web app's `JSON.stringify` output.
- 2000 random merge cases computed with the web app's own `mergeSync` gave identical results (one-off check, not part of the tests).
- Blobs encrypted by the core decrypt with the web app's `decryptStr`.
- Like the web app, the core keeps the device list (`devices`): `Devices.touch` writes this device's entry before an upload,
  a removed device signs itself out (`SyncSession.signedOut`, `MonoEvent.SignedOut`).
- Like the web app, the core writes `v: 1` first and only reads a payload with a higher `v`: it merges it locally but uploads
  nothing over it (`SyncSession.newer`; the Android app then says another device runs a newer Mono).
- End to end with `sync-worker/worker.js` running locally: the web app's sync code uploads, `syncTool` adds and completes tasks,
  the web app's code reads the result back; notes, emoji and custom themes survive.

**Where the core deliberately differs from the web app**
- `Board.rename` works for any open task and refuses a text that already exists (the web app only renames the focus and doesn't check).
- `Board.add` with `Column.NOW` puts the task in front (it becomes the focus); without a column it behaves like the web app.
- Merging custom themes doesn't check the base theme (the core doesn't know the web app's themes); the web app still drops unknown ones.

**Not covered yet**
- Device settings (theme, size, language, timer on/off) are not part of the core; they stay per device in the app.

## 10. Android status

Built in [`androidApp/`](../androidApp), as of 13 Dec 2026: Jetpack Compose (Material 3, Papier colours) on `shared/` through its
JVM target. Build and test commands, and what the app does compared with the shell: [androidApp/README.md](../androidApp/README.md).

**How it fits the core**
- `MonoApp` owns one `MonoController` with `FileStateStore` (`files/mono.json`) and `HttpSyncApi`; every screen reads its `StateFlow`.
- `MonoModel` adds what the web app does around the data: auto-start when a task becomes the focus, the lock when focus starts,
  the short pause after Done, pulling the next task. Device settings (theme, task size, timer on/off, lock) stay in the app (`DeviceSettings`).
- The focus lock is the shell's code (device owner Lock Task, `BlockVpn`, alarms), moved into `FocusLock`; preferences and
  component names are unchanged, so an update over the shell keeps the device owner and a running lock.
- The end of a phase is an exact alarm (`PhaseAlarm`), so it rings with the app closed; the shell only rang while the WebView ran.
- First start: `WebImport` reads the shell's `localStorage` in a hidden WebView and takes over tasks, sync code and lock settings.

**Checked**
- `./gradlew :androidApp:testDebugUnitTest`: 46 tests on the JVM (Robolectric). Site codes against `BlockVpn`, lock time limits,
  import of a real `localStorage` sample, the model's auto-start / pause / next task / lock on start, board drag with real touch
  gestures, timer durations, calm view, task size, new day, and screens rendered with Roborazzi (light, dark, German, lock view,
  add sheet, board menu, sync with QR, dragging) and looked at by eye.
- `assembleRelease`, `assemblePreview` and `assembleDebug` build without warnings.
- Alpha 2 (“Mono Preview”, optimised build) installs and works on a phone (Galaxy S10e, 13 Dec 2026).

Feature gaps against the web app, and the order in which they are closed: [parity.md](parity.md).

**Not checked yet**
- Alpha 5 and 6 on a phone (alphas 3 and 4 did not install over alpha 2 on the Galaxy S10e: each alpha had a new random key). Not yet confirmed on the device at all: sync, alarms with the app
  closed, notifications, site block, QR scanning, sharing; device owner lock and the import from the shell need the release build.
- Custom themes, the appearance extras (accent colour, font, wallpaper, layout) and the tour are not in the app yet
  ([parity.md](parity.md)). In it: the 22 built-in themes (alpha 3); drag & drop on the board, Clear Next, durations
  at the timer, the calm view, task size (Aa, pinch), help, the new-day board and keep-screen-on (alpha 4); the language switch,
  “continue on another device”, reset everything, share and the update notice (alpha 6).
