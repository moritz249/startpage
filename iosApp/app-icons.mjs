// Draws the app icons (Assets.xcassets): the same stack of cards in the colours of some themes, each in light and dark, and one in
// greys that iOS tints. Needs Playwright: node iosApp/app-icons.mjs
import { createRequire } from 'node:module';
import { mkdirSync, writeFileSync } from 'node:fs';
const { chromium } = createRequire(import.meta.url)('playwright');

const ASSETS = new URL('Mono/Assets.xcassets/', import.meta.url).pathname;
// bg, the three cards from back to front, check mark
const ICONS = {
  AppIcon:       { light: ['#86a8f0', '#b0c6f5', '#cfdcf9', '#ffffff', '#2f5fd0'], dark: ['#10182b', '#24375f', '#3d5a9c', '#86a8f0', '#10182b'] },
  AppIconPapier: { light: ['#f1f1ef', '#d9d9d5', '#b9b9b4', '#0a0a0a', '#fafaf9'], dark: ['#0a0a0a', '#2e2e2c', '#575754', '#fafaf9', '#0a0a0a'] },
  AppIconSignal: { light: ['#ffde17', '#dcbf0e', '#a18b06', '#0d0d0d', '#ffde17'], dark: ['#0d0d0d', '#453c08', '#8d7b0b', '#ffde17', '#0d0d0d'] },
  AppIconFlieder: { light: ['#d3b0e2', '#e0c8ea', '#eee0f3', '#ffffff', '#6d1f3a'], dark: ['#2a0c16', '#54283f', '#8d5f8f', '#d3b0e2', '#2a0c16'] },
  AppIconRevue:  { light: ['#0b3b2a', '#245a45', '#5b8a74', '#f8bdd5', '#0b3b2a'], dark: ['#06180f', '#143527', '#2c6049', '#f8bdd5', '#06180f'] },
  AppIconKoenigsblau: { light: ['#1f3fc4', '#4460d2', '#8599e6', '#ffffff', '#1f3fc4'], dark: ['#070f33', '#152569', '#2a44ad', '#6f8cff', '#070f33'] },
  AppIconDunkelrot: { light: ['#7d1022', '#973446', '#c27f8a', '#ffffff', '#7d1022'], dark: ['#23050b', '#4c0e1a', '#861f32', '#ee6b7f', '#23050b'] },
};
const GREY = ['#000000', '#4a4a4a', '#858585', '#ffffff', '#1c1c1c'];

const svg = ([bg, back, middle, front, check]) => `<svg xmlns="http://www.w3.org/2000/svg" width="100%" height="100%" viewBox="0 0 1024 1024">
  <defs><filter id="s" x="-20%" y="-20%" width="140%" height="150%"><feDropShadow dx="0" dy="22" stdDeviation="26" flood-opacity=".28"/></filter></defs>
  <rect width="1024" height="1024" fill="${bg}"/>
  <rect x="307" y="210" width="410" height="300" rx="80" fill="${back}"/><rect x="262" y="279" width="501" height="300" rx="90" fill="${middle}"/>
  <rect x="205" y="358" width="614" height="456" rx="102" fill="${front}" filter="url(#s)"/>
  <path d="M398 586l80 79 153-153" fill="none" stroke="${check}" stroke-width="64" stroke-linecap="round" stroke-linejoin="round"/></svg>`;

const browser = await chromium.launch(), page = await browser.newPage();
async function png(file, colors, size) {
  await page.setViewportSize({ width: size, height: size });
  await page.setContent(`<style>body{margin:0}svg{display:block}</style>${svg(colors)}`);
  await page.screenshot({ path: file });
}
const info = { author: 'xcode', version: 1 }, dark = [{ appearance: 'luminosity', value: 'dark' }], tinted = [{ appearance: 'luminosity', value: 'tinted' }];
const json = (dir, images) => writeFileSync(dir + 'Contents.json', JSON.stringify({ images, info }, null, 2) + '\n');
for (const [name, colors] of Object.entries(ICONS)) {
  const icon = `${ASSETS}${name}.appiconset/`, preview = `${ASSETS}${name}Preview.imageset/`;
  mkdirSync(icon, { recursive: true }); mkdirSync(preview, { recursive: true });
  if (name !== 'AppIcon') await png(icon + 'icon-1024.png', colors.light, 1024);   // the first one is the web app's, too, and stays as it is
  await png(icon + 'dark.png', colors.dark, 1024);
  await png(icon + 'tinted.png', GREY, 1024);
  const base = { idiom: 'universal', platform: 'ios', size: '1024x1024' };
  json(icon, [{ filename: 'icon-1024.png', ...base }, { appearances: dark, filename: 'dark.png', ...base }, { appearances: tinted, filename: 'tinted.png', ...base }]);
  // iOS doesn't let an app show its icons, so the settings have small pictures of them
  await png(preview + 'light.png', colors.light, 192); await png(preview + 'dark.png', colors.dark, 192);
  json(preview, [{ filename: 'light.png', idiom: 'universal', scale: '3x' }, { appearances: dark, filename: 'dark.png', idiom: 'universal', scale: '3x' }]);
}
await browser.close();
