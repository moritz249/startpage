<div align="center">

<img src="deploy/icons/icon-180.png" width="88" alt="">

# Mono

**One task at a time.**

A minimal to-do app with a focus timer and a board.
Free, no account, works offline. Available in English and German.

[**Open the app**](https://moritz249.github.io/startpage/) · [Info & downloads](https://moritz249.github.io/startpage/info/)

<img src="deploy/og.png" width="720" alt="Mono: one task large in the middle, the focus timer above it, Done, New task and Board below">

</div>

## What Mono does

- **One task, large.** The home screen shows only what you are working on right now. Mark it done, pause for a moment, and the next one moves up.
- **Focus timer.** Alternating focus and break, with adjustable lengths. After a while everything fades out except the task.
- **Board.** Now · Next · Someday. Drag to reorder, colour-code tasks, fully usable with the keyboard.
- **Themes.** 13 themes, each in light and dark, plus font, accent colour and size.
- **Sync (optional).** End-to-end encrypted through a small Cloudflare Worker, or a one-time copy to another device via QR code.
- **Focus lock** in the Android and Windows apps: until the focus time is over, there is nothing but the task. Or, milder: only YouTube, Netflix, social media and the like are blocked.

## Under the hood

- **Single HTML file, no framework, no build step.** The whole app is [`deploy/index.html`](deploy/index.html): HTML, CSS and vanilla JavaScript, including a hand-written QR code encoder. Installable as a PWA with an offline cache.
- **End-to-end encrypted sync without accounts.** A random pairing code derives both the server ID and the AES-256-GCM key via SHA-256. The server only ever stores opaque blobs. Concurrent writes are detected with revision numbers (HTTP 409). The client then merges, so tasks added offline on another device are kept. The format is specified in [docs/sync-format.md](docs/sync-format.md), with test vectors generated from the production code.
- **Native shells for a real focus lock.**
  - Android (Java, no Gradle): Lock Task mode as device owner for the whole device, a local VPN for blocking sites.
  - Windows (C#, WebView2): full-screen lock with a keyboard hook and a firewall rule, plus a SYSTEM helper that edits the `hosts` file for a user without admin rights.
  - Both expose the same JavaScript bridge, so the web app needs no platform-specific code.
- **Accessibility checked in code.** [`tests/checks.js`](tests/checks.js) runs up to 284 checks in the browser: WCAG contrast in every theme (light and dark), 44 pt touch targets, keyboard flows and end-to-end task flows.
- **Native apps.** A shared Kotlin Multiplatform core ([`shared/`](shared)), tested against the web app's sync test vectors; the web app itself stays plain JavaScript. On top: a native Android app in Jetpack Compose ([`androidApp/`](androidApp), alpha on the info page). Next: SwiftUI for the iPhone. See [architecture and requirements](docs/native-app.md).

## Download

| Platform | | |
|---|---|---|
| Browser | [moritz249.github.io/startpage](https://moritz249.github.io/startpage/) | runs everywhere, installable as a PWA |
| iPhone / iPad | open in Safari → Share → “Add to Home Screen” | |
| Android | [Mono.apk](https://moritz249.github.io/startpage/download/Mono.apk) | with focus lock · [setup](android/SETUP.md) |
| Windows 11 | [Mono-Windows.zip](https://moritz249.github.io/startpage/download/Mono-Windows.zip) | with focus lock · [setup](windows/SETUP.md) |

## Repository layout

```
deploy/        the web app (one HTML file, no framework), published as a GitHub Page
  index.html   the app
  info/        info page with downloads
  download/    APK and Windows ZIP
  sw.js        offline cache; bump VERSION on every change
android/       Android shell with focus lock (Java, no Gradle)
androidApp/    native Android app (Kotlin, Jetpack Compose on shared/), successor of the shell
shared/        native core (Kotlin Multiplatform)
windows/       Windows shell with focus lock (C#, WinForms + WebView2)
chrome/        Chrome/Edge/Firefox extension: Mono in every new tab and as a popup
sync-worker/   Cloudflare Worker for sync
docs/          documentation
tests/         design, accessibility and sync format checks
```

Data lives in the browser's `localStorage`. There is no build step: `deploy/` is the site. Every push to `main` publishes it via [GitHub Actions](.github/workflows/pages.yml).

## Documentation

- [Code-Rundgang](docs/code-rundgang.md) (German): where to start reading, how the parts fit together, Kotlin for Java developers
- [Architecture](docs/architecture.md): building blocks, repository layout, principles
- [Native app](docs/native-app.md): tech stack, requirements, class diagrams and flows for the planned iPhone app
- [Sync format](docs/sync-format.md): encryption, server API, payload and merge rules
- [Full documentation](docs/README.md): web app internals, design rules, the apps and their bridge, development and release

## Development

Any static server on `deploy/` will do, for example:

```powershell
npx serve deploy
```

**Tests:** open the app, open the browser console and paste all of [`tests/checks.js`](tests/checks.js). The result is a table with ok / FEHLER (error) per test case. For the sync format: `node tests/sync-testdata.mjs --check`.

**Building the apps:**

```powershell
bash android/build.sh    # → android/build/Mono.apk (needs Android SDK and Java)
```

```powershell
bash windows/build.sh    # → windows/build/Mono/ (needs only Windows and Node)
```

Then copy the results to `deploy/download/` (the Windows folder as `Mono-Windows.zip`).

**Sync server:** see [sync-worker/README.md](sync-worker/README.md).

## License

The code is released under the [MIT License](LICENSE).

The fonts in [`deploy/fonts/`](deploy/fonts/LICENSE.md) keep their own license, the SIL Open Font License 1.1.

The name "Mono" and the Mono icon are not covered by the license. If you publish a modified version, please give it a different name and icon.
