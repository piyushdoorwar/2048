// The rules (GM-01 to GM-12), with no browser code. Randomness comes from outside, so tests can control it.

export const SIZE = 4;
export const WIN = 2048;
export const DIRECTIONS = { left: [0, -1], right: [0, 1], up: [-1, 0], down: [1, 0] };

/** @typedef {{ id: number, value: number, row: number, col: number }} Tile */
/** @typedef {{ tiles: Tile[], score: number, won: boolean, nextId: number, undo: { tiles: Tile[], score: number } | null }} Game */

const at = (tiles, row, col) => tiles.find(t => t.row === row && t.col === col);

/** @returns {Game} */
export function newGame(random) {
  const game = { tiles: [], score: 0, won: false, nextId: 1, undo: null };
  spawn(game, random, 2);
  spawn(game, random, 2);
  return game;
}

/** GM-05: a new tile in a random empty cell. */
function spawn(game, random, value = random() < 0.9 ? 2 : 4) {
  const empty = [];
  for (let row = 0; row < SIZE; row++) for (let col = 0; col < SIZE; col++) if (!at(game.tiles, row, col)) empty.push({ row, col });
  if (!empty.length) return null;
  const tile = { id: game.nextId++, value, ...empty[Math.floor(random() * empty.length)] };
  game.tiles.push(tile);
  return tile;
}

/**
 * GM-03 to GM-09. `merged` are the tiles that doubled, and `gone` the ones that slid into them.
 * Returns null when nothing can move that way (GM-04).
 */
export function move(game, direction, random) {
  const [dRow, dCol] = DIRECTIONS[direction];
  const tiles = [];
  const merged = [];
  const gone = [];
  let gained = 0;
  for (let line = 0; line < SIZE; line++) {
    let place = 0; // counted from the wall the move points at
    let last = null;
    for (let k = 0; k < SIZE; k++) {
      const cell = n => (dCol ? { row: line, col: dCol < 0 ? n : SIZE - 1 - n } : { row: dRow < 0 ? n : SIZE - 1 - n, col: line });
      const tile = at(game.tiles, cell(k).row, cell(k).col);
      if (!tile) continue;
      if (last && last.value === tile.value) {
        last.value *= 2;
        gained += last.value;
        merged.push(last);
        gone.push({ ...tile, row: last.row, col: last.col });
        last = null; // one merge for each tile
      } else {
        last = { ...tile, ...cell(place++) };
        tiles.push(last);
      }
    }
  }
  const same = !gone.length && tiles.every(t => at(game.tiles, t.row, t.col)?.id === t.id);
  if (same) return null;

  const reached = !game.won && tiles.some(t => t.value >= WIN);
  const next = { tiles, score: game.score + gained, won: game.won || reached, nextId: game.nextId, undo: { tiles: game.tiles, score: game.score } };
  const spawned = spawn(next, random);
  return { game: next, gained, merged, gone, spawned, reached, over: isOver(next) };
}

export function isOver({ tiles }) {
  return tiles.length === SIZE * SIZE && !tiles.some(t => at(tiles, t.row, t.col + 1)?.value === t.value || at(tiles, t.row + 1, t.col)?.value === t.value);
}

/** GM-09: one step back, or null. */
export const undo = game => game.undo && { ...game, ...game.undo, undo: null };

/** GM-11: the tiles that could merge, each with the way to its partner. */
export function hints({ tiles }) {
  const out = new Map();
  for (const t of tiles) {
    const way = Object.entries(DIRECTIONS).find(([, [r, c]]) => at(tiles, t.row + r, t.col + c)?.value === t.value);
    if (way) out.set(t.id, way[0]);
  }
  return out;
}

/** IN-01: which way a drag points, or null while it is too short. */
export function swipe(dx, dy, least = 24) {
  if (Math.max(Math.abs(dx), Math.abs(dy)) < least) return null;
  return Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'right' : 'left') : dy > 0 ? 'down' : 'up';
}

/** A11Y-01 */
export function describe(game) {
  const rows = Array.from({ length: SIZE }, (_, row) =>
    `Row ${row + 1}: ${Array.from({ length: SIZE }, (_, col) => at(game.tiles, row, col)?.value ?? 'empty').join(', ')}`);
  return `Score ${game.score}. ${rows.join('. ')}.`;
}

/** WB-09: a saved game, or null if it cannot be trusted. */
export function restore(text) {
  let g;
  try { g = JSON.parse(text); } catch { return null; }
  const whole = n => Number.isSafeInteger(n) && n >= 0;
  const board = tiles => Array.isArray(tiles) && tiles.length > 0
    && tiles.every(t => t && whole(t.id) && whole(t.value) && t.value >= 2 && Number.isInteger(Math.log2(t.value)) && whole(t.row) && t.row < SIZE && whole(t.col) && t.col < SIZE)
    && new Set(tiles.map(t => t.row * SIZE + t.col)).size === tiles.length && new Set(tiles.map(t => t.id)).size === tiles.length;
  if (!g || !board(g.tiles) || !whole(g.score) || typeof g.won !== 'boolean' || !whole(g.nextId) || g.tiles.some(t => t.id >= g.nextId)) return null;
  if (g.undo !== null && !(g.undo && board(g.undo.tiles) && whole(g.undo.score))) return null;
  return { tiles: g.tiles, score: g.score, won: g.won, nextId: g.nextId, undo: g.undo };
}
