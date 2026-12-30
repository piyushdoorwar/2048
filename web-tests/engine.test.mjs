import assert from 'node:assert/strict';
import { test } from 'node:test';
import { describe, hints, isOver, move, newGame, restore, swipe, undo } from '../web/engine.js';

/** A board from rows of numbers, 0 for empty. */
const board = (...rows) => {
  const tiles = rows.flatMap((r, row) => r.map((value, col) => ({ value, row, col }))).filter(t => t.value).map((t, k) => ({ id: k + 1, ...t }));
  return { tiles, score: 0, won: false, nextId: tiles.length + 1, undo: null };
};
const O = [0, 0, 0, 0];
/** The rows after a move, without the new tile. */
const after = (game, way) => {
  const done = move(game, way, () => 0);
  if (!done) return null;
  const rows = [O, O, O, O].map(r => [...r]);
  for (const t of done.game.tiles) if (t !== done.spawned) rows[t.row][t.col] = t.value;
  return rows;
};
const seeded = seed => () => { seed = (seed * 16807) % 2147483647; return seed / 2147483647; };

test('GM-02 a new game has two 2s in different cells and no points', () => {
  for (let seed = 1; seed < 200; seed++) {
    const g = newGame(seeded(seed));
    assert.deepEqual([g.score, g.tiles.map(t => t.value)], [0, [2, 2]]);
    assert.notDeepEqual([g.tiles[0].row, g.tiles[0].col], [g.tiles[1].row, g.tiles[1].col]);
  }
});

test('GM-03 tiles slide to the wall, and each merges once, nearest the wall first', () => {
  for (const [row, want] of [[[2, 2, 2, 2], [4, 4, 0, 0]], [[2, 2, 2, 0], [4, 2, 0, 0]], [[4, 4, 8, 0], [8, 8, 0, 0]], [[0, 2, 0, 2], [4, 0, 0, 0]], [[2, 0, 4, 0], [2, 4, 0, 0]]]) {
    assert.deepEqual(after(board(row, O, O, O), 'left')[0], want);
    const back = r => [...r].reverse();
    assert.deepEqual(after(board(back(row), O, O, O), 'right')[0], back(want));
    const column = r => r.map(v => [v, 0, 0, 0]);
    assert.deepEqual(after(board(...column(row)), 'up'), column(want));
    assert.deepEqual(after(board(...column(back(row))), 'down'), column(back(want)));
  }
});

test('GM-04 a move that changes nothing is not a move', () => {
  assert.equal(move(board([2, 4, 0, 0], O, O, O), 'left', () => 0), null);
  assert.equal(move(board([2, 4, 0, 0], O, O, O), 'up', () => 0), null);
});

test('GM-05 every move adds one tile, a 4 about one time in ten', () => {
  const random = seeded(7);
  let fours = 0;
  for (let k = 0; k < 4000; k++) {
    const done = move(board([0, 2, 0, 0], O, O, O), 'left', random);
    assert.equal(done.game.tiles.length, 2);
    if (done.spawned.value === 4) fours++;
  }
  assert.ok(fours > 320 && fours < 480, `${fours} of 4000`);
});

test('GM-06 merges score the new tile, and the tiles add up over whole games', () => {
  const done = move(board([2, 2, 8, 8], O, O, O), 'left', () => 0);
  assert.deepEqual([done.gained, done.game.score, done.gone.map(t => [t.row, t.col])], [20, 20, [[0, 0], [0, 1]]]);
  for (let seed = 1; seed <= 40; seed++) {
    const random = seeded(seed);
    let g = newGame(random);
    let sum = 4;
    for (;;) {
      const step = ['left', 'down', 'right', 'up'].map(way => move(g, way, random)).find(Boolean);
      if (!step) break;
      g = step.game;
      sum += step.spawned.value;
      assert.equal(g.tiles.reduce((n, t) => n + t.value, 0), sum);
      assert.equal(new Set(g.tiles.map(t => t.row * 4 + t.col)).size, g.tiles.length, 'one tile to a cell');
      assert.equal(new Set(g.tiles.map(t => t.id)).size, g.tiles.length);
      assert.deepEqual(restore(JSON.stringify(g)), g, 'WB-09 saved and restored');
    }
    assert.ok(isOver(g));
  }
});

test('GM-07 2048 is announced once', () => {
  const first = move(board([1024, 1024, 0, 0], O, O, O), 'left', () => 0);
  assert.equal(first.reached, true);
  const again = move({ ...board([1024, 1024, 0, 0], O, O, O), won: true }, 'left', () => 0);
  assert.equal(again.reached, false);
});

test('GM-08 the game is over when the board is full and nothing matches', () => {
  assert.ok(isOver(board([2, 4, 2, 4], [4, 2, 4, 2], [2, 4, 2, 4], [4, 2, 4, 2])));
  assert.ok(!isOver(board([2, 4, 2, 4], [4, 2, 4, 2], [2, 4, 2, 4], [4, 2, 4, 4])));
  assert.ok(!isOver(board([2, 4, 2, 4], [4, 2, 4, 2], [2, 4, 2, 4], [4, 2, 4, 0])));
});

test('GM-09 undo goes back one move and no further', () => {
  const g = board([2, 2, 0, 0], O, O, O);
  const { game } = move(g, 'left', () => 0);
  const back = undo(game);
  assert.deepEqual([back.tiles, back.score], [g.tiles, 0]);
  assert.equal(undo(back), null);
  assert.ok(move(back, 'left', () => .5).game.tiles.every((t, k, all) => all.findIndex(x => x.id === t.id) === k), 'ids stay unique afterwards');
});

test('GM-11 hints point at a matching neighbour', () => {
  assert.deepEqual([...hints(board([2, 2, 4, 0], O, O, [0, 0, 4, 0]))], [[1, 'right'], [2, 'left']]);
});

test('IN-01 a drag counts from 24 pixels, along its longer side', () => {
  assert.deepEqual([[23, 0], [24, 3], [-30, 29], [5, 40], [0, -25]].map(([x, y]) => swipe(x, y)), [null, 'right', 'left', 'down', 'up']);
});

test('A11Y-01 the board in words', () => {
  assert.equal(describe(board([2, 0, 0, 4], O, O, O)).slice(0, 48), 'Score 0. Row 1: 2, empty, empty, 4. Row 2: empty');
});

test('WB-09 broken saved data is not used', () => {
  const good = newGame(seeded(3));
  for (const bad of [null, '', '{', '[]', '{}', JSON.stringify({ ...good, score: -1 }), JSON.stringify({ ...good, nextId: 1 }), JSON.stringify({ ...good, tiles: [...good.tiles, good.tiles[0]] }), JSON.stringify({ ...good, tiles: [{ id: 1, value: 3, row: 0, col: 0 }] }), JSON.stringify({ ...good, undo: 5 })]) assert.equal(restore(bad), null, String(bad));
});
