# Mono for iPhone

[← Documentation](../docs/README.md) · [Native app: stack, requirements, design](../docs/native-app.md) · [App Store: Schritte und Texte](APP-STORE.md) (German)

SwiftUI app for iOS 17 and later on the shared Kotlin core ([`shared/`](../shared)). Tasks, board rules, timer, sync and storage are
the core; this folder only shows them and looks after what belongs to iOS (notifications, camera, themes, settings).

## Open and run

Needs Xcode 27 (the version Kotlin 2.5 supports) and a JDK, e.g. [Temurin 21](https://adoptium.net).

```bash
git clone https://github.com/moritz249/startpage
open startpage/iosApp/Mono.xcodeproj
```

Choose a simulator and press ▶. The first build takes a few minutes, because it downloads Gradle and the Kotlin compiler. For your own
iPhone, choose your team once under the targets *Mono* and *MonoWidget* → *Signing & Capabilities*.

For another bundle id, change only `MONO_BUNDLE_ID` in the build settings of the project (not of a target). The ids of the app, the
widget (`….widget`) and the shared keychain group (`….shared`) follow from it; iOS refuses the app if they don't match.

## Layout

| File | What it does |
|---|---|
| `Mono/MonoApp.swift`, `Views/RootView.swift` | Start of the app, tabs, notice with Undo, button styles |
| `Mono/AppModel.swift` | The only place that talks to the core: state for the views, actions, sync times |
| `Mono/PhaseAlerts.swift`, `ReminderPlan.swift` | Notifications for the end of a phase or a routine step, due tasks and routines, planned on the iPhone (no push server) |
| `Mono/DeviceSettings.swift` | Everything set on this iPhone: look, sizes, simple mode, timer, routines, notifications; only the look is synced, if wanted |
| `Mono/Day.swift`, `RoutineDraft.swift` | Calendar days for display; a routine while it is being edited |
| `Mono/NoteFormat.swift`, `Views/NoteViews.swift` | Lists and bold, underlined or struck through text in notes: reading and writing the plain text, showing it, editing it |
| `Mono/Views/` | Welcome, tour, Start, board, simple list, sheets for tasks, routines (list, templates, editor, run), settings, appearance, theme editor, sync, copying tasks once, QR scanner |
| `Mono/Theme/` | Colours, own themes, look per theme (`Look.swift`), wallpapers, icons, fonts |
| `Mono/Data/` | The web app's icons and routine templates, generated: `node tests/app-data.mjs` |
| `Mono/Shortcuts.swift`, `de.lproj/AppShortcuts.strings` | “New task” and “Start focus” for Siri, Spotlight, the Action button and the held app icon; the German phrases |
| `Mono/Shake.swift` | Shaking the iPhone offers Undo |
| `Mono/Glance.swift` | Keeps the widget and the Live Activity up to date, see [below](#widget-and-live-activity) |
| `MonoWidget/` | Widget extension: the current task (Home Screen, Lock Screen), the number of open tasks, the button “New task” and the focus timer (Lock Screen, Dynamic Island) |
| `MonoShared/` | What the app and the widget extension both need: the data they pass on |
| `Mono/FocusLock.swift`, `MonoShield/` | Focus lock, switched off, see [below](#focus-lock) |
| `Mono/Assets.xcassets/` | App icons in light, dark and tinted, drawn by `node iosApp/app-icons.mjs` (needs Playwright) |
| `Mono/Theme/ThemeTokens.swift` | The web app's themes, generated: `node tests/design-tokens.mjs` |
| `Mono/Localizable.xcstrings` | English (the keys) and German |
| `Mono/Demo.swift` | Sample tasks for tests and screenshots, only in debug builds |
| `MonoUITests/` | Tests through the interface; they also take the App Store screenshots |
| `build-core.sh` | Build phase: builds `shared/` as the framework `MonoCore` |
| [`shared/src/iosMain/`](../shared/src/iosMain/kotlin/mono/ios/CoreBridge.kt) | `CoreBridge`: the core with callbacks instead of flows and `suspend`, for Swift |

The project uses folders that Xcode keeps in step by itself: a new file in `Mono/` is part of the app without touching the project file.

## Checked automatically

[`ios.yml`](../.github/workflows/ios.yml) runs on GitHub's Macs for every pull request that changes the app or the core: UI tests, Apple's accessibility audit, a release build
(unsigned) and the core tests in the simulator. The latter decrypt data encrypted by the web app with CryptoKit. The screenshots are in the run
as `ios-screenshots`.

## Widget and Live Activity

- **The tasks stay in the app's own file.** `Glance` writes a small copy for display (current task, the next three, running
  phase, colours) into a shared keychain group. The widget only reads it, so it can't change or lose tasks. A widget that changes tasks would need the
  core and `mono.json` in the app group; that move isn't made yet.
- **Pause.** The button in the Live Activity and in the widget runs `PauseTimerIntent` or `ResumeTimerIntent`. As a `LiveActivityIntent` it runs in the app, which iOS starts in
  the background, so the timer still has only one owner. While the iPhone is locked, iOS first wants Face ID or the code.
- **Background.** The widget draws the wallpaper of Start with the same code (`MonoShared/WallpaperView.swift`), but standing still.
- **No server.** iOS counts down by itself. While Mono is closed, nothing changes the widget: tasks from other devices appear
  there after Mono was opened. At the end of a phase the Live Activity says that it is over and goes away when Mono is opened.
- **Lock Screen.** The Live Activity shows the task there only if *Settings → Focus → Task on the Lock Screen* is on (off at first). The widget shows it,
  because whoever wants it there adds it; iOS can hide it while the iPhone is locked.
- **Why the keychain?** The usual way is an app group, but a free Apple account can't sign one (tried on 25 Dec 2026). Any profile [allows](https://developer.apple.com/forums/thread/685723)
  keychain groups that begin with the own team ID. iOS keeps the copy after Mono is deleted, until it is installed again. With a paid account an app group is the better place.
- **New task.** The button for the Lock Screen and Control Center (from iOS 18) runs `NewTaskIntent` in the app, which opens only a field with the
  keyboard and one for a note (`QuickAdd`); Return adds the task. iOS asks to unlock first, because the app opens. It also shows up in Shortcuts and for the Action button. It needs neither the keychain group nor a paid account.
- **Signing.** The Live Activity needs no capability. Without the keychain group the widget says that this installation can't show tasks; to install without it, build with
  `CODE_SIGN_ENTITLEMENTS=` (empty).

## Focus lock

Written, but not part of the app: it blocks chosen apps and websites while the focus timer runs. Apple only allows that with the
[Family Controls entitlement](https://developer.apple.com/documentation/bundleresources/entitlements/com.apple.developer.family-controls),
and with it a free Apple account can no longer install Mono. It compiles on GitHub, but it has never run on an iPhone. With a paid account:

1. Request the entitlement (distribution) for `io.github.moritz249.mono` and `io.github.moritz249.mono.shield`.
2. Target *Mono* → *Signing & Capabilities*: add *Family Controls*. *Build Settings* → *Active Compilation Conditions*: add `FOCUS_LOCK`.
3. *File → New → Target → Device Activity Monitor Extension*, name `MonoShield`, bundle id `io.github.moritz249.mono.shield`. Use
   `MonoShield/MonoShield.swift` as its only source file and add *Family Controls* there, too.
4. Try it on a real iPhone (the German texts are there already); the simulator can't block apps. Check above all that the apps are free
   again at the end of the phase while Mono is closed.

## Not in the app yet

Sharing to Mono and shortcuts that work without opening it (phase 3 in [native-app.md](../docs/native-app.md#7-roadmap)). What
the web app has and the iPhone deliberately has not is in [parity.md](../docs/parity.md#deliberate-differences).
