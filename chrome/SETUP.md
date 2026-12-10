# Mono as a new tab (Chrome and Edge)

`chrome/Mono/` is a small extension: every new tab opens Mono (moritz249.github.io/startpage), and clicking the Mono icon in the toolbar shows a compact Mono: the current task, the timer with pause and done, and a field for new tasks (just start typing, Enter adds). ↗ in the popup brings your Mono tab to the front, or opens one, for the board, notes and settings. It is always the same page as in a normal tab, so the same tasks and settings.

The browser lists the permission “Read and change your data on moritz249.github.io”. It only concerns Mono itself: without it, Chrome would give the popup its own, empty storage. The extension cannot see any other site.

## Setup

1. Copy the `chrome/Mono` folder to a permanent place (e.g. `C:\Users\<you>\Mono-Tab`). Don't delete or move it; the browser loads the extension from there.
2. Open the extensions page: Chrome `chrome://extensions`, Edge `edge://extensions`
3. Turn on **Developer mode** (Chrome top right, Edge bottom left)
4. **Load unpacked** and choose the folder from step 1
5. Open a new tab. The browser asks once whether the new tab page change was intended: **Keep it**
6. Pin the icon: puzzle piece in the toolbar → pin next to “Mono – neuer Tab”

## Good to know

- The popup closes as soon as you click outside it. A running timer keeps going and is correct the next time you open it. The sound at the end only plays if Mono is open in a tab somewhere.
- Without internet, Mono still opens if it was loaded once before (service worker).
- Edge may point out developer-mode extensions at startup. Just dismiss it; the extension stays.
- New version: replace the folder, then click ↻ (Reload) next to Mono on the extensions page.
- Remove: click **Remove** next to “Mono – neuer Tab” on the extensions page. Your tasks stay; they belong to the page, not to the extension.
