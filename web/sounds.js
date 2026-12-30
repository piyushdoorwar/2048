// Short tones made in the browser (AU-01). There are no sound files.
const MERGES = [440, 494, 554, 622, 698, 784, 880, 988, 1108, 1244, 1397];
const TUNES = {
  undo: [[880, 740, 622], 40, 60, 'sine', 0.3],
  start: [[392, 494, 587], 80, 120, 'triangle', 0.35],
  win: [[523, 659, 784, 1047, 1319], 90, 350, 'sine', 0.35],
  over: [[440, 392, 349, 294, 262], 110, 180, 'triangle', 0.35],
};
let audio = null;
const LOUDNESS = 0.35;

function tone(hertz, wait, length, wave, gain) {
  const from = audio.currentTime + wait / 1000;
  const o = audio.createOscillator();
  const g = audio.createGain();
  o.type = wave;
  o.frequency.value = hertz;
  g.gain.setValueAtTime(0.0001, from);
  g.gain.exponentialRampToValueAtTime(gain * LOUDNESS, from + 0.01);
  g.gain.exponentialRampToValueAtTime(0.0001, from + length / 1000);
  o.connect(g).connect(audio.destination);
  o.start(from);
  o.stop(from + length / 1000 + 0.02);
}

/** Browsers allow sound only after a tap or a key, so this is called from those. */
export function wake() {
  try {
    audio ??= new AudioContext();
    if (audio.state !== 'running') void audio.resume();
  } catch { /* no sound on this device */ }
}

export function playTune(name) {
  if (!audio) return;
  const [notes, step, length, wave, gain] = TUNES[name];
  notes.forEach((hertz, k) => tone(hertz, k * step, length, wave, gain));
}

export function playMove(values) {
  if (!audio) return;
  if (!values.length) return tone(280, 0, 60, 'sine', 0.3);
  values.forEach(value => tone(MERGES[Math.min(Math.log2(value) - 1, MERGES.length - 1)], 0, 130, 'sine', 0.6 / Math.sqrt(values.length)));
  if (values.length > 1) tone([1320, 1480, 1660][Math.min(values.length, 4) - 2], 150, 80, 'triangle', 0.3);
}

export const playRefused = () => audio && tone(180, 0, 110, 'triangle', 0.4);
