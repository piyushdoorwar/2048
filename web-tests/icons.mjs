// Draws the icon and its sizes from the tile art: node icons.mjs. Run after changing the 2048 tile.
import { readFile, writeFile } from 'node:fs/promises';
import { chromium } from 'playwright-core';
import { art } from '../web/tiles.js';

const inner = art(2048).replace(/^<svg[^>]*>|<\/svg>$/g, '');
const LABEL = '<text x="50" y="59.5" text-anchor="middle" font-family="Anek, sans-serif" font-size="29" font-weight="800" letter-spacing="-1" fill="#14161F">2048</text>';
const icon = (scale, round) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><clipPath id="c"><rect width="100" height="100" rx="${round}"/></clipPath></defs><g clip-path="url(#c)"><rect width="100" height="100" fill="#0E3B36"/><g transform="translate(50 50) scale(${scale}) translate(-50 -50)"><svg width="100" height="100">${inner}</svg>${LABEL}</g></g></svg>`;
const browser = await chromium.launch({ channel: 'chrome' });
const page = await browser.newPage();
const font = `@font-face{font-family:Anek;font-weight:100 800;src:url(data:font/woff2;base64,${(await readFile(new URL('../web/fonts/anek-latin.woff2', import.meta.url))).toString('base64')})}`;
for (const [name, size, svg] of [['192', 192, icon(1, 18)], ['512', 512, icon(1, 18)], ['maskable-512', 512, icon(.72, 0)], ['apple-180', 180, icon(1, 0)]]) {
  await page.setViewportSize({ width: size, height: size });
  await page.setContent(`<style>${font}*{margin:0}svg{display:block;width:100vw}</style>${svg}`);
  await page.evaluate(() => document.fonts.load('800 29px Anek', '2048'));
  await page.screenshot({ path: new URL(`../web/icons/${name}.png`, import.meta.url).pathname, omitBackground: true });
}
// Browsers draw a favicon with no web font, and four digits cannot be read at that size, so it has none.
await writeFile(new URL('../web/icons/icon.svg', import.meta.url), icon(1, 18).replace(LABEL, ''));
await browser.close();
