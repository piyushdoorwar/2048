// The patterned tiles (WB-01). Every one is drawn here from a few shapes; there are no picture files.

const corners = draw => [[0, 0], [100, 0], [100, 100], [0, 100]].map(([x, y]) => draw(x, y)).join('');
const turns = (n, draw, from = 0) => Array.from({ length: n }, (_, k) => `<g transform="rotate(${from + (k * 360) / n} 50 50)">${draw}</g>`).join('');
const circle = (x, y, r, fill) => `<circle cx="${x}" cy="${y}" r="${r}" fill="${fill}"/>`;
const ring = (x, y, r, w, colour) => `<circle cx="${x}" cy="${y}" r="${r}" fill="none" stroke="${colour}" stroke-width="${w}"/>`;
const petal = (reach, width, fill) => `<path d="M50 50Q${50 - width} ${50 - reach / 2} 50 ${50 - reach}Q${50 + width} ${50 - reach / 2} 50 50Z" fill="${fill}"/>`;
const star = (points, outer, inner, fill) => `<polygon fill="${fill}" points="${Array.from({ length: points * 2 }, (_, k) => {
  const r = k % 2 ? inner : outer;
  const a = (Math.PI * k) / points - Math.PI / 2;
  return `${(50 + r * Math.cos(a)).toFixed(1)},${(50 + r * Math.sin(a)).toFixed(1)}`;
}).join(' ')}"/>`;

/** base, pattern, number, and what is drawn between them */
const KINDS = {
  2: ['#EAF1EC', '#C3D9CD', '#163B36', c => corners((x, y) => circle(x, y, 22, c))],
  4: ['#CBE5D8', '#8CC4AA', '#163B36', c => corners((x, y) => ring(x, y, 27, 9, c) + circle(x, y, 11, c))],
  8: ['#F6C945', '#DE9A12', '#33240A', c => corners((x, y) => `<path d="M${x} ${y}h${x ? -36 : 36}L${x} ${y ? 64 : 36}Z" fill="${c}"/>`)],
  16: ['#F28C38', '#C75A14', '#2B1406', c => [[50, 0], [100, 50], [50, 100], [0, 50]].map(([x, y]) => circle(x, y, 15, c)).join('') + corners((x, y) => circle(x, y, 15, c))],
  32: ['#DC4B34', '#9E2418', '#FFFFFF', c => turns(4, petal(72, 17, c), 45)],
  64: ['#A81F31', '#F28C38', '#FFFFFF', c => turns(4, petal(72, 11, c), 45) + corners((x, y) => ring(x, y, 20, 5, c))],
  128: ['#2C74DB', '#134394', '#FFFFFF', c => star(8, 58, 40, c)],
  256: ['#1B3C9C', '#79B4FF', '#FFFFFF', c => ring(50, 50, 45, 3, c) + corners((x, y) => circle(x, y, 17, c)) + turns(8, circle(50, 5, 3.4, c))],
  512: ['#5D2B87', '#E6A0E8', '#FFFFFF', c => turns(8, `<path d="M50 -1L55.5 7 50 13 44.5 7Z" fill="${c}"/>`) + corners((x, y) => circle(x, y, 13, c))],
  1024: ['#14161F', '#F6C945', '#F6C945', c => star(12, 52, 42, c) + corners((x, y) => ring(x, y, 13, 4, c))],
  2048: ['#F6C945', '#14161F', '#14161F', c => star(16, 56, 43, '#DC4B34') + corners((x, y) => circle(x, y, 17, c) + circle(x, y, 9, '#F6C945'))],
};
const BEYOND = ['#FFFFFF', '#DC4B34', '#14161F', c => star(16, 56, 43, c) + corners((x, y) => circle(x, y, 19, '#1B3C9C') + circle(x, y, 10, '#F6C945'))];

export const kind = value => KINDS[value] ?? BEYOND;

const FIT = [0, .115, .11, .086, .063, .052, .045]; // the number's size by its digits, as a part of --size
/** Draws the tile and its number into an element with the class `face`. */
export function paint(face, value) {
  face.innerHTML = `${art(value)}<b>${value}</b>`;
  face.lastChild.style.cssText = `color:${kind(value)[2]};--fit:${FIT[Math.min(String(value).length, FIT.length - 1)]}`;
}

/** UI-09: the sun with a face. Both moods are drawn, and the styles show the right one. */
export function sun() {
  return `<svg class="sun" viewBox="0 0 100 100" aria-hidden="true"><g class="rays">${star(12, 49, 38, 'currentColor')}</g><circle class="face" cx="50" cy="50" r="35"/>
<g class="awake"><path d="M40 36v13M60 36v13M36 59q14 15 28 0"/></g><g class="out"><path d="m34 37 11 11m0-11L34 48M55 37l11 11m0-11L55 48M39 65q11-9 22 0"/></g></svg>`;
}

/** The tile as a drawing, without its number. The middle is kept plain so the number is easy to read. */
export function art(value) {
  const [base, pattern, , draw] = kind(value);
  return `<svg viewBox="0 0 100 100" aria-hidden="true"><rect width="100" height="100" fill="${base}"/>${draw(pattern)}${circle(50, 50, 37, base)}</svg>`;
}
