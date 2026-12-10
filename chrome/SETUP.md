# Mono in Chrome and Edge

Two small extensions, load one or both:

- **`chrome/Mono/` – “Mono”:** click the Mono icon or press **Alt+M** for a compact Mono: the current task, the timer with pause and done, and a field for new tasks (just start typing, Enter adds). ↗ brings your Mono tab to the front, or opens one, for the board, notes and settings. During focus time the minutes left show on the icon.
- **`chrome/Mono-Tab/` – “Mono – neuer Tab”:** every new tab opens Mono. Switch it off on the extensions page to get the browser’s normal new tab page back.

Both show the same page as a normal tab (moritz249.github.io/startpage), so the same tasks and settings.

“Mono” lists the permission “Read and change your data on moritz249.github.io”. It only concerns Mono itself: without it, Chrome would give the popup its own, empty storage, and the minutes on the icon couldn't be read. The extension cannot see any other site. “Mono – neuer Tab” needs no permissions.

## Setup

1. Download **Mono-Chrome.zip** from the [info page](https://moritz249.github.io/startpage/info/#download) and unzip it to a permanent place (or use `chrome/` from this repository). Don't delete or move the folders later; the browser loads the extensions from there.
2. Open the extensions page: Chrome `chrome://extensions`, Edge `edge://extensions`
3. Turn on **Developer mode** (Chrome top right, Edge bottom left)
4. **Load unpacked** → `chrome/Mono`, and if you want Mono as new tab, again **Load unpacked** → `chrome/Mono-Tab`
5. Pin the icon: puzzle piece in the toolbar → pin next to “Mono”
6. With “Mono – neuer Tab”: open a new tab. The browser asks once whether the change was intended: **Keep it**

## Settings

Right-click the Mono icon → **Options**:

- **Minutes on the icon:** on or off
- **Keyboard shortcut:** shows the current one (default Alt+M); **Change** opens the browser's shortcut page
- **Mono as new tab:** **On/Off** opens the extensions page, where “Mono – neuer Tab” has its own switch

## Good to know

- The popup closes as soon as you click outside it. A running timer keeps going and is correct the next time you open it; the minutes on the icon keep counting even with no Mono tab open. The sound at the end only plays if Mono is open in a tab somewhere.
- Without internet, Mono still opens if it was loaded once before (service worker).
- Edge may point out developer-mode extensions at startup. Just dismiss it; the extensions stay.
- New version: replace the folders (or `git pull`), then click ↻ (Reload) next to the extension on the extensions page.
- For maintainers: `sh chrome/build.sh` packs both folders into `deploy/download/Mono-Chrome.zip`; then update version and size on the info page's Chrome card.
- Remove: click **Remove** next to it on the extensions page. Your tasks stay; they belong to the page, not to the extension.
- Upgrading from version 1.x (one extension “Mono – neuer Tab” loaded from `chrome/Mono`): after ↻ it is called “Mono” and no longer changes the new tab; load `chrome/Mono-Tab` for that.
