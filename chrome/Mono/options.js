// Settings of the extension: minutes on the icon, keyboard shortcut, Mono as new tab.
// Same file for Chrome, Edge and Firefox; only the links to the browser's own pages differ.
const de = (navigator.language || 'de').toLowerCase().startsWith('de');
const firefox = location.protocol === 'moz-extension:';
const edge = navigator.userAgent.includes('Edg/');
const T = de ? {
  badgeL: 'Restzeit am Symbol', badgeT: 'Während der Fokuszeit stehen die restlichen Minuten auf dem Mono-Symbol, in der Pause grau.',
  keyL: 'Tastenkürzel', keyBtn: 'Ändern', none: 'keins',
  tabL: 'Mono als neuer Tab', tabBtn: 'Ein/Aus',
  tabT: 'Das macht die zweite Erweiterung „Mono – neuer Tab“ (Ordner chrome/Mono-Tab). Auf der Erweiterungsseite mit ihrem Schalter ein- oder ausschalten; aus = die normale Startseite des Browsers.',
  tabTff: 'Das macht die zweite Erweiterung „Mono – neuer Tab“. Ein- oder ausschalten unter Add-ons (Strg+Umschalt+A) oder Einstellungen → Startseite → Neue Tabs.'
} : {
  badgeL: 'Minutes on the icon', badgeT: 'During focus time the minutes left show on the Mono icon, grey during the break.',
  keyL: 'Keyboard shortcut', keyBtn: 'Change', none: 'none',
  tabL: 'Mono as new tab', tabBtn: 'On/Off',
  tabT: 'This is done by the second extension “Mono – neuer Tab” (folder chrome/Mono-Tab). Turn it on or off with its switch on the extensions page; off = the browser’s normal new tab page.',
  tabTff: 'This is done by the second extension “Mono – neuer Tab”. Turn it on or off under Add-ons (Ctrl+Shift+A) or Settings → Home → New tabs.'
};
if (firefox) T.tabT = T.tabTff;
document.documentElement.lang = de ? 'de' : 'en';
for (const [id, text] of Object.entries(T)) { const el = document.getElementById(id); if (el) el.textContent = text; }

// Switch: minutes on the icon (default on)
const sw = document.getElementById('badge');
chrome.storage.local.get({ badge: true }).then(({ badge }) => sw.setAttribute('aria-checked', badge));
sw.onclick = () => {
  const on = sw.getAttribute('aria-checked') !== 'true';
  sw.setAttribute('aria-checked', on);
  chrome.storage.local.set({ badge: on });
};

// Shortcut: the browser manages it on its own page
chrome.commands.getAll().then(cmds => {
  const c = cmds.find(c => c.name === '_execute_action');
  document.getElementById('key').textContent = c?.shortcut || T.none;
});
const keyBtn = document.getElementById('keyBtn'), tabBtn = document.getElementById('tabBtn');
if (firefox) {
  // Firefox does not let extensions open about:addons; it has its own call for the shortcut page (Firefox 137+)
  if (chrome.commands.openShortcutSettings) keyBtn.onclick = () => chrome.commands.openShortcutSettings();
  else keyBtn.hidden = true;
  tabBtn.hidden = true;   // the i explains where to switch it
} else {
  keyBtn.onclick = () => chrome.tabs.create({ url: edge ? 'edge://extensions/shortcuts' : 'chrome://extensions/shortcuts' });
  tabBtn.onclick = () => chrome.tabs.create({ url: edge ? 'edge://extensions' : 'chrome://extensions' });
}

// i: short explanation, opens below the row
document.querySelectorAll('.i').forEach(b => {
  b.setAttribute('aria-label', 'Info');
  b.onclick = () => {
    const tip = document.getElementById(b.getAttribute('aria-controls'));
    tip.hidden = !tip.hidden; b.setAttribute('aria-expanded', !tip.hidden);
  };
});
