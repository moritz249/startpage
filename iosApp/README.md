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
iPhone, choose your team once under target *Mono* → *Signing & Capabilities*.

## Layout

| File | What it does |
|---|---|
| `Mono/MonoApp.swift`, `Views/RootView.swift` | Start of the app, tabs, notice with Undo, button styles |
| `Mono/AppModel.swift` | The only place that talks to the core: state for the views, actions, sync times |
| `Mono/PhaseAlerts.swift` | Notification at the end of a phase, planned on the iPhone (no push server) |
| `Mono/DeviceSettings.swift` | Theme, light/dark, task size, timer on/off; not synced |
| `Mono/Views/` | Start, board, sheets for tasks, settings, sync, QR scanner |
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

## Not in the first version

Widget, Shortcuts, Live Activity and focus lock (phase 3 in [native-app.md](../docs/native-app.md#7-roadmap)); routines, icons, due dates and custom
themes from the web app. The core passes these on unchanged, so nothing is lost when both sync.
