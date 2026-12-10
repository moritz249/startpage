const mono = document.getElementById('mono');
const app = new URL(mono.src);
const APP = app.origin + app.pathname;   // https://moritz249.github.io/startpage/

// Keyboard goes straight into Mono: just start typing to add a task
mono.addEventListener('load', () => mono.focus());

addEventListener('message', async e => {
  if (e.origin !== app.origin || e.source !== mono.contentWindow) return;
  // Mono reports its height: the popup grows and shrinks with it
  if (typeof e.data?.monoH === 'number') mono.style.height = Math.min(600, Math.max(80, e.data.monoH)) + 'px';
  // ↗: bring an open Mono tab to the front, otherwise open one
  if (e.data === 'mono-open') {
    const [tab] = await chrome.tabs.query({ url: APP + '*' });
    if (tab) { await chrome.tabs.update(tab.id, { active: true }); await chrome.windows.update(tab.windowId, { focused: true }); }
    else await chrome.tabs.create({ url: APP });
    close();
  }
});
