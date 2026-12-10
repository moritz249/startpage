// Minutes left on the icon: Mono pages report the timer (timer.js), this paints the badge
// and wakes up once per minute change (alarm) while the timer runs, even with no Mono tab open.

async function paint() {
  const { badge = true, timer: t } = await chrome.storage.local.get(['badge', 'timer']);
  const left = t?.running ? t.endsAt - Date.now() : 0;
  if (!badge || left <= 0) {
    await chrome.action.setBadgeText({ text: '' });
    await chrome.alarms.clear('badge');
    return;
  }
  const min = Math.ceil(left / 60000);
  const focus = t.mode === 'focus';
  await chrome.action.setBadgeText({ text: String(min) });
  // theme colour if Chrome understands it, otherwise near-black; the break is always grey
  try { await chrome.action.setBadgeBackgroundColor({ color: focus ? (t.color || '#1b1a17') : '#8a8a86' }); }
  catch { await chrome.action.setBadgeBackgroundColor({ color: '#1b1a17' }); }
  try { await chrome.action.setBadgeTextColor({ color: focus ? (t.text || '#ffffff') : '#ffffff' }); }
  catch { try { await chrome.action.setBadgeTextColor({ color: '#ffffff' }); } catch {} }
  // next time the number changes: when the remaining time drops to (min - 1) minutes
  chrome.alarms.create('badge', { when: Date.now() + Math.max(1000, left - (min - 1) * 60000) });
}

chrome.runtime.onMessage.addListener(m => {
  if (m && typeof m.monoTimer === 'object') chrome.storage.local.set({ timer: m.monoTimer }).then(paint);
});
chrome.alarms.onAlarm.addListener(a => { if (a.name === 'badge') paint(); });
chrome.storage.onChanged.addListener(c => { if (c.badge) paint(); });
chrome.runtime.onStartup.addListener(paint);
chrome.runtime.onInstalled.addListener(paint);
