// Signs the extensions for Firefox at addons.mozilla.org, "unlisted" (not in the store, only signed), and puts the signed
// files into deploy/download/ for the info page. Uses Mozilla's own tool web-ext (fetched by npx on first run).
//
//   node chrome/sign-firefox.mjs              both extensions
//   node chrome/sign-firefox.mjs Mono-Tab     only this one (e.g. after one failed)
//
// Asks for the API key and secret (addons.mozilla.org → Tools → Manage API Keys); nothing is saved. They can also come from
// the variables WEB_EXT_API_KEY and WEB_EXT_API_SECRET. Mozilla accepts each version only once: raise "version" in the
// manifest.json before signing again.
import { spawnSync } from 'node:child_process';
import { readdirSync, readFileSync, rmSync, mkdirSync, copyFileSync, statSync } from 'node:fs';
import { createInterface } from 'node:readline/promises';
import { fileURLToPath } from 'node:url';
import { join, dirname } from 'node:path';

const here = dirname(fileURLToPath(import.meta.url));
const out = join(here, '..', 'deploy', 'download');
const tmp = join(here, '.signed');   // web-ext's download folder, gitignored
const all = { 'Mono': 'Mono-Firefox.xpi', 'Mono-Tab': 'Mono-Firefox-Tab.xpi' };
const pick = process.argv.slice(2);
const bad = pick.filter(d => !all[d]);
if (bad.length) { console.error(`Unknown: ${bad.join(', ')}. Choose from: ${Object.keys(all).join(', ')}`); process.exit(1); }
const dirs = pick.length ? pick : Object.keys(all);

const env = { ...process.env };
if (!env.WEB_EXT_API_KEY || !env.WEB_EXT_API_SECRET) {
  const rl = createInterface({ input: process.stdin }), lines = rl[Symbol.asyncIterator]();
  const ask = async q => { process.stdout.write(q); const { value = '' } = await lines.next(); return value.trim(); };
  if (!env.WEB_EXT_API_KEY) env.WEB_EXT_API_KEY = await ask('API key (JWT issuer, user:…): ');
  if (!env.WEB_EXT_API_SECRET) env.WEB_EXT_API_SECRET = await ask('API secret (JWT secret): ');
  rl.close();
}
if (!env.WEB_EXT_API_KEY || !env.WEB_EXT_API_SECRET) { console.error('Key and secret are needed.'); process.exit(1); }

for (const dir of dirs) {
  const src = join(here, dir), art = join(tmp, dir);
  const { version } = JSON.parse(readFileSync(join(src, 'manifest.json'), 'utf8'));
  console.log(`\n${dir} ${version}: signing (usually takes a few minutes) …`);
  rmSync(art, { recursive: true, force: true }); mkdirSync(art, { recursive: true });
  // the key travels in the environment, not on the command line
  const r = spawnSync(`npx --yes web-ext sign --channel unlisted --source-dir "${src}" --artifacts-dir "${art}"`,
    { stdio: 'inherit', shell: true, env });
  const xpi = readdirSync(art).find(f => f.endsWith('.xpi'));
  if (r.status !== 0 || !xpi) {
    console.error(`\n${dir}: not signed, see the message above.` + (dirs.indexOf(dir) > 0 ? ` Afterwards only the rest: node chrome/sign-firefox.mjs ${dirs.slice(dirs.indexOf(dir)).join(' ')}` : ''));
    process.exit(1);
  }
  copyFileSync(join(art, xpi), join(out, all[dir]));
  console.log(`→ deploy/download/${all[dir]} (${Math.round(statSync(join(out, all[dir])).size / 1024)} KB)`);
}
rmSync(tmp, { recursive: true, force: true });
console.log('\nDone. The signed files are in deploy/download/.');
