// Runs in Mono pages (tabs and the popup): reports the timer to the extension whenever it changes,
// so background.js can show the minutes left on the icon. Reads only Mono's own storage.
const KEY = 'startpage-v1';
let lastRaw, lastSent;

function report() {
  let raw;
  try { raw = localStorage.getItem(KEY); } catch { return; }
  if (raw === lastRaw) return;
  lastRaw = raw;
  let d = {};
  try { d = JSON.parse(raw) || {}; } catch {}
  const t = d.timer || {};
  const css = getComputedStyle(document.body);
  const timer = {
    running: !!(t.running && d.timerOn !== false && d.now?.length),
    endsAt: t.endsAt || 0,
    mode: t.mode === 'break' ? 'break' : 'focus',
    color: css.getPropertyValue('--step').trim(),        // the "next step" colour of the user's theme
    text: css.getPropertyValue('--step-fg').trim()
  };
  const msg = JSON.stringify(timer);
  if (msg === lastSent) return;
  lastSent = msg;
  try { chrome.runtime.sendMessage({ monoTimer: timer }).catch(() => {}); } catch {}   // extension reloaded: old pages just stop reporting
}

report();
setInterval(report, 1000);
