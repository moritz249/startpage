// Mono – Testdaten für das Sync-Format (siehe docs/sync-format.md)
// Nimmt die echten Sync-Funktionen aus deploy/index.html, damit die Testdaten genau dem Verhalten der Web-App entsprechen.
//
//   node tests/sync-testdata.mjs           erzeugt docs/sync-testdata.json neu
//   node tests/sync-testdata.mjs --check   prüft die vorhandene Datei gegen den aktuellen Code (ändert nichts)
import { readFileSync, writeFileSync } from 'node:fs';

const root = new URL('../', import.meta.url);
const html = readFileSync(new URL('deploy/index.html', root), 'utf8');
const outFile = new URL('docs/sync-testdata.json', root);

// ---- Funktionen aus der Web-App herauslösen ----
function grab(name) {
  const fn = html.match(new RegExp(`(?:async )?function ${name}\\(`));
  if (fn) {   // bis zur passenden schließenden Klammer
    let i = html.indexOf('{', fn.index), depth = 0;
    for (; i < html.length; i++) { if (html[i] === '{') depth++; else if (html[i] === '}' && --depth === 0) break; }
    return html.slice(fn.index, i + 1);
  }
  const line = html.match(new RegExp(`^const ${name} = .*$`, 'm'));
  if (!line) throw new Error(`${name} nicht in deploy/index.html gefunden`);
  return line[0];
}
const names = ['B32', 'MAX_NOW', 'normCode', 'fmtCode', 'b64', 'unb64', 'syncKeys', 'encryptStr', 'decryptStr', 'mergeSync'];
const web = new Function(`${names.map(grab).join('\n')}\nreturn { ${names.join(', ')} };`)();

const hex = u8 => [...new Uint8Array(u8)].map(b => b.toString(16).padStart(2, '0')).join('');
const rawKey = async code => hex(await crypto.subtle.digest('SHA-256', new TextEncoder().encode('mono-key:' + code)));

// ---- Eingaben ----
const CODE_A = [...Array(26).keys()].map(i => web.B32[i]).join('');   // 0123456789abcdefghjkmnpqrs
const CODE_B = '7f3kq9m2xv8hd4tn6wcb1rjs5p';
const typed = [   // so tippt man den Code ab → so wird er angeglichen
  'OIL0 1234 5678 9ABC DEFG HJKM NP',
  '0123-4567-89ab-cdef-ghjk-mnpq-rs',
  '7F3K Q9M2 XV8H D4TN 6WCB IRJS 5P',
  'uuuu'
];
const payload = {
  now: ['Angebot schreiben', 'Rechnung prüfen'],
  backlog: ['Steuer vorbereiten', 'Fahrrad 🚲 reparieren'],
  later: ['Japanisch lernen'],
  doneText: null,
  history: [{ t: 'Mails beantworten', at: 1765350000000, ms: 1500000 }, { t: 'Einkaufen', at: 1765263600000 }],
  colors: { 'Angebot schreiben': 'red', 'Japanisch lernen': 'blue' },
  spent: { 'Angebot schreiben': 900000 },
  notes: { 'Angebot schreiben': '- Preise aus 2026\n- an Frau Müller' },
  timer: { mode: 'focus', running: true, endsAt: 1765353600000, left: null, task: 'Angebot schreiben', at: 1765352100000 },
  focusMin: 25,
  breakMin: 5
};
const base = () => ({ now: [], backlog: [], later: [], doneText: null, history: [], colors: {}, spent: {}, notes: {},
  timer: { mode: 'focus', running: false, endsAt: 0, left: null, task: null, at: 0 }, focusMin: 25, breakMin: 5 });
const st = o => ({ ...base(), ...o });
const mergeCases = [
  { name: 'Eigene neue Aufgabe kommt in ihren Abschnitt dazu, mit Farbe, Zeit und Notiz',
    remote: st({ backlog: ['A'] }),
    local: st({ backlog: ['A', 'B'], colors: { B: 'green' }, spent: { B: 60000 }, notes: { B: 'Notiz zu B' } }) },
  { name: 'Auf dem Server erledigte Aufgabe kommt nicht zurück',
    remote: st({ history: [{ t: 'B', at: 2000 }] }),
    local: st({ backlog: ['B'] }) },
  { name: 'Jetzt ist voll (MAX_NOW = 3) → eigene Jetzt-Aufgabe landet in Als Nächstes',
    remote: st({ now: ['A', 'B', 'C'], backlog: ['X'] }),
    local: st({ now: ['D'] }) },
  { name: 'Erledigt-Listen werden vereinigt, doppelte (t|at) entfallen, neueste zuerst',
    remote: st({ history: [{ t: 'A', at: 3000 }, { t: 'B', at: 1000 }] }),
    local: st({ history: [{ t: 'C', at: 2000, ms: 60000 }, { t: 'B', at: 1000 }] }) },
  { name: 'Neuerer Timer auf diesem Gerät gewinnt, samt Fokus- und Pausenlänge',
    remote: st({ timer: { mode: 'focus', running: false, endsAt: 0, left: null, task: null, at: 1000 } }),
    local: st({ timer: { mode: 'break', running: true, endsAt: 9000, left: null, task: 'A', at: 2000 }, focusMin: 50, breakMin: 10 }) },
  { name: 'Älterer Timer auf diesem Gerät verliert',
    remote: st({ timer: { mode: 'focus', running: true, endsAt: 9000, left: null, task: 'A', at: 5000 }, focusMin: 45 }),
    local: st({ timer: { mode: 'break', running: false, endsAt: 0, left: 120000, task: null, at: 4000 }, focusMin: 15 }) },
  { name: 'Lokal gelöschte Aufgabe, die der Server noch hat, bleibt (Server gewinnt)',
    remote: st({ backlog: ['A', 'B'] }),
    local: st({ backlog: ['A'] }) }
];

// ---- Erzeugen ----
async function build(old) {
  const codes = [];
  for (const code of [CODE_A, CODE_B]) codes.push({ code, display: web.fmtCode(code), link: `https://moritz249.github.io/startpage/#sync=${code}`,
    id: (await web.syncKeys(code)).id, keyHex: await rawKey(code) });
  const normalize = typed.map(input => ({ input, code: web.normCode(input) }));
  // Verschlüsselte Blöcke enthalten einen zufälligen IV; einmal erzeugt bleiben sie fest (beim Prüfen nur entschlüsseln)
  const plaintext = JSON.stringify(payload);
  const blocks = old?.blocks ?? [];
  if (!old) for (const code of [CODE_A, CODE_B]) blocks.push({ code, plaintext, data: await web.encryptStr((await web.syncKeys(code)).key, plaintext) });
  const merge = mergeCases.map(c => ({ ...c, expected: web.mergeSync(c.remote, c.local) }));
  return { about: 'Testdaten für das Mono-Sync-Format, erzeugt mit dem Code aus deploy/index.html. Siehe docs/sync-format.md.',
    maxNow: web.MAX_NOW, codes, normalize, blocks, merge };
}

const check = process.argv.includes('--check');
if (!check) {
  writeFileSync(outFile, JSON.stringify(await build(null), null, 2) + '\n');
  console.log('docs/sync-testdata.json geschrieben');
} else {
  const old = JSON.parse(readFileSync(outFile, 'utf8'));
  const fresh = await build(old);
  let bad = 0;
  const ok = (name, cond) => { if (!cond) bad++; console.log(`${cond ? 'ok    ' : 'FEHLER'} ${name}`); };
  for (const k of ['maxNow', 'codes', 'normalize', 'merge']) ok(`${k} entspricht dem aktuellen Code`, JSON.stringify(old[k]) === JSON.stringify(fresh[k]));
  for (const b of old.blocks) {
    const got = await web.decryptStr((await web.syncKeys(b.code)).key, b.data).catch(() => null);
    ok(`Block für ${b.code} lässt sich entschlüsseln`, got === b.plaintext);
  }
  process.exitCode = bad ? 1 : 0;
}
