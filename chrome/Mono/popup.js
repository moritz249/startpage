const mono = document.getElementById('mono');
const app = new URL(mono.src);
const APP = app.origin + app.pathname;   // https://moritz249.github.io/startpage/

// Tastatur gleich in Mono: einfach lostippen legt eine Aufgabe an
mono.addEventListener('load', () => mono.focus());

addEventListener('message', async e => {
  if (e.origin !== app.origin || e.source !== mono.contentWindow) return;
  // Mono meldet seine Höhe: das Popup wächst und schrumpft mit
  if (typeof e.data?.monoH === 'number') mono.style.height = Math.min(600, Math.max(80, e.data.monoH)) + 'px';
  // ↗: offenen Mono-Tab nach vorne holen, sonst einen öffnen
  if (e.data === 'mono-open') {
    const [tab] = await chrome.tabs.query({ url: APP + '*' });
    if (tab) { await chrome.tabs.update(tab.id, { active: true }); await chrome.windows.update(tab.windowId, { focused: true }); }
    else await chrome.tabs.create({ url: APP });
    close();
  }
});
