// Trial: Mono's focus and board with Framework7. Own storage; Mono's tasks are only read, once, never written.
const KEY = 'mono-f7-v1', MAX_NOW = 3, COLS = { now: 'Jetzt', backlog: 'Als Nächstes', later: 'Irgendwann' };
const COLORS = { red: ['Rot', '#e5484d'], orange: ['Orange', '#f76b15'], yellow: ['Gelb', '#e8b800'], green: ['Grün', '#30a46c'], blue: ['Blau', '#3e8ed0'], purple: ['Lila', '#8e4ec6'] };
const $ = id => document.getElementById(id);
const esc = s => String(s).replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const read = key => { try { return JSON.parse(localStorage.getItem(key)); } catch { return null; } };

/* ---------- State: tasks { id, t, note, due, color } in three sections ---------- */
let state = read(KEY) || firstState();
function firstState() {
  const mono = read('startpage-v1') || {}, id = () => crypto.randomUUID(), list = c => Array.isArray(mono[c]) ? mono[c].filter(t => typeof t === 'string') : [];
  const own = Object.keys(COLS).some(c => list(c).length);
  const task = t => ({ id: id(), t, note: String(mono.notes?.[t] || ''), due: String(mono.due?.[t]?.d || ''), color: COLORS[mono.colors?.[t]] ? mono.colors[t] : '' });
  const s = { focusMin: +mono.focusMin || 25, breakMin: +mono.breakMin || 5, timer: { mode: 'focus', endsAt: 0, left: 0 } };
  const demo = { now: ['Präsentation fertig machen'], backlog: ['Rechnung bezahlen', 'Einkaufen', 'Mama anrufen'], later: ['Fahrrad reparieren'] };
  for (const c in COLS) s[c] = (own ? list(c) : demo[c]).map(task);
  return s;
}
const save = () => localStorage.setItem(KEY, JSON.stringify(state));
const where = id => { for (const c in COLS) { const i = state[c].findIndex(x => x.id === id); if (i >= 0) return [c, i, state[c][i]]; } };
const day = d => { const n = Math.round((new Date(d + 'T12:00') - new Date().setHours(12, 0, 0, 0)) / 864e5);
  return n === 0 ? 'Heute' : n === 1 ? 'Morgen' : n === -1 ? 'Gestern' : new Date(d + 'T12:00').toLocaleDateString('de-DE', { day: 'numeric', month: 'short' }); };

/* ---------- Framework7 ---------- */
const app = new Framework7({
  el: '#app', name: 'Mono F7', theme: 'ios', darkMode: 'auto', colors: { primary: '#2f5fd0' },
  touch: { tapHold: true, tapHoldDelay: 350 }, toast: { closeTimeout: 2500 },
  routes: [{ path: '/task/:id/', async: ({ to, resolve }) => resolve({ content: taskPage(to.params.id) }) }],
  dialog: { buttonCancel: 'Abbrechen', buttonOk: 'OK' },
});
const boardView = app.views.create('#view-board', { iosSwipeBack: true });
const focusView = app.views.create('#view-focus', { iosSwipeBack: true });
const gauge = app.gauge.create({ el: '#clock', type: 'circle', value: 1, size: 230, borderWidth: 10, borderColor: 'var(--f7-theme-color)', borderBgColor: 'rgba(128,128,128,.18)',
  valueText: '', valueTextColor: 'currentColor', valueFontSize: 52, valueFontWeight: 600, labelText: '', labelTextColor: '#8e8e93', labelFontSize: 15 });

let undoToast;
function change(text, fn) {   // change the tasks, with undo
  const before = JSON.stringify(state);
  fn(); save(); render();
  undoToast?.close();
  undoToast = app.toast.create({ text, closeButton: true, closeButtonText: 'Rückgängig', closeTimeout: 5000, position: 'bottom', on: { closeButtonClick() { state = JSON.parse(before); save(); render(); } } }).open();
}
const finish = id => { const [c, i] = where(id); change('Erledigt', () => { state[c].splice(i, 1); if (!state.now.length && state.backlog.length) state.now.push(state.backlog.shift()); }); };
const remove = id => { const [c, i] = where(id); change('Gelöscht', () => state[c].splice(i, 1)); };
const full = () => app.toast.show({ text: `Jetzt: höchstens ${MAX_NOW} Aufgaben` });
function move(id, to) {
  const [c, i, x] = where(id);
  if (c === to) return true;
  if (to === 'now' && state.now.length >= MAX_NOW) { full(); return false; }
  state[c].splice(i, 1); state[to].push(x); save(); render();
  return true;
}

/* ---------- Focus ---------- */
const T = () => state.timer, total = () => (T().mode === 'focus' ? state.focusMin : state.breakMin) * 60e3;
const left = () => T().endsAt ? Math.max(0, T().endsAt - Date.now()) : T().left || total();
function renderFocus() {
  const x = state.now[0];
  $('task').className = x ? '' : 'none';
  $('task').innerHTML = x ? esc(x.t) + (x.note ? `<small>${esc(x.note.split('\n')[0])}</small>` : '') : 'Nichts offen';
  $('done').classList.toggle('disabled', !x);
  $('play').innerHTML = T().endsAt ? '<i class="icon f7-icons">pause_fill</i>Pause' : '<i class="icon f7-icons">play_fill</i>Start';
  tick();
}
function tick() {
  if (T().endsAt && !left()) {
    const was = T().mode;
    state.timer = { mode: was === 'focus' ? 'break' : 'focus', endsAt: 0, left: 0 }; save(); beep();
    app.dialog.alert('', was === 'focus' ? 'Fokus geschafft' : 'Pause vorbei');
    return renderFocus();
  }
  const s = Math.ceil(left() / 1000), text = `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`;
  gauge.update({ value: left() / total(), valueText: text, labelText: T().mode === 'focus' ? 'Fokus' : 'Pause' });
}
let audio;
function beep() {
  try { for (const t of [0, .28, .56]) { const o = audio.createOscillator(), g = audio.createGain(), s = audio.currentTime + t; o.frequency.value = 880; o.connect(g).connect(audio.destination);
    g.gain.setValueAtTime(.0001, s); g.gain.exponentialRampToValueAtTime(.25, s + .02); g.gain.exponentialRampToValueAtTime(.0001, s + .22); o.start(s); o.stop(s + .25); } } catch {}
}
$('play').onclick = () => {
  try { audio ||= new AudioContext(); audio.resume(); } catch {}
  Object.assign(T(), T().endsAt ? { left: left(), endsAt: 0 } : { endsAt: Date.now() + left(), left: 0 });
  save(); renderFocus();
};
$('done').onclick = () => state.now[0] && finish(state.now[0].id);
const wheel = app.picker.create({   // wheels like the iPhone's own
  rotateEffect: true, toolbarCloseText: 'Fertig',
  cols: [{ textAlign: 'right', values: [5, 10, 15, 20, 25, 30, 40, 45, 50, 60, 90], displayValues: [5, 10, 15, 20, 25, 30, 40, 45, 50, 60, 90].map(n => `${n} min Fokus`) },
    { textAlign: 'left', values: [3, 5, 10, 15, 20, 30], displayValues: [3, 5, 10, 15, 20, 30].map(n => `${n} min Pause`) }],
  on: { closed(p) { const [f, b] = (p.value || []).map(Number); if (!f || !b || (f === state.focusMin && b === state.breakMin)) return;
    state.focusMin = f; state.breakMin = b; state.timer = { mode: 'focus', endsAt: 0, left: 0 }; save(); renderFocus(); } },
});
$('clock').onclick = () => { if (T().endsAt) return; wheel.setValue([state.focusMin, state.breakMin].map((v, i) => wheel.params.cols[i].values.includes(v) ? v : [25, 5][i]), 0); wheel.open(); };
$('clock').onkeydown = e => { if (e.key === 'Enter') $('clock').click(); };

/* ---------- Board ---------- */
const row = (x, i, list) => `<li class="task swipeout${i ? '' : ' first'}${i < list.length - 1 ? '' : ' last'}" data-id="${x.id}">
  <div class="swipeout-content"><a href="/task/${x.id}/" class="item-link item-content"><div class="item-media"><span class="dot"${x.color ? ` style="--c:${COLORS[x.color][1]}"` : ''}></span></div>
    <div class="item-inner"><div class="item-title-row"><div class="item-title">${esc(x.t)}</div>${x.due ? `<div class="item-after">${esc(day(x.due))}</div>` : ''}</div>
    ${x.note ? `<div class="item-subtitle">${esc(x.note.split('\n')[0])}</div>` : ''}</div></a></div>
  <div class="swipeout-actions-left"><a href="#" class="color-green swipeout-overswipe swipeout-close" data-do="finish">Erledigt</a></div>
  <div class="swipeout-actions-right"><a href="#" class="color-red swipeout-overswipe swipeout-close" data-do="remove">Löschen</a></div></li>`;
function renderBoard() {
  document.querySelector('#board ul').innerHTML = Object.entries(COLS).map(([c, name], n) =>
    `<li class="head${n ? '' : ' disallow-sorting'}" data-col="${c}">${name}<span>${state[c].length || ''}</span></li>`
    + (state[c].map(row).join('') || '<li class="empty disallow-sorting">Leer</li>')).join('');
}
$('board').addEventListener('click', e => { const b = e.target.closest('[data-do]'); if (!b) return; const id = b.closest('li').dataset.id; setTimeout(() => (b.dataset.do === 'finish' ? finish : remove)(id), 250); });
$('board').addEventListener('taphold', e => { if (!e.target.closest('li.task')) e.stopPropagation(); else navigator.vibrate?.(10); });
app.on('sortableSort', () => {   // the order in the list is the new order of the tasks
  const all = Object.fromEntries(Object.keys(COLS).flatMap(c => state[c]).map(x => [x.id, x])), next = { now: [], backlog: [], later: [] };
  let col = 'now';
  for (const li of document.querySelectorAll('#board li')) { if (li.dataset.col) col = li.dataset.col; else if (li.dataset.id) next[col].push(all[li.dataset.id]); }
  if (next.now.length > MAX_NOW && next.now.length > state.now.length) full(); else { Object.assign(state, next); save(); }
  render();
});

/* ---------- Page of a task ---------- */
function taskPage(id) {
  const [col, , x] = where(id) || [];
  if (!x) return '<div class="page"><div class="navbar"><div class="navbar-bg"></div><div class="navbar-inner"><div class="left"><a href="#" class="link back"><i class="icon icon-back"></i></a></div></div></div></div>';
  return `<div class="page" data-name="task" data-id="${x.id}">
    <div class="navbar"><div class="navbar-bg"></div><div class="navbar-inner"><div class="left"><a href="#" class="link back" aria-label="Zurück"><i class="icon icon-back"></i></a></div><div class="title">Aufgabe</div></div></div>
    <div class="page-content">
      <div class="list list-strong-ios inset-ios"><ul>
        <li class="item-content item-input"><div class="item-inner"><div class="item-input-wrap"><input type="text" name="t" maxlength="200" value="${esc(x.t)}" aria-label="Name" enterkeyhint="done"></div></div></li>
        <li class="item-content item-input"><div class="item-inner"><div class="item-input-wrap"><textarea name="note" class="resizable" maxlength="2000" placeholder="Notiz" aria-label="Notiz">${esc(x.note)}</textarea></div></div></li></ul></div>
      <div class="block"><div class="segmented segmented-strong">${Object.entries(COLS).map(([c, n]) => `<button type="button" class="button${c === col ? ' button-active' : ''}" data-col="${c}">${n}</button>`).join('')}<span class="segmented-highlight"></span></div></div>
      <div class="list list-strong-ios inset-ios"><ul><li class="item-content item-input"><div class="item-inner"><div class="item-title item-label">Fällig</div><div class="item-input-wrap"><input type="date" name="due" value="${esc(x.due)}"></div></div></li></ul></div>
      <div class="list list-strong-ios inset-ios"><ul><li class="swatches">${['', ...Object.keys(COLORS)].map(c => `<button type="button" data-color="${c}" aria-label="${c ? COLORS[c][0] : 'Keine Farbe'}" aria-pressed="${c === x.color}"${c ? ` style="--c:${COLORS[c][1]}"` : ''}></button>`).join('')}</li></ul></div>
    </div></div>`;
}
app.on('pageInit', page => {
  const el = page.el, id = el.dataset.id, x = id && where(id)?.[2];
  if (!x) return;
  const get = () => where(id)?.[2] || {};   // undo replaces the objects
  el.addEventListener('input', e => { const { name, value } = e.target; if (!name || (name === 't' && !value.trim())) return; get()[name] = name === 't' ? value.trim() : value; save(); render(); });
  el.addEventListener('keydown', e => { if (e.key === 'Enter' && e.target.name === 't') e.target.blur(); });
  el.addEventListener('click', e => {
    const c = e.target.closest('[data-color]'), s = e.target.closest('[data-col]');
    if (c) { get().color = c.dataset.color; save(); render(); el.querySelectorAll('[data-color]').forEach(b => b.setAttribute('aria-pressed', b === c)); }
    if (s && move(id, s.dataset.col)) el.querySelectorAll('[data-col]').forEach(b => b.classList.toggle('button-active', b === s));
  });
});

/* ---------- New task ---------- */
const sheet = app.sheet.create({ el: '#addSheet', backdrop: true, swipeToClose: true, push: true });
// iOS lays the keyboard over the page instead of shrinking it: lift the sheet by its height
const vv = window.visualViewport, lift = () => $('addSheet').style.setProperty('--kb', Math.max(0, innerHeight - vv.height - vv.offsetTop) + 'px');
vv?.addEventListener('resize', lift); vv?.addEventListener('scroll', lift);
let addTo = 'backlog';
const pick = c => { addTo = c; document.querySelectorAll('#addCol [data-col]').forEach(b => b.classList.toggle('button-active', b.dataset.col === c)); };
document.querySelectorAll('#addCol [data-col]').forEach(b => b.onclick = () => pick(b.dataset.col));
document.querySelectorAll('.add').forEach(b => b.addEventListener('click', e => { e.preventDefault(); pick(state.now.length ? 'backlog' : 'now'); sheet.open(); $('addText').focus({ preventScroll: true }); }));   // focus inside the tap, or iOS shows no keyboard
$('addForm').onsubmit = e => {
  e.preventDefault();
  const t = $('addText').value.trim();
  if (!t) return $('addText').focus();
  if (addTo === 'now' && state.now.length >= MAX_NOW) return full();
  state[addTo].push({ id: crypto.randomUUID(), t, note: '', due: '', color: '' }); save(); render();
  $('addText').value = ''; $('addText').blur(); sheet.close();
};

function render() { renderFocus(); renderBoard(); }
render();
setInterval(tick, 500);
document.addEventListener('visibilitychange', tick);
