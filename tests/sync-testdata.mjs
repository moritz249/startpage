// Mono – test data for the sync format (see docs/sync-format.md)
// Takes the actual sync functions from deploy/index.html, so the test data matches the web app's behaviour exactly.
//
//   node tests/sync-testdata.mjs           regenerates docs/sync-testdata.json
//   node tests/sync-testdata.mjs --check   checks the existing file against the current code (changes nothing)
import { readFileSync, writeFileSync } from 'node:fs';

const root = new URL('../', import.meta.url);
const html = readFileSync(new URL('deploy/index.html', root), 'utf8');
const outFile = new URL('docs/sync-testdata.json', root);

// ---- Extract functions from the web app ----
function grab(name) {
  const fn = html.match(new RegExp(`(?:async )?function ${name}\\(`));
  if (fn) {   // up to the matching closing brace
    let i = html.indexOf('{', fn.index), depth = 0;
    for (; i < html.length; i++) { if (html[i] === '{') depth++; else if (html[i] === '}' && --depth === 0) break; }
    return html.slice(fn.index, i + 1);
  }
  const line = html.match(new RegExp(`^const ${name} = .*$`, 'm'));
  if (!line) throw new Error(`${name} not found in deploy/index.html`);
  return line[0];
}
const names = ['B32', 'MAX_NOW', 'normCode', 'fmtCode', 'b64', 'unb64', 'syncKeys', 'encryptStr', 'decryptStr', 'mergeDevices', 'mergeRoutines', 'mergeSync'];
const web = new Function(`${names.map(grab).join('\n')}\nreturn { ${names.join(', ')} };`)();

// findDate with a fixed “now” and language: everything from the word lists up to its end
const dates = (now, lang) => {
  const a = html.indexOf('const DAY_WORDS ='), b = html.indexOf('let addHit = null', a);
  if (a < 0 || b < 0) throw new Error('findDate not found in deploy/index.html');
  const at = new Date(...now).getTime();
  class FixedDate extends Date { constructor(...x) { if (x.length) super(...x); else super(at); } }
  return new Function('Date', 'lang', `${grab('today')}\n${grab('dayPlus')}\n${html.slice(a, b)}\nreturn findDate;`)(FixedDate, lang);
};

const hex = u8 => [...new Uint8Array(u8)].map(b => b.toString(16).padStart(2, '0')).join('');
const rawKey = async code => hex(await crypto.subtle.digest('SHA-256', new TextEncoder().encode('mono-key:' + code)));

// ---- Inputs ----
const CODE_A = [...Array(26).keys()].map(i => web.B32[i]).join('');   // 0123456789abcdefghjkmnpqrs
const CODE_B = '7f3kq9m2xv8hd4tn6wcb1rjs5p';
const typed = [   // how people type the code → what it normalises to
  'OIL0 1234 5678 9ABC DEFG HJKM NP',
  '0123-4567-89ab-cdef-ghjk-mnpq-rs',
  '7F3K Q9M2 XV8H D4TN 6WCB IRJS 5P',
  'uuuu'
];
const payload = {   // non-ASCII on purpose (umlauts, emoji) to cover UTF-8
  now: ['Write proposal', 'Check invoice'],
  backlog: ['Prepare taxes', 'Fix bike 🚲'],
  later: ['Learn Japanese'],
  doneText: null,
  history: [{ t: 'Answer emails', at: 1765350000000, ms: 1500000 }, { t: 'Groceries', at: 1765263600000 }],
  colors: { 'Write proposal': 'red', 'Learn Japanese': 'blue' },
  spent: { 'Write proposal': 900000 },
  notes: { 'Write proposal': '- prices from 2026\n- send to Ms Müller' },
  timer: { mode: 'focus', running: true, endsAt: 1765353600000, left: null, task: 'Write proposal', at: 1765352100000 },
  focusMin: 25,
  breakMin: 5
};
const base = () => ({ now: [], backlog: [], later: [], doneText: null, history: [], colors: {}, spent: {}, notes: {},
  timer: { mode: 'focus', running: false, endsAt: 0, left: null, task: null, at: 0 }, focusMin: 25, breakMin: 5 });
const st = o => ({ ...base(), ...o });
const mergeCases = [
  { name: 'A new local task is added to its section, with colour, time and note',
    remote: st({ backlog: ['A'] }),
    local: st({ backlog: ['A', 'B'], colors: { B: 'green' }, spent: { B: 60000 }, notes: { B: 'note for B' } }) },
  { name: 'A task completed on the server does not come back',
    remote: st({ history: [{ t: 'B', at: 2000 }] }),
    local: st({ backlog: ['B'] }) },
  { name: 'Now is full (MAX_NOW = 3) → the local Now task goes to Next',
    remote: st({ now: ['A', 'B', 'C'], backlog: ['X'] }),
    local: st({ now: ['D'] }) },
  { name: 'Done lists are merged, duplicates (t|at) dropped, newest first',
    remote: st({ history: [{ t: 'A', at: 3000 }, { t: 'B', at: 1000 }] }),
    local: st({ history: [{ t: 'C', at: 2000, ms: 60000 }, { t: 'B', at: 1000 }] }) },
  { name: 'Done list cleared locally: older entries stay gone, newer ones stay',
    remote: st({ history: [{ t: 'C', at: 3000 }, { t: 'A', at: 1000 }] }),
    local: st({ historyDel: 2000 }) },
  { name: 'Done list cleared on the server: local entries from before do not come back, the later clearing counts',
    remote: st({ historyDel: 2000 }),
    local: st({ historyDel: 500, history: [{ t: 'D', at: 4000 }, { t: 'B', at: 2000 }, { t: 'A', at: 1000 }] }) },
  { name: 'A newer local timer wins, including focus and break length',
    remote: st({ timer: { mode: 'focus', running: false, endsAt: 0, left: null, task: null, at: 1000 } }),
    local: st({ timer: { mode: 'break', running: true, endsAt: 9000, left: null, task: 'A', at: 2000 }, focusMin: 50, breakMin: 10 }) },
  { name: 'An older local timer loses',
    remote: st({ timer: { mode: 'focus', running: true, endsAt: 9000, left: null, task: 'A', at: 5000 }, focusMin: 45 }),
    local: st({ timer: { mode: 'break', running: false, endsAt: 0, left: 120000, task: null, at: 4000 }, focusMin: 15 }) },
  { name: 'Without base: a task the server has and this device doesn\'t stays',
    remote: st({ backlog: ['A', 'B'] }),
    local: st({ backlog: ['A'] }) },
  { name: 'Unknown fields from the server (here lists from a newer app) are kept',
    remote: st({ backlog: ['A'], lists: [{ id: 'l1', name: 'Shopping' }] }),
    local: st({ backlog: ['A', 'B'] }) },
  { name: 'A device without routines keeps the server\'s routines unchanged',
    remote: st({ backlog: ['A'], routines: [{ id: 'r1', name: 'Morning', steps: ['Water'] }], routinesDel: [] }),
    local: st({ backlog: ['A', 'B'] }) },
  { name: 'Routines: per id the newer change (at) wins, deleted ones stay deleted, sorted by id',
    remote: st({ routines: [{ id: 'b', name: 'Evening', steps: [{ t: 'Tidy the desk', min: 3 }], at: 200 },
      { id: 'c', name: 'Old', steps: [{ t: 'x', min: 0 }], at: 50 }], routinesDel: ['x'] }),
    local: st({ routines: [{ id: 'a', name: 'Morning', when: 'After getting up', steps: [{ t: 'Water', min: 1 }, { t: 'Stretch', min: 5 }], at: 100, last: 90 },
      { id: 'b', name: 'Evening 2', steps: [{ t: 'Tidy the desk', min: 5 }], at: 300 }, { id: 'x', name: 'Gone', steps: [], at: 999 }], routinesDel: ['c'] }) },
  { name: 'Look: the newer choice wins as a whole',
    remote: st({ look: { at: 1000, theme: 'nord', mode: 'dark', wallpaper: null, font: 'Theme', accents: { nord: '#ff0000' } } }),
    local: st({ look: { at: 2000, theme: 'papier', mode: 'auto', wallpaper: 'wellen', font: 'Grotesk', accents: {} } }) },
  { name: 'Look: an older or equally old local one loses, unknown fields inside stay',
    remote: st({ look: { at: 2000, theme: 'nord', mode: 'auto', wallpaper: null, font: 'Theme', accents: {}, glow: 3 } }),
    local: st({ look: { at: 2000, theme: 'papier', mode: 'auto', wallpaper: 'wellen', font: 'Grotesk', accents: {} } }) },
  { name: 'Look: the server has none yet, so the local one is added',
    remote: st({ backlog: ['A'] }),
    local: st({ backlog: ['A'], look: { at: 1, theme: 'nord', mode: 'dark', wallpaper: null, font: 'Theme', accents: {} } }) },
  { name: 'Devices: per id the newer seen wins, a removed device (out) stays removed, sorted by id',
    remote: st({ devices: { b2: { name: 'Windows · Chrome', kind: 'desktop', app: 'web', seen: 5000 },
      c3: { name: 'iPhone · App', kind: 'phone', app: 'web', seen: 3000, out: 6000 } } }),
    local: st({ devices: { a1: { name: 'Android', kind: 'phone', app: 'android', seen: 7000 },
      b2: { name: 'Laptop', kind: 'desktop', app: 'web', seen: 4000 }, c3: { name: 'iPhone · App', kind: 'phone', app: 'web', seen: 8000 } } }) },
  // with `base`: the server state this device last knew
  { name: 'Base: completed here while the server got a new task → stays completed',
    base: st({ backlog: ['A', 'B'] }), remote: st({ backlog: ['A', 'B', 'C'] }),
    local: st({ backlog: ['B'], history: [{ t: 'A', at: 2000 }] }) },
  { name: 'Base: deleted on the server while something was added here → stays deleted',
    base: st({ backlog: ['A', 'B'] }), remote: st({ backlog: ['B'] }),
    local: st({ backlog: ['A', 'B', 'C'], colors: { A: 'red', C: 'blue' } }) },
  { name: 'Base: deleted here while the server moved another task → stays deleted, the move counts',
    base: st({ now: ['A'], backlog: ['B', 'C'] }), remote: st({ now: ['A', 'C'], backlog: ['B'] }),
    local: st({ now: ['A'], backlog: ['C'] }) },
  { name: 'Base: moved here while the server got a new task → the move counts',
    base: st({ backlog: ['A', 'B'] }), remote: st({ backlog: ['A', 'B', 'C'] }),
    local: st({ now: ['B'], backlog: ['A'] }) },
  { name: 'Base: moved on both sides → the server\'s place counts',
    base: st({ backlog: ['A', 'B'] }), remote: st({ now: ['A'], backlog: ['B'] }),
    local: st({ backlog: ['B'], later: ['A'] }) },
  { name: 'Base: lists unchanged on the server → order and sections as here',
    base: st({ backlog: ['A', 'B', 'C'] }), remote: st({ backlog: ['A', 'B', 'C'], notes: { A: 'from there' } }),
    local: st({ now: ['C'], backlog: ['B', 'A', 'D'] }) },
  { name: 'Base: a completed task brought back here leaves the Done list again',
    base: st({ backlog: ['B'], history: [{ t: 'A', at: 1000 }] }), remote: st({ backlog: ['B', 'C'], history: [{ t: 'A', at: 1000 }] }),
    local: st({ backlog: ['A', 'B'] }) },
  { name: 'Base: notes, colours and focus time changed here are carried over, changed on both sides the server\'s stay',
    base: st({ backlog: ['A', 'B', 'C'], notes: { A: 'old', B: 'old', C: 'gone' }, colors: { A: 'red' }, spent: { A: 1000, B: 1000 } }),
    remote: st({ backlog: ['A', 'B', 'C', 'D'], notes: { A: 'old', B: 'there', C: 'gone' }, colors: { A: 'red' }, spent: { A: 3000, B: 1000 } }),
    local: st({ backlog: ['A', 'B', 'C'], notes: { A: 'here', B: 'here' }, colors: { A: 'blue', B: 'green' }, spent: { A: 2000, B: 5000 } }) },
  { name: 'Base: clearing the Done list was undone here → the entries stay',
    base: st({ historyDel: 5000 }), remote: st({ backlog: ['A'], historyDel: 5000 }),
    local: st({ history: [{ t: 'X', at: 4000 }] }) },
  { name: 'Icon and due date of a new local task go with it',
    remote: st({ backlog: ['A'], icons: { A: 'house' } }),
    local: st({ backlog: ['A', 'B'], icons: { A: 'mail', B: 'car' }, due: { B: { d: '2026-12-24', r: '09:00' } } }) },
  { name: 'Base: icons and due dates changed here are carried over, changed on both sides the server\'s stay',
    base: st({ backlog: ['A', 'B', 'C'], icons: { A: 'house', B: 'mail' }, due: { A: { d: '2026-12-24' }, C: { d: '2026-12-25', r: '08:00' } } }),
    remote: st({ backlog: ['A', 'B', 'C', 'D'], icons: { A: 'house', B: 'car' }, due: { A: { d: '2026-12-24' }, C: { d: '2026-12-25', r: '08:00' } } }),
    local: st({ backlog: ['A', 'B', 'C'], icons: { A: 'star', C: 'gift' }, due: { A: { d: '2026-12-31', r: '10:00' } } }) }
];
// Dates in the text of a new task (findDate; the core has the same rules in DateWords.kt)
const dateTexts = ['Decathlon morgen 15 Uhr', 'Morgen einkaufen', 'Arzt heute um 23:59 Uhr', 'Übermorgen lesen', 'Kino morgen Abend um 8', 'Sport Freitag',
  'Paket in 3 Tagen', 'Steuer bis morgen.', 'Dentist tomorrow 3pm', 'Rechnung vom 12.12. morgen bezahlen', 'Kapitel 3 am Montag', 'Geschenk am 24.12. um 10:30',
  'Morgen', 'heute 15 Uhr', 'Mo anrufen', 'so machen', 'Guten Morgen sagen', 'am Morgen Yoga', 'jeden Freitag Sport', 'jeden Tag 8 Uhr Yoga', 'Rechnung vom 12.12. prüfen',
  'Für morgen packen', 'Morgenroutine', 'Version 2.5 testen', '2.5 Liter Milch', 'von Montag bis Freitag Urlaub', '24. bis 26.12. Urlaub', 'heute oder morgen putzen',
  'von 15 bis 16 Uhr Yoga', '15-16 Uhr Yoga', 'Termin 31.2. prüfen', 'Laufen 5:30 min', 'every Friday gym', 'Call mum on Jan 3', 'Pay rent on the 1st of February 2027',
  'Meeting 2027-03-01 9:15', 'Friseur am 29.2.', 'Miete in einem Monat', 'Zahnarzt nächste Woche Dienstag 8 Uhr', 'Report by Friday 5 pm', 'Yoga at 7 am', 'Müll raus 7 Uhr',
  'Wäsche (morgen)', 'Party tonight', 'Brunch Sonntag Mittag um 1', 'Mi 14:30 Zahnarzt', 'Am Do Pakete holen', 'Auto TÜV März 2027', 'Büro am 3. März', 'ÜBERMORGEN ÄPFEL KAUFEN',
  'Bis Freitag, 8.1. Antrag abgeben', 'Milch und Brot', 'Urlaub ab 3.1. planen', 'in zwei Wochen Reifen wechseln', 'next week Monday review', 'Um 18 Uhr kochen', 'Anruf 25:00 Uhr', 'Tisch für 4 heute um 19 Uhr'];
const dateNows = [[2026, 11, 25, 10, 30], [2027, 0, 31, 21, 5]];   // a Friday morning, the last day of a month in the evening

// ---- Generate ----
const dateCases = texts => dateNows.flatMap(now => ['de', 'en'].map(lang => {
  const find = dates(now, lang), two = n => String(n).padStart(2, '0');
  return { today: `${now[0]}-${two(now[1] + 1)}-${two(now[2])}`, minute: now[3] * 60 + now[4], lang, cases: texts.map(input => ({ input, found: find(input) })) };
}));
async function build(old) {
  const codes = [];
  for (const code of [CODE_A, CODE_B]) codes.push({ code, display: web.fmtCode(code), link: `https://moritz249.github.io/startpage/#sync=${code}`,
    id: (await web.syncKeys(code)).id, keyHex: await rawKey(code) });
  const normalize = typed.map(input => ({ input, code: web.normCode(input) }));
  // Encrypted blobs contain a random IV; once generated they stay fixed (the check only decrypts them)
  const plaintext = JSON.stringify(payload);
  const blocks = old?.blocks ?? [];
  if (!old) for (const code of [CODE_A, CODE_B]) blocks.push({ code, plaintext, data: await web.encryptStr((await web.syncKeys(code)).key, plaintext) });
  const merge = mergeCases.map(c => ({ ...c, expected: web.mergeSync(c.remote, c.local, c.base) }));
  return { about: 'Test data for the Mono sync format, generated with the code from deploy/index.html. See docs/sync-format.md.',
    maxNow: web.MAX_NOW, codes, normalize, blocks, merge, dates: dateCases(dateTexts) };
}

const check = process.argv.includes('--check');
if (!check) {
  // keep the existing blobs (random IV), so regenerating only changes what the code changed
  const old = (() => { try { return JSON.parse(readFileSync(outFile, 'utf8')); } catch { return null; } })();
  writeFileSync(outFile, JSON.stringify(await build(old), null, 2) + '\n');
  console.log('wrote docs/sync-testdata.json');
} else {
  const old = JSON.parse(readFileSync(outFile, 'utf8'));
  const fresh = await build(old);
  let bad = 0;
  const ok = (name, cond) => { if (!cond) bad++; console.log(`${cond ? 'ok   ' : 'FAIL '} ${name}`); };
  for (const k of ['maxNow', 'codes', 'normalize', 'merge', 'dates']) ok(`${k} matches the current code`, JSON.stringify(old[k]) === JSON.stringify(fresh[k]));
  for (const b of old.blocks) {
    const got = await web.decryptStr((await web.syncKeys(b.code)).key, b.data).catch(() => null);
    ok(`blob for ${b.code} decrypts`, got === b.plaintext);
  }
  process.exitCode = bad ? 1 : 0;
}
