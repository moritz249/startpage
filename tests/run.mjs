// Runs checks.js in Chromium, as a phone and as a desktop at the same time, and prints only errors.
//   node tests/run.mjs         everyday: four themes
//   node tests/run.mjs --all   every theme: after changes to colours, themes or fonts
// Also runs the three quick comparisons with the generated data. Needs Playwright (npm i -g playwright && npx playwright install chromium).
import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';
import { execFile, execSync } from 'node:child_process';
import { createRequire } from 'node:module';
import { extname, join, normalize } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = fileURLToPath(new URL('..', import.meta.url)), deploy = join(root, 'deploy');
const QUICK = ['papier', 'papierDunkel', 'kiosk', 'ultra'];   // the default light and dark, one without line icons, one with round shapes
const all = process.argv.includes('--all');

const load = () => {
  try { return createRequire(import.meta.url)('playwright'); } catch { /* not in a parent folder: use the global one */ }
  return createRequire(join(execSync('npm root -g', { encoding: 'utf8' }).trim(), 'x.js'))('playwright');
};
const { chromium, devices } = load();

const types = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.svg': 'image/svg+xml', '.woff2': 'font/woff2', '.png': 'image/png', '.json': 'application/json', '.webmanifest': 'application/manifest+json' };
const server = createServer(async (req, res) => {
  const path = normalize(decodeURIComponent(new URL(req.url, 'http://x').pathname));
  try {
    const body = await readFile(join(deploy, /[\\/]$/.test(path) ? path + 'index.html' : path));
    res.writeHead(200, { 'content-type': types[extname(path) || '.html'] || 'application/octet-stream' }).end(body);
  } catch { res.writeHead(404).end(); }
});
await new Promise(r => server.listen(0, '127.0.0.1', r));

let failed = false;
const report = (name, ok, text) => { if (!ok) failed = true; console.log(`${ok ? 'ok    ' : 'FEHLER'} ${name}: ${text}`); };
const source = await readFile(join(root, 'tests/checks.js'), 'utf8');
const browser = await chromium.launch();

const inApp = async (name, options) => {
  const start = Date.now(), context = await browser.newContext({ ...options, locale: 'de-DE', serviceWorkers: 'block' }), page = await context.newPage(), errors = [];
  page.on('pageerror', e => errors.push(e.message));
  try {
    await page.goto(`http://127.0.0.1:${server.address().port}/`);
    await page.evaluate(ids => {
      if (ids?.some(id => !THEMES[id])) throw new Error('Unknown theme in QUICK (tests/run.mjs)');
      globalThis.CHECK_THEMES = ids;
      $('welcome').classList.remove('open'); state.welcomed = state.introSeen = true; state.tour = TOUR.length; applyTheme();   // like after the first start, whose screen covers everything
    }, all ? null : QUICK);
    const result = await page.evaluate(source);
    report(name, / ok$/.test(result) && !errors.length, `${[result, ...errors].join('; ')} (${Math.round((Date.now() - start) / 1000)} s)`);
  } catch (e) { report(name, false, e.message); }
  await context.close();
};
const compare = file => new Promise(done => execFile(process.execPath, [join(root, 'tests', file), '--check'], { cwd: root }, (e, out, err) => {
  report(file, !e, e ? (out + err).trim().slice(0, 1500) : 'passt'); done();
}));

await Promise.all([
  inApp('iPhone 13', devices['iPhone 13']), inApp('Desktop', { viewport: { width: 1440, height: 900 } }),
  ...['sync-testdata.mjs', 'design-tokens.mjs', 'app-data.mjs'].map(compare),
]);
await browser.close(); server.close();
process.exitCode = failed ? 1 : 0;
