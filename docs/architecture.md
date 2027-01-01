# Architecture

[← Documentation](README.md) · [Project README](../README.md)

## Building blocks

```mermaid
flowchart LR
  subgraph Devices
    browser["Browser / PWA<br/>(incl. iPhone)"]
    tab["Browser extension (Chrome, Edge, Firefox)<br/>new tab · popup"]
    android["Android app<br/>Java, WebView"]
    windows["Windows app<br/>C#, WebView2"]
  end
  app["Web app<br/>deploy/index.html"]
  info["Info page<br/>deploy/info/"]
  pages[("GitHub Pages<br/>moritz249.github.io/startpage")]
  worker[("Sync worker<br/>Cloudflare + KV")]

  pages --> app
  pages --> info
  browser --> app
  tab -->|redirects · embeds| app
  android <-->|shows · lock via MonoAndroid| app
  windows <-->|shows · lock via MonoAndroid| app
  app -->|encrypted| worker
```

- **Web app:** This is Mono. Everything you see and use lives in a single HTML file. Data is kept in `localStorage`.
  It stays plain JavaScript; the native apps' Kotlin core reproduces its sync format, checked against shared [test vectors](sync-testdata.json).
- **Info page:** Introduction and downloads, a separate HTML file under `/info/`.
- **Android and Windows apps:** Shells that load the web app from GitHub Pages and display it. They add a focus lock
  (whole device or distracting sites). The web app talks to them through `window.MonoAndroid`, see [Apps](apps.md).
- **Browser extension** (one codebase for Chrome, Edge and Firefox)**:** Redirects every new tab to the web app, and clicking its icon opens the web app's compact view
  (`?mini`: task, timer, new task) in a small popup, embedded via `iframe`. Its only permission is host access to `moritz249.github.io`, so the popup shares storage with a
  normal tab instead of getting an empty one of its own.
- **Sync worker:** Stores only encrypted blobs, see [Sync format](sync-format.md).
- **iPhone:** The web app as a PWA (“Add to Home Screen”). The native app (`iosApp/`, SwiftUI on the shared Kotlin core) is built and tested in CI, not published yet, see [iosApp/README.md](../iosApp/README.md).

## Repository layout

```
deploy/          published 1:1 as a GitHub Page
  index.html     the app (HTML, CSS, JS in one file)
  info/          info page with downloads
  download/      Mono.apk and Mono-Windows.zip
  fonts/ icons/  fonts (OFL) and app icons
  sw.js          offline cache and updates
  manifest.webmanifest
android/         Android shell (Java, no Gradle), build.sh
windows/         Windows shell (C#, a single file MonoLock.cs), build.sh
linux/           Fedora package: window around the web app (Python, WebKitGTK; a single file mono-todo), build.sh
chrome/          extension: new tab and popup
sync-worker/     Cloudflare Worker for sync
shared/          native core (Kotlin Multiplatform): model, board, timer, sync, storage; built with Gradle from the root
androidApp/      native Android app (Jetpack Compose on shared/), successor of android/; not shipped yet
iosApp/          native iPhone app (SwiftUI on shared/); not shipped yet
tests/           checks.js (in the browser, started by run.mjs), sync-testdata.mjs (Node)
docs/            this documentation
.github/workflows/pages.yml   publishes deploy/ on every push to main
.github/workflows/core.yml    tests the native core and the native Android app
.github/workflows/web.yml     checks that the data generated for the native apps matches the web app
.github/workflows/ios.yml     builds and tests the iPhone app on a Mac runner, with screenshots
```

## Principles

- **One file, no framework, no build.** `deploy/index.html` is the site. New things go in as small changes there
  rather than as new structure.
- **Offline first, no account.** Everything runs locally; sync is optional and end-to-end encrypted.
- **One UI for every platform.** The apps show the web app and add only what a browser cannot do (locking).
  New app features are introduced via `siteApi()` and by checking whether a method exists, so older apps keep working.
- **Keep it simple.** No new features without discussing them first; small usability improvements are welcome.
