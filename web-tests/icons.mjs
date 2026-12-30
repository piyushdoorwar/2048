// Draws every icon: node icons.mjs. The idea is "Sun Fog" from Solar Icons, redrawn (see README).
import { writeFile } from 'node:fs/promises';
import { chromium } from 'playwright-core';

const SUN = 'M29 64a27 27 0 1 1 42 0z';
const LINES = 'M10 64h80M27 77h46M87.5 47.0L93.0 47.0M76.5 20.5L80.4 16.6M23.5 20.5L19.6 16.6M12.5 47.0L7.0 47.0'; // the horizon, one line under it, and four rays
const PLUS_TWO = 'M43.78 52.01H38.88V37.69H43.78ZM34.23 47.16V42.54H48.42V47.16ZM51.29 55.04V49.71L56.42 45.46Q57.66 44.42 58.45 43.67Q59.24 42.92 59.63 42.26Q60.02 41.6 60.02 40.87V40.72Q60.02 40.09 59.72 39.62Q59.42 39.15 58.72 38.88Q58.02 38.61 56.81 38.61Q55.28 38.61 53.9 39.04Q52.52 39.47 51.47 39.96L51.98 34.85Q52.71 34.48 53.66 34.18Q54.62 33.87 55.81 33.68Q57 33.49 58.4 33.49Q62.21 33.49 64.16 35.19Q66.1 36.89 66.1 39.91V40.14Q66.1 41.66 65.66 42.86Q65.21 44.05 64.26 45.16Q63.3 46.27 61.76 47.55L59.04 49.83V50.89L56.45 50.03H66.29V55.04Z'; // Anek Latin, as an outline
const body = `<path fill="#DE9A12" d="${SUN}"/><path fill="none" stroke="#F6C945" stroke-width="6" stroke-linecap="round" stroke-linejoin="round" d="${SUN}${LINES}"/><path fill="#14161F" d="${PLUS_TWO}"/>`;
const icon = (scale, round) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><rect width="100" height="100" rx="${round}" fill="#0E3B36"/><g transform="translate(${50 - 50 * scale} ${50 - 48.5 * scale}) scale(${scale})">${body}</g></svg>`;

const browser = await chromium.launch({ channel: 'chrome' });
const page = await browser.newPage();
const web = name => new URL(`../web/icons/${name}`, import.meta.url);
for (const [name, size, svg] of [['192.png', 192, icon(.94, 22)], ['512.png', 512, icon(.94, 22)], ['maskable-512.png', 512, icon(.74, 0)], ['apple-180.png', 180, icon(.9, 0)]]) {
  await page.setViewportSize({ width: size, height: size });
  await page.setContent(`<style>*{margin:0}svg{display:block;width:100vw}</style>${svg}`);
  await page.screenshot({ path: web(name).pathname, omitBackground: true });
}
await writeFile(web('icon.svg'), icon(1.06, 22));
await writeFile(new URL('../store/graphics/icon.svg', import.meta.url), icon(.9, 0).replace('<svg ', '<svg width="512" height="512" '));
await writeFile(new URL('../store/graphics/feature-graphic.svg', import.meta.url), `<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="500" viewBox="0 0 1024 500"><rect width="1024" height="500" fill="#0E3B36"/><g transform="translate(332 70) scale(3.6)">${body}</g></svg>`);
await browser.close();
