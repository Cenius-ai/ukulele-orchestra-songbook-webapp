/**
 * The one source of ukulele shapes. Frets are listed low string first:
 * GCEA → [G, C, E, A]; -1 means muted, 0 means open.
 *
 * A baritone is tuned a perfect fourth below GCEA, so the shape that sounds a chord X on a
 * baritone is the GCEA shape of X+5 semitones. That single rule keeps both tunings on one table.
 */

import { transposeChord } from './transpose.js';

const SHAPES = {
  C: [0, 0, 0, 3], 'C#': [1, 1, 1, 4], D: [2, 2, 2, 0], Eb: [0, 3, 3, 1],
  E: [4, 4, 4, 2], F: [2, 0, 1, 0], 'F#': [3, 1, 2, 1], G: [0, 2, 3, 2],
  Ab: [5, 3, 4, 3], A: [2, 1, 0, 0], Bb: [3, 2, 1, 1], B: [4, 3, 2, 2],

  Cm: [0, 3, 3, 3], 'C#m': [1, 4, 4, 4], Dm: [2, 2, 1, 0], Ebm: [3, 3, 2, 1],
  Em: [0, 4, 3, 2], Fm: [1, 0, 1, 3], 'F#m': [2, 1, 2, 0], Gm: [0, 2, 3, 1],
  'G#m': [1, 3, 4, 2], Am: [2, 0, 0, 0], Bbm: [3, 1, 1, 1], Bm: [4, 2, 2, 2],

  C7: [0, 0, 0, 1], 'C#7': [1, 1, 1, 2], D7: [2, 2, 2, 3], Eb7: [3, 3, 3, 4],
  E7: [1, 2, 0, 2], F7: [2, 3, 1, 3], 'F#7': [3, 4, 2, 4], G7: [0, 2, 1, 2],
  'G#7': [1, 3, 2, 4], A7: [0, 1, 0, 0], Bb7: [1, 2, 1, 1], B7: [2, 3, 2, 2],

  Am7: [0, 0, 0, 0], Bm7: [2, 2, 2, 2], Cm7: [3, 3, 3, 3], Dm7: [2, 2, 1, 3],
  Em7: [0, 2, 0, 2], Gm7: [0, 2, 1, 1], 'F#m7': [2, 4, 2, 0],

  Cmaj7: [0, 0, 0, 2], Dmaj7: [2, 2, 2, 4], Fmaj7: [2, 4, 1, 3], Gmaj7: [0, 2, 2, 2],
  Amaj7: [1, 1, 0, 0],

  Csus4: [0, 0, 1, 3], Dsus4: [0, 2, 3, 0], Gsus4: [0, 2, 3, 3], Asus4: [2, 2, 0, 0],
  Csus2: [0, 2, 3, 3],

  C6: [0, 0, 0, 0], Em6: [0, 1, 0, 2],

  Cdim: [2, 3, 2, 3], Ddim: [1, 2, 1, 2]
};

/** Normalise every enharmonic spelling to the root names the shape table uses. */
const ROOT_ALIASES = {
  Db: 'C#', 'D#': 'Eb', Gb: 'F#', 'G#': 'Ab', Ab: 'Ab',
  'A#': 'Bb', Bb: 'Bb', Cb: 'B', Fb: 'E', 'B#': 'C', 'E#': 'F'
};

/** Simplification ladder so Fmaj9 still finds an Fmaj7-ish shape instead of nothing. */
const QUALITY_FALLBACK = {
  maj7: '', m7: 'm', '7': '', 6: '', m6: 'm', sus4: '', sus2: '', add9: '',
  '9': '7', m9: 'm7', '7sus4': '7', dim: 'm', aug: '', mmaj7: 'm', mMaj7: 'm'
};

export const TUNINGS = {
  GCEA: { id: 'GCEA', label: 'GCEA · High-G', strings: ['G', 'C', 'E', 'A'], shapeShift: 0 },
  BARITONE: { id: 'BARITONE', label: 'Baritone · DGBE', strings: ['D', 'G', 'B', 'E'], shapeShift: 5 }
};

export function tuningInfo(tuning) {
  return TUNINGS[tuning] || TUNINGS.GCEA;
}

function splitChord(chord) {
  const token = String(chord ?? '').trim().split('/')[0];
  if (!token) {
    return null;
  }
  const match = /^([A-Ga-g])([#b]?)(.*)$/.exec(token);
  if (!match) {
    return null;
  }
  const root = `${match[1].toUpperCase()}${match[2]}`;
  return { root: ROOT_ALIASES[root] || root, quality: match[3] || '' };
}

/**
 * @returns {{frets: number[], baseFret: number, label: string, strings: string[]}|null}
 *   null when the app has no shape for this chord — the UI draws a labelled "no shape" card.
 */
export function shapeFor(chord, tuning = 'GCEA') {
  const info = tuningInfo(tuning);
  const sounding = info.shapeShift ? transposeChord(chord, info.shapeShift) : String(chord ?? '').trim();
  const parts = splitChord(sounding);
  if (!parts) {
    return null;
  }
  const candidates = [
    `${parts.root}${parts.quality}`,
    `${parts.root}${QUALITY_FALLBACK[parts.quality] ?? ''}`,
    parts.root
  ];
  for (const key of candidates) {
    const frets = SHAPES[key];
    if (frets) {
      return { frets, baseFret: baseFretFor(frets), label: String(chord).trim(), strings: info.strings };
    }
  }
  return null;
}

function baseFretFor(frets) {
  const played = frets.filter((fret) => fret > 0);
  if (played.length === 0) {
    return 1;
  }
  const max = Math.max(...played);
  const min = Math.min(...played);
  if (max <= 4) {
    return 1;
  }
  return min <= 4 ? 1 : min;
}
