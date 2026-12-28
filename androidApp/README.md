# Mono for Android (native)

[← Native app](../docs/native-app.md) · [Project README](../README.md)

Phase 4 of [native-app.md](../docs/native-app.md): Jetpack Compose on the shared Kotlin core ([`shared/`](../shared)). It replaces
the WebView shell in [`android/`](../android): same package `app.mono.android`, same focus lock, same sync as the web app.

## What it does

| Area | Native app | Shell (`android/`) |
|---|---|---|
| Two modes | Simple: one list of tasks (how it begins for new users). With focus: Start with one large task, timer and board | web app |
| Tasks | Name, note with lists and formats, icon, colour, due date with reminder; a date in the text (“tomorrow 3pm”) is recognised; sort, filter by what is due | web app |
| Start | One task, below it the timer (tap: start and pause, hold: minutes), at the bottom Done and +; what else is shown is in ⋯; calm view by double tap or after 30 s of focus; task size with two fingers | web app |
| Routines | Templates, editor, days and time with a reminder, full and short version, one step at a time with its own timer, reading aloud, start link `mono-focus:routine=<id>` | web app |
| Appearance | Themes with style, light or dark, accent colour, moving wallpapers, fonts (also three that are easy to read), emoji, shapes, sizes, alignment; own themes | web app |
| Outside the app | Widget with the current task, the timer and what is next; the running timer as a notification with pause; “New task” in the widget, in the quick settings and when holding the app icon | – |
| First start | Welcome, begins as a simple list; focus is explained once, then a short tour | web app |
| Settings | A page for each part; language, each kind of notification on its own, reset everything (undo), notice of a newer alpha | web app |
| Continue on another device | Tasks as a `#take=` link and QR code, as in the web app; such a link opening in the app takes the tasks over (undo) | web app |
| Board | Now / Next / Someday; press and hold a task, then drag it to another place or section (the list scrolls at the edges); tap a task to edit it, ⋯ for the rest; clear Next (with undo) | web app |
| Done list | Completed tasks with day, restore, clear | web app |
| Sync | Same code, QR, link and server as the web app (end-to-end encrypted); scan a QR code with the camera; list of connected devices (rename this one, remove others) | web app |
| Lock during focus | Off / sites / whole device, identical behaviour (code taken over from the shell) | ✓ |
| End of a phase | Exact alarm → sound, vibration, notification, also with the app closed | only while the WebView runs |
| Share to Mono | Text shared from another app lands in Next | – |
| Offline | Always; data in `files/mono.json` | needs the page cached |

On first start the app reads the shell's data from its WebView storage (`localStorage` of moritz249.github.io/startpage),
including the sync code and the lock settings, so updating over the shell keeps tasks, sync and device owner.

The app has the web app's themes (colours and fonts generated from [design-tokens.json](../docs/design-tokens.json)), each in light
and dark, with accent colour, wallpaper and font per theme, themes of one's own, and the same look on all devices. What is still
missing and when it comes: [parity.md](../docs/parity.md).

## Build

Needs JDK 17+ and the Android SDK (platform 37.2, build-tools 37). Point Gradle at the SDK with `ANDROID_HOME` or `local.properties`
(`sdk.dir=…`, not committed).

```powershell
./gradlew :androidApp:assembleRelease      # → androidApp/build/outputs/apk/release/androidApp-release.apk  (“Mono”, app.mono.android)
./gradlew :androidApp:assemblePreview      # → …/preview/androidApp-preview.apk  (“Mono Preview”, app.mono.android.preview, optimised)
./gradlew :androidApp:assembleDebug        # → …/debug/androidApp-debug.apk  (“Mono Preview”, unoptimised, for debugging)
./gradlew :androidApp:testDebugUnitTest    # logic and UI tests on the JVM (Robolectric), screenshots in androidApp/build/screenshots
```

- **Release** is signed with `~/.android/debug.keystore`, the same key `android/build.sh` uses. Built on the same PC as the shell,
  it installs over it (`adb install -r …`) and the device owner stays.
- **Preview** and **debug** have their own package and install next to the shell, for trying out. The device lock does not work there (not device owner);
  the site block does.
- **Preview for testers:** raise `alpha` in [`preview.properties`](preview.properties) and push; [`android-preview.yml`](../.github/workflows/android-preview.yml)
  runs the tests, builds the preview APK as version 2.0-alphaN and publishes it as the GitHub pre-release `android-preview-N` with `Mono-Preview-alphaN.apk` (plus a copy as `Mono-Preview.apk` for alpha 6's update check)
  (notes: [PREVIEW.md](PREVIEW.md)). Before pushing, run `node tests/release-links.mjs`: it points the info page and the README at the new alpha (CI checks this).
- **Preview signing:** every preview is signed with a fixed key that lives only in the repository secrets `MONO_PREVIEW`
  (PKCS12, base64) and `MONO_PREVIEW_PASSWORD` (alias `preview`). Until alpha 7 the key was committed (`preview.keystore`,
  password `android`); because anyone could sign an "update" with it, it was replaced for alpha 8, which means uninstalling
  alpha 7 or older once. Local builds of the preview fall back to the debug key. Every preview gets `versionCode` 100 + N. So alpha N+1 installs over alpha N, built in CI or locally, and the
  workflow fails if the APK carries another key. Alphas 1–4 were signed with a new random key on each run: the first time,
  uninstall an old Mono Preview before installing alpha 5 or later (Android refuses an update with a different key). The key only
  covers the preview package; the real app keeps the local debug key above.
- **R8** shrinks release and preview to about 3 MB (debug: ~39 MB, installs slowly and runs noticeably slower). Rules beyond the
  libraries' own: [`proguard-rules.pro`](proguard-rules.pro), mainly the `@JavascriptInterface` in `WebImport`. After a library
  update, check `build/outputs/mapping/preview/mapping.txt`: `result(…)` must keep its name, and the `META-INF/services` entries of
  Ktor and cryptography-kotlin must still resolve.

## Code

```
src/main/kotlin/app/mono/android/
  MonoApp.kt          Application: controller (core), settings, notification channel, phase alarms
  MainActivity.kt     Compose host, share/link intents, lock check, VPN consent, QR scan
  MonoModel.kt        behaviour around the core as in the iPhone app: simple list, sorting, running routine, lock on start
  DeviceSettings.kt   per-device settings (theme, task size, timer on/off, lock mode, sites)
  FocusLock.kt        device lock, site block, alarms; AdminReceiver
  PhaseAlarm.kt, Receivers.kt   end of a phase / lock with the app closed
  Notifications.kt, Reminders.kt   what is shown when; one alarm for the next reminder
  WebImport.kt        one-time import from the shell's WebView storage
  ui/                 screens: Focus, Board and simple list, Routines, Run, Done, Settings, Sync, lock view; theme, icons
src/main/java/app/mono/android/BlockVpn.java   site block (taken over from the shell)
(assets)              icons and routine templates come from ../iosApp/Mono/Data, written by tests/app-data.mjs
src/test/kotlin/      LogicTest, MonoModelTest, HomeTest, BoardDragTest, UiTest (Roborazzi screenshots)
```

The site short codes exist a fourth time here: `SITES` in `DeviceSettings.kt` must match `GROUPS` in `BlockVpn.java`
(a test checks that), see [apps.md](../docs/apps.md).
