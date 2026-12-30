// The opening (UI-11): 2 and 2 make 4, and so on to 2048, whose sunburst uncovers the board.
import { paint } from './tiles.js';

const page = document.documentElement;
/** Set in index.html before the first paint, so the board is not seen early. */
export const opening = () => page.classList.contains('opening');

const SLIDES = [300, 170, 150, 135, 120, 110, 100, 90, 85, 80];
const SIDES = [[-1, 0], [0, -1], [1, 0], [0, 1]];

async function play(stage) {
  const [burst, still, coming] = stage.children;
  const skip = new AbortController();
  const end = () => { page.classList.remove('opening'); skip.abort(); stage.remove(); };
  // Before the game's own listeners, so that ending it moves nothing.
  for (const how of ['pointerdown', 'keydown']) addEventListener(how, e => { e.stopImmediatePropagation(); e.preventDefault(); end(); }, { capture: true, signal: skip.signal });
  const run = (element, frames, options) => element.animate(frames, { fill: 'both', ...options }).finished;

  let value = 2;
  for (const [k, duration] of SLIDES.entries()) {
    paint(still, value);
    paint(coming, value);
    const [x, y] = SIDES[k % 4];
    const from = `translate(${x * 220}%, ${y * 220}%)`;
    if (k === 0) void run(still, [{ transform: 'translate(220%, 0)' }, { transform: 'none' }], { duration, easing: 'ease-in' });
    await run(coming, [{ transform: from, opacity: .4 }, { transform: 'none', opacity: 1 }], { duration, easing: 'ease-in' });
    if (!opening()) return;
    value *= 2;
    paint(still, value);
    coming.replaceChildren();
    void run(still, [{ transform: 'scale(1)' }, { transform: `scale(${value === 2048 ? 1.3 : 1.12})`, offset: .4 }, { transform: 'scale(1)' }], { duration: value === 2048 ? 420 : 120, easing: 'ease-out' });
  }
  await run(burst, [{ transform: 'scale(0) rotate(-30deg)' }, { transform: 'scale(.42) rotate(0deg)' }], { duration: 600, easing: 'cubic-bezier(.2, 1.2, .4, 1)' });
  if (!opening()) return;
  void run(still, [{ transform: 'scale(1)', opacity: 1 }, { transform: 'scale(2.4)', opacity: 0 }], { duration: 260, easing: 'ease-in' });
  void run(burst, [{ transform: 'scale(.42) rotate(0deg)' }, { transform: 'scale(1.7) rotate(20deg)' }], { duration: 400, easing: 'ease-in' });
  await run(stage, [{ opacity: 1 }, { opacity: 1, offset: .55 }, { opacity: 0 }], { duration: 400 });
  if (opening()) end();
}

const stage = document.getElementById('intro');
if (opening()) {
  try { sessionStorage.setItem('opened', 'yes'); } catch { /* private window */ }
  void play(stage);
} else stage.remove();
