// Mono – design tokens for the native apps (see docs/design-tokens.md)
// Takes THEMES, TILES and FONT_W from deploy/index.html, so the native apps get exactly the web app's colours.
// What the CSS does per style (corners, neutral buttons, timer, fonts) is in STYLES / EXTRA below, measured from the
// web app at phone width; keep it in step when a theme's CSS changes.
//
//   node tests/design-tokens.mjs           regenerates docs/design-tokens.json and the themes of the Android and iPhone apps (ThemeTokens.kt, .swift)
//   node tests/design-tokens.mjs --check   checks the files against the current web app (changes nothing)
import { readFileSync, writeFileSync } from 'node:fs';

const root = new URL('../', import.meta.url);
const html = readFileSync(new URL('deploy/index.html', root), 'utf8');
const jsonFile = new URL('docs/design-tokens.json', root);
const ktFile = new URL('androidApp/src/main/kotlin/app/mono/android/ui/ThemeTokens.kt', root);
const swiftFile = new URL('iosApp/Mono/Theme/ThemeTokens.swift', root);

// ---- Extract from the web app ----
function between(start, end) {
  const a = html.indexOf(start);
  if (a < 0) throw new Error(`${start} not found in deploy/index.html`);
  const b = html.indexOf(end, a);
  if (b < 0) throw new Error(`${end} not found after ${start}`);
  return html.slice(a, b + end.length);
}
const web = new Function(`
  ${between('const hexA =', "THEMES.anksbanks.style = 'anks';")}
  ${between('const TILES = {', '\n};')}
  ${between('const FONT_W =', ';')}
  return { THEMES, TILES, FONT_W };`)();

// ---- Colours: '#rgb', '#rrggbb', '#rrggbbaa' or 'rgba(r,g,b,a)' → '#rrggbb' / '#rrggbbaa' ----
function norm(c) {
  c = c.trim().toLowerCase();
  let m = c.match(/^#([0-9a-f]{3})$/);
  if (m) return '#' + [...m[1]].map(x => x + x).join('');
  if (/^#[0-9a-f]{6}([0-9a-f]{2})?$/.test(c)) return c;
  m = c.match(/^rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*(?:,\s*([\d.]+)\s*)?\)$/);
  if (!m) throw new Error(`Unknown colour ${c}`);
  const h = n => (+n).toString(16).padStart(2, '0');
  const a = m[4] === undefined ? '' : h(Math.round(+m[4] * 255));
  return '#' + h(m[1]) + h(m[2]) + h(m[3]) + (a === 'ff' ? '' : a);
}
// 'fg at 9 %' → fg with alpha (what color-mix(in srgb, X p%, transparent) gives)
const alpha = (c, p) => norm(c).slice(0, 7) + Math.round(p * 255).toString(16).padStart(2, '0');
// color-mix(in srgb, a p%, b) for opaque colours
function mix(a, p, b) {
  const rgb = x => [1, 3, 5].map(i => parseInt(norm(x).slice(i, i + 2), 16));
  const [x, y] = [rgb(a), rgb(b)];
  return '#' + x.map((v, i) => Math.round(v * p + y[i] * (1 - p)).toString(16).padStart(2, '0')).join('');
}

// ---- Per style: corners (dp), fonts, task lettering. Values as the web app computes them at phone width ----
const STYLES = {
  '':      { button: 10, small: 8, timer: 12, card: 16, keyShadow: false },   // --br 10, --brs 8, timer --br+2, .group 16
  papier:  { button: 6, small: 6, timer: 8, card: 8, keyShadow: false, cardBorder: true, panelBorder: 1.5, panelShadow: 6, mono: true },
  kiosk:   { button: 6, small: 6, timer: 6, card: 6, keyShadow: false, cardBorder: true },
  taktik:  { button: 2, small: 2, timer: 2, card: 2, keyShadow: false, label: 'SpaceMono', upper: true },
  anks:    { button: 10, small: 8, timer: 12, card: 16, keyShadow: true },
  raster:  { button: 0, small: 0, timer: 0, card: 16, keyShadow: false },
  quadrat: { button: 0, small: 0, timer: 0, card: 16, keyShadow: false },
  stijl:   { button: 0, small: 0, timer: 0, card: 16, keyShadow: false },
  ultra:   { button: 999, small: 999, timer: 999, card: 16, keyShadow: false },
  flieder: { button: 4, small: 4, timer: 4, card: 16, keyShadow: false },
  signal:  { button: 0, small: 0, timer: 0, card: 16, keyShadow: false },
  revue:   { button: 16, small: 12, timer: 16, card: 16, keyShadow: false },
};
// Task letter spacing in em (#task, per style)
const TASK_SPACING = { '': -.02, papier: -.035, kiosk: -.02, taktik: .01, anks: -.02, raster: -.045, quadrat: -.035, stijl: -.04,
  ultra: -.05, flieder: -.03, signal: -.045, revue: -.02 };
// Theme fonts → font files in deploy/fonts (and androidApp/src/main/res/font). Basteleur has a Reserved Font Name, so it
// isn't converted to TTF for the apps; they use Fraunces there.
const FONTS = { Grotesk: 'SpaceGrotesk', Instrument: 'InstrumentSerif', Syne: 'Syne', Fraunces: 'Fraunces', Basteleur: 'Fraunces' };

// Neutral buttons (Done, New task, Board when they are not the next step), the timer's background and the outline of
// windows. Default: --fg at 9 %, timer on --tint. Per theme where the CSS sets its own (--surface, --kbtn, --tkbtn, --key …).
const EXTRA = {
  papier:       { button: mix('#0a0a0a', .07, '#ffffff'), buttonBorder: alpha('#0a0a0a', .16), timer: '#ffffff', timerBorder: '#e5e5e5', outline: '#0a0a0a', hard: '#0a0a0a' },
  papierDunkel: { button: mix('#fafaf9', .07, '#141414'), buttonBorder: alpha('#fafaf9', .16), timer: '#141414', timerBorder: '#262626', outline: '#3a3a3a', hard: '#000000' },
  kiosk:        { button: '#e3e3e3', timer: '#e3e3e3' },
  kioskDunkel:  { button: '#333333', timer: '#333333' },
  taktik:       { button: '#1c1c19', buttonBorder: '#3a3a34' },
  taktikHell:   { button: '#e2e0d6', buttonBorder: '#bdbaa9' },
  anksbanks:    { button: '#f7f6fa', timer: '#ffffff8c', keyShadow: 'rgba(70,60,100,.18)', tag: '#8f6fcf', tagFg: '#ffffff' },
  anksDunkel:   { button: '#2a3a35', timer: 'rgba(255,255,255,.07)', keyShadow: 'rgba(0,0,0,.45)', tag: '#b39ae6', tagFg: '#16211e' },
  raster:       { timer: 'transparent', buttonBorder: '#deded8' },
  rasterDunkel: { timer: 'transparent', buttonBorder: '#2c2c2a' },
  quadrat:      { timer: 'transparent' }, quadratDunkel: { timer: 'transparent' },
  stijl:        { timer: 'transparent' }, stijlDunkel: { timer: 'transparent' },
  signal:       { timer: 'transparent' }, signalDunkel: { timer: 'transparent' },
};

// ---- Build ----
const tileOf = {};
for (const [tile, t] of Object.entries(web.TILES)) {
  const pairs = t.styles ? Object.entries(t.styles) : [[null, t]];
  for (const [variant, p] of pairs) {
    tileOf[p.light] = { tile, variant, dark: false };
    tileOf[p.dark] = { tile, variant, dark: true };
  }
}
const themes = {};
for (const [id, t] of Object.entries(web.THEMES)) {
  const v = t.vars, style = t.style || '', s = STYLES[style], x = EXTRA[id] || {};
  if (!s) throw new Error(`No STYLES entry for style “${style}” (theme ${id})`);
  if (!tileOf[id]) throw new Error(`Theme ${id} is in no TILES entry`);
  const c = k => norm(v[k]);
  // The next step: Papier and Kiosk use accent2, themes with their own accent use it, otherwise the text colour
  const [step, stepFg] = style === 'papier' || style === 'kiosk' ? [c('--accent2'), c('--accent2-fg')]
    : t.accent ? [c('--accent'), c('--accent-fg')] : [c('--fg'), c('--bg')];
  const fg = c('--fg');
  themes[id] = {
    name: t.name, ...tileOf[id], style,
    fonts: { display: FONTS[t.display] || null, label: s.label || null, timerMono: !!s.mono },
    task: { weight: web.FONT_W[t.display] || 600, letterSpacing: TASK_SPACING[style], uppercase: !!s.upper },
    colors: {
      bg: c('--bg'), fg, muted: c('--muted'), line: c('--line'), panel: c('--panel'), tint: c('--tint'), tint2: c('--tint2'),
      accent: c('--accent'), accentFg: c('--accent-fg'), accent2: c('--accent2'), accent2Fg: c('--accent2-fg'), danger: c('--danger'),
      step, stepFg,
      button: norm(x.button || alpha(fg, .09)), buttonBorder: x.buttonBorder ? norm(x.buttonBorder) : null,
      timer: x.timer === 'transparent' ? '#00000000' : norm(x.timer || v['--tint']), timerBorder: x.timerBorder ? norm(x.timerBorder) : null,
      tag: norm(x.tag || step), tagFg: norm(x.tagFg || stepFg),
      outline: x.outline ? norm(x.outline) : null, hard: x.hard ? norm(x.hard) : null,
      keyShadow: x.keyShadow ? norm(x.keyShadow) : null,
    },
    shape: { button: s.button, small: s.small, timer: s.timer, card: s.card, cardBorder: !!s.cardBorder, panelBorder: s.panelBorder || 0, panelShadow: s.panelShadow || 0 },
  };
}
const tiles = Object.fromEntries(Object.entries(web.TILES).map(([k, t]) => [k, t.styles ? { styles: t.styles } : { light: t.light, dark: t.dark }]));
const json = JSON.stringify({
  note: 'Generated by tests/design-tokens.mjs from deploy/index.html – do not edit. Rules: docs/design-tokens.md',
  tiles, themes,
}, null, 2) + '\n';

// ---- Kotlin ----
const k = col => col ? `Color(0x${(col.length === 9 ? col.slice(7) : 'ff') + col.slice(1, 7)})`.toUpperCase().replace('COLOR(0X', 'Color(0x') : 'null';
const str = s => s == null ? 'null' : JSON.stringify(s);
const lines = Object.entries(themes).map(([id, t]) => {
  const c = t.colors;
  return `    ${JSON.stringify(id)} to MonoTokens(
        id = ${str(id)}, tile = ${str(t.tile)}, variant = ${str(t.variant)}, dark = ${t.dark}, style = ${str(t.style)},
        display = ${str(t.fonts.display)}, label = ${str(t.fonts.label)}, timerMono = ${t.fonts.timerMono},
        taskWeight = ${t.task.weight}, taskSpacing = ${t.task.letterSpacing}f, taskUpper = ${t.task.uppercase},
        bg = ${k(c.bg)}, fg = ${k(c.fg)}, muted = ${k(c.muted)}, line = ${k(c.line)}, panel = ${k(c.panel)}, tint = ${k(c.tint)}, tint2 = ${k(c.tint2)},
        accent = ${k(c.accent)}, accentFg = ${k(c.accentFg)}, accent2 = ${k(c.accent2)}, accent2Fg = ${k(c.accent2Fg)}, danger = ${k(c.danger)},
        step = ${k(c.step)}, stepFg = ${k(c.stepFg)}, button = ${k(c.button)}, buttonBorder = ${k(c.buttonBorder)},
        timer = ${k(c.timer)}, timerBorder = ${k(c.timerBorder)}, tag = ${k(c.tag)}, tagFg = ${k(c.tagFg)},
        outline = ${k(c.outline)}, hard = ${k(c.hard)}, keyShadow = ${k(c.keyShadow)},
        rButton = ${t.shape.button}, rSmall = ${t.shape.small}, rTimer = ${t.shape.timer}, rCard = ${t.shape.card},
        cardBorder = ${t.shape.cardBorder}, panelBorder = ${t.shape.panelBorder}f, panelShadow = ${t.shape.panelShadow},
    ),`;
});
const tileLines = Object.entries(web.TILES).map(([tile, t]) => t.styles
  ? `    ${JSON.stringify(tile)} to mapOf(${Object.entries(t.styles).map(([v, p]) => `${JSON.stringify(v)} to (${JSON.stringify(p.light)} to ${JSON.stringify(p.dark)})`).join(', ')}),`
  : `    ${JSON.stringify(tile)} to mapOf("" to (${JSON.stringify(t.light)} to ${JSON.stringify(t.dark)})),`);
const kt = `// Generated by tests/design-tokens.mjs from deploy/index.html – do not edit; run \`node tests/design-tokens.mjs\`.
package app.mono.android.ui

import androidx.compose.ui.graphics.Color

/** Theme tiles as in the web app: tile → style variant ("" if none) → (light id, dark id). */
val TILES: Map<String, Map<String, Pair<String, String>>> = linkedMapOf(
${tileLines.join('\n')}
)

/** Every concrete theme, light and dark. See docs/design-tokens.md for what each value is for. */
val THEMES: Map<String, MonoTokens> = linkedMapOf(
${lines.join('\n')}
)
`;

// ---- Swift (the iPhone app needs part of the values) ----
// The web app's cards have a tint and partly an outline. iOS lists only have a page and rows on it, so both need enough contrast:
// dark themes get lighter rows, light ones a darker page. Lines and outlines become stronger until they can be seen.
const over = (c, base) => c.length === 9 ? mix(c.slice(0, 7), parseInt(c.slice(7), 16) / 255, base) : c;
const light = c => [1, 3, 5].map(i => parseInt(c.slice(i, i + 2), 16) / 255).map(v => v <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4)
  .reduce((sum, v, i) => sum + v * [.2126, .7152, .0722][i], 0);
const contrast = (a, b) => { const [x, y] = [light(a), light(b)].sort((p, q) => q - p); return (x + .05) / (y + .05); };
/** `c`, mixed with as little of `fg` as it takes to stand out from `from`. */
function until(c, fg, from, ratio) {
  for (let p = 0; p <= 1; p += .01) { const m = mix(fg, p, c); if (contrast(m, from) >= ratio) return m; }
  throw new Error(`${c} never stands out from ${from}`);
}
function listColors(c, dark) {
  let page = c.bg, panel = over(c.panel, c.bg);
  if (contrast(panel, page) < 1.14) {
    if (dark || light(panel) < light(page)) panel = until(light(panel) < light(page) && dark ? page : panel, c.fg, page, 1.14);
    else page = until(page, c.fg, panel, 1.14);
  }
  const line = until(over(c.line, panel), c.fg, panel, 1.4);
  return { page, panel, line, muted: until(over(c.muted, page), c.fg, page, 4.5), edge: until(line, c.fg, panel, 2.2), button: until(over(c.button, panel), c.fg, panel, 1.14) };
}
const sw = col => `Color(hex: 0x${(col.slice(1, 7) + (col.length === 9 ? col.slice(7) : 'ff')).toUpperCase()})`;
const swTheme = id => {
  const t = themes[id], c = { ...t.colors, ...listColors(t.colors, t.dark) };
  return `ThemeTokens(
            id: ${str(id)}, dark: ${t.dark}, font: ${t.fonts.display ? str(t.fonts.display) : 'nil'}, weight: ${t.task.weight}, tracking: ${t.task.letterSpacing}, uppercase: ${t.task.uppercase},
            bg: ${sw(c.bg)}, fg: ${sw(c.fg)}, muted: ${sw(c.muted)}, line: ${sw(c.line)}, panel: ${sw(c.panel)},
            page: ${sw(c.page)}, edge: ${sw(c.edge)},
            danger: ${sw(c.danger)}, step: ${sw(c.step)}, stepFg: ${sw(c.stepFg)}, button: ${sw(c.button)}, pattern: ${sw(c.accent2)},
            buttonRadius: ${t.shape.button}, cardRadius: ${t.shape.card})`;
};
const swift = `// Generated by tests/design-tokens.mjs from deploy/index.html – do not edit; run \`node tests/design-tokens.mjs\`.
import SwiftUI

nonisolated extension Theme {
    /// The web app's themes in its order. Each value is explained in docs/design-tokens.md.
    static let all: [Theme] = [
${Object.entries(web.TILES).map(([tile, t]) => {
  const p = t.styles ? Object.values(t.styles)[0] : t;
  return `        Theme(id: ${str(tile)}, name: ${str(['anksbanks', 'coolnight', 'duckbones', 'tokyonight'].includes(tile) ? tile : tile[0].toUpperCase() + tile.slice(1))}, light: ${swTheme(p.light)}, dark: ${swTheme(p.dark)}),`;
}).join('\n')}
    ]

    /// Further styles of a tile (Bauhaus: Quadrat, Stijl), chosen under Appearance.
    static let styles: [Theme] = [
${Object.entries(web.TILES).filter(([, t]) => t.styles).flatMap(([tile, t]) => Object.entries(t.styles).slice(1).map(([v, p]) =>
  `        Theme(id: ${str(tile + '.' + v)}, name: ${str(v[0].toUpperCase() + v.slice(1))}, light: ${swTheme(p.light)}, dark: ${swTheme(p.dark)}),`)).join('\n')}
    ]
}
`;

if (process.argv.includes('--check')) {
  const old = f => { try { return readFileSync(f, 'utf8'); } catch { return ''; } };
  const bad = [[jsonFile, json], [ktFile, kt], [swiftFile, swift]].filter(([f, v]) => old(f) !== v).map(([f]) => f.pathname.split('/').slice(-2).join('/'));
  if (bad.length) { console.error(`Out of date: ${bad.join(', ')} – run node tests/design-tokens.mjs`); process.exit(1); }
  console.log('Design tokens up to date');
} else {
  writeFileSync(jsonFile, json);
  writeFileSync(ktFile, kt);
  writeFileSync(swiftFile, swift);
  console.log(`Wrote ${Object.keys(themes).length} themes`);
}
