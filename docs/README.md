# Mono – documentation

Mono is a minimal to-do app: one task large in the middle, a focus timer, and a board with Now · Next · Someday.
Free, no account, offline. [Open the app](https://moritz249.github.io/startpage/) · [Info & downloads](https://moritz249.github.io/startpage/info/)

**New to the code?** Start with the [Code-Rundgang](code-rundgang.md) (German): layout, reading order, data flow,
Kotlin for Java developers, where to change what.

## Pages

| Page | What it covers |
|---|---|
| [Architecture](architecture.md) | Building blocks, how they connect, repository layout, principles |
| [Web app](web-app.md) | `deploy/index.html` from the inside: sections, stored data, languages, updates |
| [Design](design.md) | Rules for UI and copy, themes, accessibility |
| [Style guide](style-guide.md) | How a screen is built: navigation, lists, buttons, type, spacing (after Apple's HIG and classic graphic design) |
| [Logo and brand](../brand/README.md) (German) | Logo files, app icon, brand colours, type, waves, what must not change |
| [Design tokens](design-tokens.md) | How the native apps get the web app's themes (generated, checked in CI) |
| [Apps and focus lock](apps.md) | Android, Windows, the browser extension and the `MonoAndroid` bridge |
| [Development and release](development.md) | Run locally, test, bump versions, build the apps, ship |
| [Sync format](sync-format.md) | Encryption, server API, payload and merge rules, with [test vectors](sync-testdata.json) |
| [Native app](native-app.md) | Native apps on the shared Kotlin core: stack, requirements, class diagrams, flows, core and Android status |
| [Parity](parity.md) | What the web, iPhone and Android apps can do, what is still open, deliberate differences |
| [Research](forschung.md) (German) | The studies behind Mono: finding, certainty, limits, consequence for the app, source |
| [Ideas](ideas.md) | Recorded ideas that are not scheduled yet |

## Other documents in the repository

| File | Contents |
|---|---|
| [README.md](../README.md) | Overview, technical highlights, downloads |
| [THEMES.md](../THEMES.md) | All themes with colour values and fonts |
| [PROMPT.md](../PROMPT.md) | Change log (newest first, in German) plus a full copy of the code, used to hand work over between sessions; older entries apply only where no newer entry says otherwise |
| [android/SETUP.md](../android/SETUP.md) | Install the Android app and set it up as device owner |
| [windows/SETUP.md](../windows/SETUP.md) | Set up the Windows app and its helper |
| [linux/SETUP.md](../linux/SETUP.md) | Install, update and build the Fedora package |
| [iosApp/README.md](../iosApp/README.md) | iPhone app: open, run, layout, tests |
| [iosApp/APP-STORE.md](../iosApp/APP-STORE.md) (German) | Steps, texts and answers for the App Store |
| [chrome/SETUP.md](../chrome/SETUP.md) | Mono as new tab and popup in Chrome, Edge and Firefox |
| [sync-worker/README.md](../sync-worker/README.md) | Set up and deploy the sync server |

## Where do I find …

- **how a feature works in detail:** in the code, `deploy/index.html`; sections are headed `/* ---------- Name ---------- */`, see [Web app](web-app.md#sections-of-the-script).
- **why something is the way it is:** in [PROMPT.md](../PROMPT.md), at the corresponding entry.
- **which study a feature or template is based on:** in [forschung.md](forschung.md).
- **what is still open:** [PROMPT.md](../PROMPT.md) (web app) and [native-app.md](native-app.md#8-open-questions) (native app), [parity.md](parity.md) (Android app), ideas not yet scheduled in [ideas.md](ideas.md).
