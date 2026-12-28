// Mono – icons and routine templates for the iPhone and the Android app, taken from deploy/index.html
// The icons (Lucide) become plain path commands (M, L, C, Z), so the app needs no SVG parser. Their names, labels and search
// words are the web app's; the names are what is synced.
//
//   node tests/app-data.mjs           writes iosApp/Mono/Data/icons.json and templates.json
//   node tests/app-data.mjs --check   checks the files against the current web app (changes nothing)
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';

const root = new URL('../', import.meta.url);
const html = readFileSync(new URL('deploy/index.html', root), 'utf8');
const outDir = new URL('iosApp/Mono/Data/', root);

function between(start, end, from = 0) {
  const a = html.indexOf(start, from);
  if (a < 0) throw new Error(`${start} not found in deploy/index.html`);
  const b = html.indexOf(end, a);
  if (b < 0) throw new Error(`${end} not found after ${start}`);
  return html.slice(a, b + end.length);
}
const web = new Function(`
  ${between('const TASK_ICONS = {', '\n};')}
  ${between('const ICON_WORDS = {', '\n};')}
  ${between('const ICON_BASE =', ';')}
  ${between('const ICON_EMOJI = ', ';\n')}
  const labels = ${between("{ 'house': 'Home'", ' }')};
  const de = [${between('routTpls: [', '\n  ]').slice('routTpls: ['.length)}, en = [${between('routTpls: [', '\n  ]', html.indexOf("routines: 'Routines'")).slice('routTpls: ['.length)};
  return { TASK_ICONS, ICON_WORDS, ICON_BASE, ICON_EMOJI, labels, de, en };`)();

// ---- SVG → absolute M, L, C, Z ----
const num = n => { const r = Math.round(n * 1000) / 1000; return String(r === 0 ? 0 : r); };

/** An arc as cubic curves (SVG 1.1, appendix F.6). */
function arc(x1, y1, rx, ry, angle, large, sweep, x2, y2) {
  if (x1 === x2 && y1 === y2) return [];
  if (!rx || !ry) return [['L', x2, y2]];
  rx = Math.abs(rx); ry = Math.abs(ry);
  const phi = angle * Math.PI / 180, cos = Math.cos(phi), sin = Math.sin(phi);
  const dx = (x1 - x2) / 2, dy = (y1 - y2) / 2, px = cos * dx + sin * dy, py = -sin * dx + cos * dy;
  const scale = Math.sqrt(px * px / (rx * rx) + py * py / (ry * ry));
  if (scale > 1) { rx *= scale; ry *= scale; }
  const d = rx * rx * py * py + ry * ry * px * px;
  const k = (large === sweep ? -1 : 1) * Math.sqrt(Math.max(0, (rx * rx * ry * ry - d) / d));
  const qx = k * rx * py / ry, qy = -k * ry * px / rx;
  const cx = cos * qx - sin * qy + (x1 + x2) / 2, cy = sin * qx + cos * qy + (y1 + y2) / 2;
  const start = Math.atan2((py - qy) / ry, (px - qx) / rx);
  let turn = Math.atan2((-py - qy) / ry, (-px - qx) / rx) - start;
  if (sweep && turn < 0) turn += 2 * Math.PI; else if (!sweep && turn > 0) turn -= 2 * Math.PI;
  const n = Math.ceil(Math.abs(turn) / (Math.PI / 2) - 1e-9), step = turn / n, t = 4 / 3 * Math.tan(step / 4), out = [];
  const at = (u, v) => [cx + cos * rx * u - sin * ry * v, cy + sin * rx * u + cos * ry * v];
  for (let i = 0; i < n; i++) {
    const a = start + i * step, b = a + step;
    out.push(['C', ...at(Math.cos(a) - t * Math.sin(a), Math.sin(a) + t * Math.cos(a)), ...at(Math.cos(b) + t * Math.sin(b), Math.sin(b) - t * Math.cos(b)), ...at(Math.cos(b), Math.sin(b))]);
  }
  out.at(-1).splice(5, 2, x2, y2);
  return out;
}

function path(d) {
  const out = [], tokens = d.match(/[a-zA-Z]|[-+]?(?:\d+\.?\d*|\.\d+)(?:e[-+]?\d+)?/g);
  let i = 0, x = 0, y = 0, sx = 0, sy = 0, cmd = '', last = null;   // last = control point for S and T
  // The two flags of an arc may be written together with the next number (“a2 2 0 012 2”): read them digit by digit
  const n = () => { if (tokens[i] === undefined || /[a-zA-Z]/.test(tokens[i])) throw new Error(`Bad path ${d}`); return +tokens[i++]; };
  const flag = () => { const t = tokens[i]; if (t[0] !== '0' && t[0] !== '1') throw new Error(`Bad arc flag in ${d}`); if (t.length > 1) tokens[i] = t.slice(1); else i++; return +t[0]; };
  while (i < tokens.length) {
    if (/[a-zA-Z]/.test(tokens[i])) cmd = tokens[i++];
    const rel = cmd === cmd.toLowerCase(), ox = rel ? x : 0, oy = rel ? y : 0, c = cmd.toUpperCase();
    let ctrl = null;
    if (c === 'M') { x = sx = ox + n(); y = sy = oy + n(); out.push(['M', x, y]); cmd = rel ? 'l' : 'L'; }
    else if (c === 'L') { x = ox + n(); y = oy + n(); out.push(['L', x, y]); }
    else if (c === 'H') { x = ox + n(); out.push(['L', x, y]); }
    else if (c === 'V') { y = oy + n(); out.push(['L', x, y]); }
    else if (c === 'C' || c === 'S') {
      const a = c === 'C' ? [ox + n(), oy + n()] : last?.[0] === 'C' ? [2 * x - last[1], 2 * y - last[2]] : [x, y];
      const b = [ox + n(), oy + n()], e = [ox + n(), oy + n()];
      out.push(['C', ...a, ...b, ...e]); [x, y] = e; ctrl = ['C', ...b];
    } else if (c === 'Q' || c === 'T') {
      const q = c === 'Q' ? [ox + n(), oy + n()] : last?.[0] === 'Q' ? [2 * x - last[1], 2 * y - last[2]] : [x, y], e = [ox + n(), oy + n()];
      out.push(['C', x + 2 / 3 * (q[0] - x), y + 2 / 3 * (q[1] - y), e[0] + 2 / 3 * (q[0] - e[0]), e[1] + 2 / 3 * (q[1] - e[1]), ...e]); [x, y] = e; ctrl = ['Q', ...q];
    } else if (c === 'A') {
      const rx = n(), ry = n(), angle = n(), large = flag(), sweep = flag(), ex = ox + n(), ey = oy + n();
      out.push(...arc(x, y, rx, ry, angle, large, sweep, ex, ey)); x = ex; y = ey;
    } else if (c === 'Z') { out.push(['Z']); x = sx; y = sy; cmd = ''; }
    else throw new Error(`Unknown command “${cmd}” in ${d}`);
    last = ctrl;
  }
  return out;
}

const ellipse = (cx, cy, rx, ry) => [['M', cx + rx, cy], ...arc(cx + rx, cy, rx, ry, 0, 0, 1, cx - rx, cy), ...arc(cx - rx, cy, rx, ry, 0, 0, 1, cx + rx, cy), ['Z']];
function rect(x, y, w, h, rx, ry) {
  if (!rx) return path(`M${x} ${y}h${w}v${h}h${-w}z`);
  return path(`M${x + rx} ${y}h${w - 2 * rx}a${rx} ${ry} 0 0 1 ${rx} ${ry}v${h - 2 * ry}a${rx} ${ry} 0 0 1 ${-rx} ${ry}h${-(w - 2 * rx)}a${rx} ${ry} 0 0 1 ${-rx} ${-ry}v${-(h - 2 * ry)}a${rx} ${ry} 0 0 1 ${rx} ${-ry}z`);
}

/** The inner SVG elements of an icon → { line: drawn, fill: filled as well (only a few dots) }. */
function convert(svg, name) {
  const line = [], fill = [];
  for (const [, tag, attrs] of svg.matchAll(/<(\w+)([^>]*?)\/?>/g)) {
    const a = Object.fromEntries([...attrs.matchAll(/([\w-]+)="([^"]*)"/g)].map(m => [m[1], m[2]])), v = (k, d = 0) => a[k] === undefined ? d : +a[k];
    const known = { path: ['d'], circle: ['cx', 'cy', 'r'], ellipse: ['cx', 'cy', 'rx', 'ry'], rect: ['x', 'y', 'width', 'height', 'rx', 'ry'], line: ['x1', 'y1', 'x2', 'y2'], polyline: ['points'], polygon: ['points'] }[tag];
    if (!known) throw new Error(`${name}: <${tag}> is not supported`);
    const odd = Object.keys(a).filter(k => !known.includes(k) && k !== 'fill');
    if (odd.length || (a.fill && a.fill !== 'currentColor')) throw new Error(`${name}: ${odd.join(', ') || 'fill'} is not supported`);
    const p = tag === 'path' ? path(a.d) : tag === 'circle' ? ellipse(v('cx'), v('cy'), v('r'), v('r')) : tag === 'ellipse' ? ellipse(v('cx'), v('cy'), v('rx'), v('ry'))
      : tag === 'rect' ? rect(v('x'), v('y'), v('width'), v('height'), v('rx', v('ry')), v('ry', v('rx'))) : tag === 'line' ? path(`M${a.x1} ${a.y1}L${a.x2} ${a.y2}`)
      : path(`M${a.points}${tag === 'polygon' ? 'z' : ''}`);
    line.push(...p); if (a.fill) fill.push(...p);
  }
  if (!line.length) throw new Error(`${name}: nothing to draw`);
  const text = cmds => cmds.map(c => c[0] + c.slice(1).map(num).join(' ')).join('');
  return { line: text(line), ...(fill.length && { fill: text(fill) }) };
}

// ---- Build ----
const plain = s => s.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/ß/g, 'ss');
const icons = Object.entries(web.TASK_ICONS).map(([name, svg]) => {
  const readable = name.replace(/-\d$/, '').replace(/-/g, ' ');
  return { name, de: web.ICON_WORDS[name]?.split(/[,|]/)[0] || readable, en: web.labels[name] || readable,
    words: [...new Set(plain(name + ' ' + (web.ICON_WORDS[name] || '')).split(/[^a-z0-9]+/).filter(Boolean))].join(' '), ...convert(svg, name), ...(web.ICON_EMOJI[name] && { emoji: web.ICON_EMOJI[name] }) };
});
const template = t => ({ name: t.name, icon: t.icon, color: t.color, when: t.when, famous: !!t.famous,
  steps: t.steps.map(([text, minutes, icon, optional]) => ({ text, minutes: minutes || 0, ...(icon && { icon }), ...(optional && { optional: true }) })),
  ...(t.src && { source: t.src[0], ...(t.src[1] && { url: t.src[1] }) }) });
const files = {
  'icons.json': '[\n' + icons.map(x => JSON.stringify(x)).join(',\n') + '\n]\n',
  'templates.json': JSON.stringify({ de: web.de.map(template), en: web.en.map(template) }, null, 1) + '\n',
};

if (process.argv.includes('--check')) {
  const old = f => { try { return readFileSync(new URL(f, outDir), 'utf8'); } catch { return ''; } };
  const bad = Object.keys(files).filter(f => old(f) !== files[f]);
  if (bad.length) { console.error(`Out of date: ${bad.join(', ')} – run node tests/app-data.mjs`); process.exit(1); }
  console.log('Icons and templates up to date');
} else {
  mkdirSync(outDir, { recursive: true });
  for (const [f, text] of Object.entries(files)) writeFileSync(new URL(f, outDir), text);
  console.log(`Wrote ${icons.length} icons and ${web.de.length} templates`);
}
