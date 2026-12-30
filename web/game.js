// The screen: draws the game, listens to fingers and keys, and remembers.
import { describe, DIRECTIONS, hints, move, newGame, restore, SIZE, swipe, undo } from './engine.js';
import { art, kind, sun } from './tiles.js';
import { playMove, playRefused, playTune, wake } from './sounds.js';

const $ = id => document.getElementById(id);
const store = {
  get(key) { try { return localStorage.getItem(key); } catch { return null; } },
  set(key, value) { try { localStorage.setItem(key, value); } catch { /* private window: play on without saving */ } },
};
const calm = matchMedia('(prefers-reduced-motion: reduce)');
const SLIDE = 110;
const IDLE = 4000;

const board = $('board');
for (let k = 0; k < SIZE * SIZE; k++) board.append(Object.assign(document.createElement('div'), { className: 'cell' }));

let game = restore(store.get('game'));
let best = Math.max(Number(store.get('best')) || 0, game?.score ?? 0);
let sound = store.get('sound') !== 'off';

// ---------- drawing ----------

const shown = new Map(); // tile id -> its element
let unfinished = null; // what is left to do when the tiles have finished sliding

const FIT = [0, .115, .11, .086, .063, .052, .045]; // the number's size by its digits, as a part of the board
function paint(face, value) {
  face.innerHTML = `${art(value)}<b>${value}</b>`;
  face.lastChild.style.cssText = `color:${kind(value)[2]};--fit:${FIT[Math.min(String(value).length, FIT.length - 1)]}`;
}

function put(element, { row, col }) {
  element.style.setProperty('--row', row);
  element.style.setProperty('--col', col);
}

function add(tile, isNew) {
  const element = document.createElement('div');
  element.className = isNew ? 'tile new' : 'tile';
  element.dataset.value = tile.value;
  const face = document.createElement('div');
  face.className = 'face';
  paint(face, tile.value);
  element.append(face);
  put(element, tile);
  board.append(element);
  shown.set(tile.id, element);
}

function finish() {
  if (!unfinished) return;
  clearTimeout(unfinished.timer);
  unfinished.work();
  unfinished = null;
}

/** Everything at once, for a new, restored or undone game. */
function redraw(isNew) {
  finish();
  for (const element of shown.values()) element.remove();
  shown.clear();
  for (const tile of game.tiles) add(tile, isNew);
  numbers();
}

function numbers(gained = 0) {
  best = Math.max(best, game.score);
  $('score').textContent = game.score;
  $('best').textContent = best;
  $('undo').disabled = !game.undo;
  if (gained && !calm.matches) {
    const gain = Object.assign(document.createElement('span'), { className: 'gain', textContent: `+${gained}`, ariaHidden: 'true' });
    gain.addEventListener('animationend', () => gain.remove());
    $('score').parentElement.append(gain);
  }
  $('said').textContent = describe(game);
}

function save() {
  store.set('game', JSON.stringify(game));
  store.set('best', best);
}

// ---------- playing ----------

function go(direction) {
  if (document.querySelector('dialog[open]')) return;
  rest();
  const done = move(game, direction, Math.random);
  if (!done) { refuse(direction); return; }
  finish(); // WB-04: a quick next move does not wait for the last one to land
  game = done.game;
  for (const tile of game.tiles) if (tile !== done.spawned) put(shown.get(tile.id), tile);
  for (const tile of done.gone) { const element = shown.get(tile.id); element.classList.add('gone'); put(element, tile); }
  const work = () => {
    for (const { id } of done.gone) { shown.get(id).remove(); shown.delete(id); }
    for (const { id, value } of done.merged) {
      const element = shown.get(id);
      element.dataset.value = value;
      paint(element.firstChild, value);
      element.classList.remove('new', 'pop');
      void element.offsetWidth; // so that the same movement can start again
      element.classList.add('pop');
    }
    if (done.spawned) add(done.spawned, true);
  };
  if (calm.matches) work();
  else unfinished = { work, timer: setTimeout(finish, SLIDE) };
  numbers(done.gained);
  save();
  if (sound) playMove(done.merged.map(t => t.value));
  if (done.merged.length) navigator.vibrate?.(12);
  if (done.reached || done.over) setTimeout(() => ended(done.reached && !done.over), calm.matches ? 0 : 500);
}

/** GM-04: nothing can move that way, and it shows. */
function refuse(direction) {
  if (sound) playRefused();
  if (calm.matches) { board.animate([{ boxShadow: '0 0 0 4px #F6C945' }, { boxShadow: '0 0 0 4px #F6C945' }], { duration: 250 }); return; }
  const [row, col] = DIRECTIONS[direction];
  for (const face of board.querySelectorAll('.face')) {
    face.animate([{ transform: 'none' }, { transform: `translate(${col * 9}%, ${row * 9}%)`, offset: .35 }, { transform: 'none' }], { duration: 200, easing: 'ease-out' });
  }
}

function start() {
  game = newGame(Math.random);
  redraw(true);
  save();
  rest();
}

function ended(won) {
  if (sound) playTune(won ? 'win' : 'over');
  if (won) ask('You made 2048!', '', 'won', 'Keep going', () => {}, 'New game', begin);
  else ask('Game over', 'No more moves', 'over', 'New game', begin, 'Look at the board', () => {});
}
const begin = () => { if (sound) playTune('start'); start(); };

/** `mood` shows the sun, happy or not (UI-09). */
function ask(title, text, mood, yes, onYes, no, onNo) {
  $('end-title').textContent = title;
  $('end-text').textContent = text;
  $('end-text').hidden = !text;
  $('end-sun').className = mood;
  $('end-sun').innerHTML = mood && sun();
  $('end-go').textContent = yes;
  $('end-other').textContent = no;
  $('end-go').onclick = () => { $('end').close(); onYes(); };
  $('end-other').onclick = () => { $('end').close(); onNo(); };
  $('end').showModal();
}

// ---------- a nudge for someone who is stuck (GM-11) ----------

let idle;
function rest() {
  clearTimeout(idle);
  for (const element of board.querySelectorAll('.hint')) element.classList.remove('hint');
  idle = setTimeout(() => {
    if (document.querySelector('dialog[open]')) return;
    for (const [id, way] of hints(game)) {
      const element = shown.get(id);
      const [row, col] = DIRECTIONS[way];
      element.style.setProperty('--to-row', row);
      element.style.setProperty('--to-col', col);
      element.classList.remove('new', 'pop');
      element.classList.add('hint');
    }
  }, IDLE);
}

// ---------- fingers, keys and buttons ----------

let from = null;
addEventListener('pointerdown', e => {
  if (sound) wake();
  from = e.isPrimary && !e.target.closest('button, dialog') ? { x: e.clientX, y: e.clientY } : null;
});
addEventListener('pointermove', e => {
  const way = from && e.isPrimary && swipe(e.clientX - from.x, e.clientY - from.y);
  if (!way) return;
  from = null; // one move for each swipe
  go(way);
});
for (const over of ['pointerup', 'pointercancel']) addEventListener(over, () => { from = null; });

const KEYS = { ArrowLeft: 'left', ArrowRight: 'right', ArrowUp: 'up', ArrowDown: 'down', KeyA: 'left', KeyD: 'right', KeyW: 'up', KeyS: 'down' };
addEventListener('keydown', e => {
  const way = KEYS[e.code];
  if (!way || e.ctrlKey || e.metaKey || e.altKey || document.querySelector('dialog[open]')) return;
  e.preventDefault();
  if (sound) wake();
  go(way);
});

$('undo').onclick = () => {
  game = undo(game);
  if (sound) playTune('undo');
  redraw(false);
  save();
  rest();
};
$('new').onclick = () => (game.score ? ask('Start again?', 'You will lose this game.', '', 'New game', begin, 'Keep playing', () => {}) : begin());
const showSound = () => $('sound').setAttribute('aria-pressed', sound);
$('sound').onclick = () => {
  sound = !sound;
  store.set('sound', sound ? 'on' : 'off');
  showSound();
  if (sound) { wake(); playMove([8]); }
};
$('help').onclick = () => $('rules').showModal();
$('rules-close').onclick = () => $('rules').close();
for (const element of document.querySelectorAll('[data-art]')) {
  const face = Object.assign(document.createElement('div'), { className: 'face' });
  paint(face, Number(element.dataset.art));
  element.append(face);
}

// ---------- installing (WB-10) and playing offline (WB-11) ----------

let offer = null;
addEventListener('beforeinstallprompt', e => { e.preventDefault(); offer = e; $('install').hidden = false; });
addEventListener('appinstalled', () => { $('install').hidden = true; });
$('install').onclick = () => { void offer.prompt(); $('install').hidden = true; };
const apple = /iPhone|iPad/.test(navigator.userAgent) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1);
$('install-iphone').hidden = !apple || matchMedia('(display-mode: standalone)').matches;
if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});

// ---------- begin ----------

showSound();
if (game) { redraw(false); rest(); } else start();
