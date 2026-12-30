// The real page in Chrome. SHOTS=folder saves pictures.
import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { join } from 'node:path';
import { chromium } from 'playwright-core';
import { serve } from './serve.mjs';

let browser, site, version = 'one';
const faults = [];
before(async () => {
  browser = await chromium.launch({ channel: 'chrome' });
  site = await serve(0, (path, body) => (path === '/sw.js' ? String(body).replace("'development'", `'${version}'`) : body));
});
after(async () => { await browser.close(); site.server.closeAllConnections(); site.server.close(); assert.deepEqual(faults, []); });

const saved = (rows, more) => {
  const tiles = rows.flatMap((r, row) => r.map((value, col) => ({ value, row, col }))).filter(t => t.value).map((t, k) => ({ id: k + 1, ...t }));
  return { tiles, score: 0, won: false, nextId: 100, undo: null, ...more };
};
const O = [0, 0, 0, 0];
async function open(game, { width = 390, height = 844, touch = true, calm = false, intro = false } = {}) {
  const context = await browser.newContext({ viewport: { width, height }, hasTouch: touch, isMobile: touch, reducedMotion: calm ? 'reduce' : 'no-preference' });
  await context.route('https://static.cloudflareinsights.com/**', route => route.abort());
  if (!intro) await context.addInitScript(() => sessionStorage.setItem('opened', 'yes'));
  if (game) await context.addInitScript(g => { if (!localStorage.getItem('game')) localStorage.setItem('game', g); }, typeof game === 'string' ? game : JSON.stringify(game));
  if (game) await context.addInitScript(() => { Math.random = () => .999; }); // new tiles are a 4 in the last free cell
  const page = await context.newPage();
  page.on('pageerror', e => faults.push(e.message));
  await page.goto(site.home);
  await page.locator('.tile').first().waitFor();
  return page;
}
const shot = async (page, name) => { if (process.env.SHOTS) await page.screenshot({ path: join(process.env.SHOTS, `${name}.png`) }); };
/** What is on the board once everything has settled. */
const rows = async page => {
  await page.waitForTimeout(250);
  return page.locator('.tile').evaluateAll(all => {
    const out = [0, 1, 2, 3].map(() => [0, 0, 0, 0]);
    for (const t of all) out[t.style.getPropertyValue('--row')][t.style.getPropertyValue('--col')] = Number(t.querySelector('b').textContent);
    return out;
  });
};
async function drag(page, dx, dy, lift = true) {
  const cdp = await page.context().newCDPSession(page);
  const touch = (type, x, y) => cdp.send('Input.dispatchTouchEvent', { type, touchPoints: type === 'touchEnd' ? [] : [{ x, y }] });
  await touch('touchStart', 200, 700);
  for (let k = 1; k <= 4; k++) await touch('touchMove', 200 + (dx * k) / 4, 700 + (dy * k) / 4);
  if (lift) await touch('touchEnd');
}

const RICH = saved([[2, 4, 8, 16], [32, 64, 128, 256], [512, 1024, 2048, 4096], [2, 8, 0, 0]], { score: 123456, won: true });
for (const [name, width, height, touch] of [['smallest', 320, 568, true], ['phone', 390, 844, true], ['phone-sideways', 667, 375, true], ['small-sideways', 568, 320, true], ['tablet', 768, 1024, true], ['tablet-sideways', 1024, 768, true], ['laptop', 1280, 720, false], ['monitor', 1920, 1080, false], ['narrow-window', 500, 900, false]]) {
  test(`WB-02 everything is in view on ${name}, ${width} by ${height}`, async () => {
    const page = await open(RICH, { width, height, touch });
    await page.evaluate(() => document.fonts.ready);
    const board = await page.locator('#board').boundingBox();
    assert.ok(Math.abs(board.width - board.height) < 1, 'the board is square');
    assert.ok(board.width >= Math.min(width, height) * .55, `the board is only ${board.width}`);
    for (const part of ['h1', '.scores', '#board', '#undo', '#new', '#sound', '#help']) {
      const b = await page.locator(part).boundingBox();
      assert.ok(b.x >= 0 && b.y >= 0 && b.x + b.width <= width + .5 && b.y + b.height <= height + .5, `${part} is cut off: ${JSON.stringify(b)}`);
    }
    const [title, scores] = [await page.locator('h1').boundingBox(), await page.locator('.scores').boundingBox()];
    const range = await page.locator('h1').evaluate(e => { const r = document.createRange(); r.selectNodeContents(e); return r.getBoundingClientRect().right; });
    assert.ok(range <= scores.x || title.y + title.height <= scores.y, 'the name and the scores do not touch');
    for (const button of await page.locator('.controls button').all()) { const b = await button.boundingBox(); assert.ok(b.width >= 48 && b.height >= 48); }
    assert.deepEqual(await page.locator('dd').evaluateAll(all => all.filter(d => { const r = document.createRange(); r.selectNodeContents(d); return r.getBoundingClientRect().width > d.parentElement.clientWidth - 6; }).map(d => d.id)), [], 'a six-digit score fits');
    // The number fits on its tile.
    assert.deepEqual(await page.locator('.tile b').evaluateAll(all => all.filter(b => b.scrollWidth > b.closest('.face').clientWidth * .82).map(b => b.textContent)), []);
    await shot(page, name);
    await page.context().close();
  });
}

test('GM-03, WB-04 keys move the tiles, and quick moves all count', async () => {
  const page = await open(saved([[2, 2, 4, 8], O, O, O]), { touch: false });
  await page.keyboard.press('ArrowLeft'); // 4 4 8
  await page.keyboard.press('KeyA'); // 8 8
  await page.keyboard.press('ArrowLeft'); // 16, and the two new 4s make 8
  const board = await rows(page);
  assert.equal(board[0][0], 16);
  assert.equal(await page.locator('#score').textContent(), '36');
  assert.equal(await page.locator('#best').textContent(), '36');
  assert.equal(await page.locator('.tile').count(), JSON.parse(await page.evaluate(() => localStorage.getItem('game'))).tiles.length, 'nothing is left behind');
  await page.context().close();
});

test('UI-11 the opening counts up to 2048, uncovers the board, and plays once', async () => {
  const page = await open(saved([[2, 2, 0, 0], O, O, O]), { intro: true });
  await page.waitForFunction(() => document.querySelector('#intro b')?.textContent === '2048', null, { polling: 10 });
  const tile = await page.locator('#intro .face').first().boundingBox();
  assert.ok(Math.abs(tile.x + tile.width / 2 - 195) < 1 && Math.abs(tile.y + tile.height / 2 - 422) < 1, 'in the middle');
  await page.waitForTimeout(450);
  await shot(page, 'opening');
  await page.locator('#intro').waitFor({ state: 'detached', timeout: 3000 });
  assert.deepEqual((await rows(page))[0], [2, 2, 0, 0]);
  await page.reload();
  assert.equal(await page.locator('#intro').count(), 0, 'not again after a reload');
  await page.context().close();

  for (const how of ['tap', 'key']) {
    const other = await open(saved([[2, 2, 0, 0], O, O, O]), { intro: true, touch: how === 'tap' });
    await other.locator('#intro').waitFor();
    if (how === 'tap') await drag(other, -150, 0); else await other.keyboard.press('ArrowLeft');
    assert.equal(await other.locator('#intro').count(), 0, `a ${how} ends it`);
    assert.deepEqual((await rows(other))[0], [2, 2, 0, 0], 'and moves nothing');
    if (how === 'tap') await drag(other, -150, 0); else await other.keyboard.press('ArrowLeft');
    assert.equal((await rows(other))[0][0], 4, 'the next one plays');
    await other.context().close();
  }

  const calm = await open(saved([[2, 2, 0, 0], O, O, O]), { intro: true, calm: true });
  assert.equal(await calm.locator('#intro').count(), 0, 'no opening with reduced motion');
  await calm.context().close();
});

test('GM-04 a move that cannot be made shows, and changes nothing', async () => {
  for (const calm of [false, true]) {
    const page = await open(saved([[2, 4, 0, 0], O, O, O], { score: 12 }), { touch: false, calm });
    await page.keyboard.press('ArrowLeft');
    const moving = await page.evaluate(() => document.getAnimations().map(a => a.effect.target.className));
    assert.deepEqual(moving, calm ? ['board'] : ['face', 'face']);
    assert.deepEqual((await rows(page))[0], [2, 4, 0, 0]);
    assert.equal(await page.locator('.tile').count(), 2);
    assert.ok(await page.locator('#undo').isDisabled());
    assert.equal(await page.evaluate(() => document.getAnimations().length), 0, 'and it is over quickly');
    await page.context().close();
  }
});

test('WB-05 a swipe counts before the finger lifts, once, and the page stays put', async () => {
  const page = await open(saved([[0, 0, 2, 0], O, O, O]));
  await drag(page, -120, 6, false);
  assert.equal((await rows(page))[0][0], 2);
  assert.equal(await page.locator('.tile').count(), 2, 'one swipe, one move');
  await drag(page, 0, 160);
  assert.equal((await rows(page))[3][0], 2);
  assert.equal(await page.evaluate(() => scrollY), 0);
  await page.context().close();
});

test('WB-06, WB-07, WB-09 undo, new game, and coming back later', async () => {
  const page = await open(saved([[2, 2, 0, 0], O, O, O]));
  assert.ok(await page.locator('#undo').isDisabled());
  await drag(page, -120, 0);
  assert.equal(await page.locator('#score').textContent(), '4');
  await page.reload();
  assert.equal(await page.locator('#score').textContent(), '4', 'the game is still there');
  await page.locator('#undo').tap();
  assert.deepEqual((await rows(page))[0], [2, 2, 0, 0]);
  assert.deepEqual([await page.locator('#score').textContent(), await page.locator('#best').textContent()], ['0', '4']);
  await page.locator('#new').tap();
  assert.equal(await page.locator('dialog[open]').count(), 0, 'nothing to lose, so no question');
  await page.context().close();

  const other = await open(saved([[2, 2, 0, 0], O, O, O], { score: 40 }));
  await other.locator('#new').tap();
  await other.getByText('You will lose this game.').waitFor();
  await other.keyboard.press('ArrowLeft');
  await other.getByRole('button', { name: 'Keep playing' }).tap();
  assert.equal(await other.locator('#score').textContent(), '40', 'keys do nothing behind a question');
  await other.locator('#new').tap();
  await other.locator('#end').getByRole('button', { name: 'New game' }).tap();
  assert.equal(await other.locator('#score').textContent(), '0');
  assert.equal(await other.locator('.tile').count(), 2);
  await other.context().close();

  const broken = await open('{"tiles":7}');
  assert.equal(await broken.locator('.tile').count(), 2, 'broken data starts a new game');
  await broken.context().close();
});

test('GM-07, GM-08 winning and losing', async () => {
  const page = await open(saved([[1024, 1024, 0, 0], O, O, O]));
  await drag(page, -120, 0);
  await page.getByRole('heading', { name: 'You made 2048!' }).waitFor();
  await shot(page, 'win');
  await page.getByRole('button', { name: 'Keep going' }).tap();
  await page.locator('dialog[open]').waitFor({ state: 'detached' });
  await drag(page, 0, 160);
  assert.equal(await page.locator('dialog[open]').count(), 0);
  await page.context().close();

  // One gap, and whatever comes there matches nothing.
  const last = await open(saved([[16, 32, 64, 128], [32, 64, 128, 256], [64, 128, 256, 512], [0, 256, 512, 1024]], { score: 900 }));
  await drag(last, -120, 0);
  await last.getByRole('heading', { name: 'Game over' }).waitFor();
  await last.waitForTimeout(1000);
  assert.deepEqual(await last.locator('#end > *').evaluateAll(all => all.map(x => x.textContent.trim() || x.className)), ['Game over', 'over', 'No more moves', 'New game', 'Look at the board']);
  assert.deepEqual(await last.locator('.awake, .out').evaluateAll(all => all.map(x => getComputedStyle(x).opacity)), ['0', '1'], 'the sun is out');
  await shot(last, 'over');
  await last.getByRole('button', { name: 'Look at the board' }).tap();
  await last.locator('#undo').tap();
  assert.equal((await rows(last))[3][0], 0, 'undo works after the end');
  await last.context().close();
});

test('WB-08, WB-12 sound is remembered, and the board is told in words', async () => {
  const page = await open(saved([[2, 2, 0, 0], O, O, O]));
  assert.match(await page.locator('#said').textContent(), /^Score 0\. Row 1: 2, 2, empty, empty\./);
  const sound = page.getByRole('button', { name: 'Sound' });
  await sound.tap();
  await page.reload();
  assert.equal(await sound.getAttribute('aria-pressed'), 'false');
  assert.deepEqual(await page.getByRole('button').evaluateAll(all => all.map(b => b.textContent.trim())), ['Undo', 'New game', 'Sound', 'Help']);
  await page.getByRole('button', { name: 'Help' }).tap();
  await page.getByRole('heading', { name: 'How to play' }).waitFor();
  await page.waitForTimeout(300);
  await shot(page, 'help');
  await page.context().close();
});

test('WB-04 with reduced motion nothing moves', async () => {
  const page = await open(saved([[2, 2, 0, 0], O, O, O]), { touch: false, calm: true });
  await page.keyboard.press('ArrowLeft');
  assert.equal(await page.locator('.tile b').first().textContent(), '4', 'at once');
  assert.equal(await page.evaluate(() => document.getAnimations().length), 0);
  await page.context().close();
});

test('WB-11 it opens with no connection, and a new version replaces the old one whole', async () => {
  const page = await open(null);
  await page.evaluate(() => navigator.serviceWorker.ready);
  await page.waitForFunction(async () => (await caches.keys()).includes('2048-one'));
  await page.context().setOffline(true);
  await page.goto(`${site.home}?from=home`);
  await page.locator('.tile').first().waitFor();
  assert.ok(await page.evaluate(async () => { await document.fonts.ready; return document.fonts.check('800 20px Anek') && getComputedStyle(document.querySelector('.board')).display === 'grid'; }));
  const missing = await page.evaluate(async () => {
    const store = await caches.open('2048-one');
    const used = performance.getEntriesByType('resource').map(r => r.name).filter(n => n.startsWith(location.origin));
    const kept = await Promise.all(used.map(async n => [n, !!await store.match(n)]));
    return kept.filter(([, k]) => !k).map(([n]) => n);
  });
  assert.deepEqual(missing, [], 'every file the page uses is stored');
  await page.context().setOffline(false);
  version = 'two';
  await page.evaluate(async () => { await (await navigator.serviceWorker.ready).update(); });
  await page.waitForFunction(async () => (await caches.keys()).includes('2048-two'));
  const context = page.context();
  await page.close(); // the new version waits until the game is closed
  const again = await context.newPage();
  await again.goto(site.home);
  await again.waitForFunction(async () => (await caches.keys()).join() === '2048-two');
  await context.close();
});
