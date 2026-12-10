# Mono in Chrome, Edge and Firefox

Two small extensions, load one or both. **The same folders work in all three browsers**: one codebase, one manifest each, no copies per browser. Every change in `chrome/` applies to Chrome, Edge and Firefox at once.

- **`chrome/Mono/` – “Mono”:** click the Mono icon or press **Alt+M** for a compact Mono: the current task, the timer with pause and done, and a field for new tasks (just start typing, Enter adds). ↗ brings your Mono tab to the front, or opens one, for the board, notes and settings. During focus time the minutes left show on the icon.
- **`chrome/Mono-Tab/` – “Mono – neuer Tab”:** every new tab opens Mono. Switch it off to get the browser’s normal new tab page back.

Both show the same page as a normal tab (moritz249.github.io/startpage), so the same tasks and settings.

“Mono” lists the permission “Read and change your data on moritz249.github.io”. It only concerns Mono itself: without it, the browser would give the popup its own, empty storage, and the minutes on the icon couldn't be read. The extension cannot see any other site. “Mono – neuer Tab” needs no permissions.

## Setup in Chrome and Edge

1. Download **Mono-Chrome.zip** from the [info page](https://moritz249.github.io/startpage/info/#download) and unzip it to a permanent place (or use `chrome/` from this repository). Don't delete or move the folders later; the browser loads the extensions from there.
2. Open the extensions page: Chrome `chrome://extensions`, Edge `edge://extensions`
3. Turn on **Developer mode** (Chrome top right, Edge bottom left)
4. **Load unpacked** → `chrome/Mono`, and if you want Mono as new tab, again **Load unpacked** → `chrome/Mono-Tab`
5. Pin the icon: puzzle piece in the toolbar → pin next to “Mono”
6. With “Mono – neuer Tab”: open a new tab. The browser asks once whether the change was intended: **Keep it**

## Setup in Firefox

Firefox only keeps **signed** extensions after a restart. Until Mono is signed (free, via addons.mozilla.org, “unlisted”), it can be loaded for the current session:

1. Open `about:debugging#/runtime/this-firefox`
2. **Load Temporary Add-on…** → choose `manifest.json` in `chrome/Mono`, and for Mono as new tab again in `chrome/Mono-Tab`
3. If Firefox asks for access to moritz249.github.io, allow it
4. Pin the icon: puzzle piece in the toolbar → gear next to Mono → **Pin to Toolbar**

The extensions are gone after Firefox restarts; load them again the same way.

## Settings

Right-click the Mono icon → **Options** (Firefox: **Manage Extension** → Options):

- **Minutes on the icon:** on or off
- **Keyboard shortcut:** shows the current one (default Alt+M); **Change** opens the browser's shortcut page
- **Mono as new tab:** Chrome/Edge: **On/Off** opens the extensions page, where “Mono – neuer Tab” has its own switch. Firefox: the i explains where to switch it (Add-ons, or Settings → Home → New tabs)

## Good to know

- The popup closes as soon as you click outside it. A running timer keeps going and is correct the next time you open it; the minutes on the icon keep counting even with no Mono tab open. The sound at the end only plays if Mono is open in a tab somewhere.
- Without internet, Mono still opens if it was loaded once before (service worker).
- Edge may point out developer-mode extensions at startup. Just dismiss it; the extensions stay.
- New version: replace the folders (or `git pull`), then click ↻ (Reload) next to the extension on the extensions page (Firefox: **Reload** in `about:debugging`).
- Remove: click **Remove** next to it on the extensions page. Your tasks stay; they belong to the page, not to the extension.
- Upgrading from version 1.x (one extension “Mono – neuer Tab” loaded from `chrome/Mono`): after ↻ it is called “Mono” and no longer changes the new tab; load `chrome/Mono-Tab` for that.
- For maintainers, signing for Firefox: needs a Mozilla account and API credentials (addons.mozilla.org → Tools → Manage API Keys). Then `node chrome/sign-firefox.mjs` asks for key and secret (nothing is saved), has both extensions signed “unlisted” (not in the store) and puts `Mono-Firefox.xpi` and `Mono-Firefox-Tab.xpi` into `deploy/download/`. Each version can be signed only once: raise `version` in the manifests first. Uses Mozilla's tool web-ext via npx.
- For maintainers: `sh chrome/build.sh` packs both folders into `deploy/download/Mono-Chrome.zip`; then update version and size on the info page's Chrome card. One manifest serves all browsers: `background` has both `service_worker` (Chrome, Edge) and `scripts` (Firefox), and `browser_specific_settings.gecko` holds the Firefox ID (Chrome ignores it). Test changes in Chrome and Firefox.
