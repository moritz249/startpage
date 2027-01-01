# Apps and focus lock

[← Documentation](README.md)

The apps load the web app from `https://moritz249.github.io/startpage/` and display it, so a web app update reaches everyone
without a new app release. The apps only add the **lock during focus** (Settings → Timer):

| Option | Effect | Android | Windows |
|---|---|---|---|
| Off | – | ✓ | ✓ |
| Distracting sites | Selected sites are blocked until the end of the focus time, in every browser and app | local VPN (`BlockVpn`) | `hosts` file via the helper |
| Whole device | Only the task, progress bar and minutes until the end; applies to one round | Lock Task as device owner | full screen, keys blocked, firewall rule |

Setup and what still works: [android/SETUP.md](../android/SETUP.md), [windows/SETUP.md](../windows/SETUP.md).

## The `window.MonoAndroid` bridge

The web app always checks whether a method exists first (`MonoAndroid?.block`). In a browser there is no `MonoAndroid`, so the
“Lock during focus” section is hidden.

| Method | Purpose | Android | Windows |
|---|---|---|---|
| `lock(endsAt)` | Lock the whole device until `endsAt` (ms) | ✓ | ✓ |
| `block(endsAt)` | Block all distracting sites | ✓ | ✓ |
| `blockSites(endsAt, list)` | Only these sites: short codes and custom domains, comma-separated | ✓ | ✓ |
| `siteApi()` | Bridge version; from `2` on, custom sites work | 2 | 2 |
| `lockedUntil()` | End of a running lock, or 0 | ✓ | ✓ |
| `bar(colour)` | Status bar colour | ✓ | no-op |
| `isOwner()`, `releaseOwner()` | Check and remove device owner | ✓ | always `false` |
| `pc` | `true` in the Windows app | – | ✓ |

Callbacks from the apps into the web app:

| Function | When |
|---|---|
| `monoBlockOk(end)` | Site block is running → toast “Distracting sites blocked until …” |
| `monoBlockFailed()` | Site block failed (e.g. no permission) |
| `monoLockChanged()` | Device lock started or ended → redraw the timer |

**Site short codes:** `yt twitch kick netflix prime disney insta fb threads tiktok x reddit snap pin 9gag`. The list exists three
times and must stay in sync: `SITES` in `deploy/index.html`, `GROUPS` in `android/…/BlockVpn.java`, `Groups` in `windows/MonoLock.cs`.
The latter two map each code to the actual domains. The native Android app has its own copy of `BlockVpn.java` and `SITES` in
`DeviceSettings.kt` (a test checks the two match).

**New methods** must be introduced so that older apps keep working: check for the method in the web app or bump `siteApi()`,
never change the meaning of an existing method.

## Android

- `android/`: Java, no Gradle; `build.sh` builds `android/build/Mono.apk` (needs the Android SDK and Java).
- `androidApp/`: the native successor (Kotlin, Jetpack Compose on `shared/`), same package and the same lock code, but no WebView and
  no bridge: the lock is called directly. Not shipped yet; see [androidApp/README.md](../androidApp/README.md).
- `MainActivity` (WebView and bridge), `BlockVpn` (site block), `AdminReceiver` (device owner), `EndReceiver` (end of the lock).
- Bump the version in `AndroidManifest.xml` (`versionCode`, `versionName`) with every build.

## Windows

- `windows/MonoLock.cs`: a single C# file, WinForms with WebView2. `build.sh` builds `windows/build/Mono/` (needs only Windows and Node).
- The bridge is a small script (`Shim`) that mimics `MonoAndroid` and reports to the app via `postMessage`.
- For the site block, a **helper** with system rights writes the `hosts` file. It runs as a scheduled task under SYSTEM, because
  the normal account is not an administrator; it is allowed once via UAC. The helper only accepts domains from `Groups` and validated
  custom domains, so it cannot be made to write anything else. A new helper version → one new UAC prompt.

## Fedora

- `linux/mono-todo`: a single Python file, GTK 4 with WebKitGTK. No bridge, so “Lock during focus” stays hidden.
- Own storage in `~/.local/share/mono-todo`; only `https://moritz249.github.io/startpage/` opens in the window, everything else in the browser.
- The package is called `mono-todo`, because Fedora's `mono` is the .NET runtime.
- New version: change `linux/version` and `linux/RELEASE.md`, run `node tests/release-links.mjs`, merge to `main`.
  [`fedora.yml`](../.github/workflows/fedora.yml) builds the RPM on Fedora 44 and 45, installs and starts it, signs it (`linux/sign.sh`), and publishes the
  pre-release `fedora-<version>`. Only needed when the window itself changes; web app updates arrive by themselves.

## Chrome, Edge and Firefox: new tab and popup

One codebase for all three browsers: the same folders, one manifest each, no per-browser copies, so every change applies to
all of them at once. `background` lists both `service_worker` (Chrome, Edge) and `scripts` (Firefox; each browser ignores the other
key), `browser_specific_settings.gecko` holds the Firefox IDs (`mono@` / `mono-tab@moritz249.github.io`). Only the options page
checks the browser: Firefox does not let extensions open `about:addons`, so there the new-tab button is hidden (the i says where to
switch it) and **Change** uses `commands.openShortcutSettings()`.

Two extensions (Manifest V3), so the new tab can be switched off with the browser's own switch. An extension cannot hand the new
tab page back at runtime; `chrome_url_overrides` is fixed in the manifest.

**`chrome/Mono-Tab/` – new tab:** `newtab.html` redirects to the web app (same address, same data as in a normal tab). No permissions.

**`chrome/Mono/` – popup, shortcut, minutes on the icon:**

- **Popup:** clicking the icon or **Alt+M** (`commands._execute_action`) opens `popup.html`. It embeds the web app's compact view
  (`?mini`: current task, timer with pause and done, a field for new tasks) in an `iframe`, 320 px wide. `popup.js` focuses it so
  typing works right away, resizes the popup to the height Mono reports via `postMessage` (`{ monoH }`), and on ↗ (`'mono-open'`)
  brings an open Mono tab to the front or opens one, for the board, notes and settings.
- **Minutes on the icon:** `timer.js` is a content script in every Mono page, popup iframe included (`all_frames`). Once a second it
  checks Mono's `localStorage` and, when the timer changed, sends `{ running, endsAt, mode, color, text }` (colours = `--step` of the
  theme). `background.js` stores it in `chrome.storage.local`, writes the minutes on the badge (grey during the break, empty when
  paused) and sets an alarm for the next minute change, so it keeps counting with no Mono page open.
- **Options** (`options.html`, right-click the icon → Options): minutes on the icon on/off (`storage.local.badge`, default on),
  the current shortcut with a link to the browser's shortcut page, and a link to the extensions page to switch the new tab on or off.

Permissions: `host_permissions` for `https://moritz249.github.io/*` (without it, Chrome would give the embedded Mono its own, empty
storage, and the popup couldn't find the Mono tab), `storage` and `alarms` (no install warning). It cannot see any other site.

The popup closes when you click outside it; the timer keeps running because it is derived from timestamps. The end-of-phase sound
only plays if Mono is open in a tab somewhere.

Not in the Web Store; Chrome/Edge via developer mode, Firefox temporarily via `about:debugging` until it is signed on
addons.mozilla.org (unlisted; `node chrome/sign-firefox.mjs`, needs API credentials of a Mozilla account), see [chrome/SETUP.md](../chrome/SETUP.md).
New version: bump `version` in both `manifest.json`, run `sh chrome/build.sh`, run `node tests/release-links.mjs`, test in Chrome and Firefox.
