/** Key and chord transposition. Mirrors club.ukulele.songbook.validation.SongKeys on the server. */

const SHARP_SCALE = ['C', 'C#', 'D', 'D#', 'E', 'F', 'F#', 'G', 'G#', 'A', 'A#', 'B'];

const SEMITONES = {
  C: 0, 'C#': 1, Db: 1, D: 2, 'D#': 3, Eb: 3, E: 4, Fb: 4, 'E#': 5, F: 5,
  'F#': 6, Gb: 6, G: 7, 'G#': 8, Ab: 8, A: 9, 'A#': 10, Bb: 10, B: 11, Cb: 11, 'B#': 0
};

/** Keys offered in the song editor, spelled the way ukulele players write them. */
export const KEY_CHOICES = ['C', 'C#', 'D', 'Eb', 'E', 'F', 'F#', 'G', 'Ab', 'A', 'Bb', 'B'];

export function normalizeKey(key) {
  return typeof key === 'string' ? key.trim() : '';
}

export function transposeKey(key, semitones = 0) {
  const index = SEMITONES[normalizeKey(key)];
  if (index === undefined) {
    return key;
  }
  return SHARP_SCALE[((index + semitones) % 12 + 12) % 12];
}

function rootLength(token) {
  if (!token) {
    return 0;
  }
  const letter = token[0].toUpperCase();
  if (letter < 'A' || letter > 'G') {
    return 0;
  }
  const accidental = token[1];
  return accidental === '#' || accidental === 'b' ? 2 : 1;
}

/** Transpose a chord token such as F#m7 or C/G, keeping its quality and slash bass intact. */
export function transposeChord(chord, semitones = 0) {
  const token = String(chord ?? '').trim();
  if (!token || !semitones) {
    return token;
  }
  const length = rootLength(token);
  if (!length) {
    return token;
  }
  const root = token.slice(0, length);
  let rest = token.slice(length);
  const slash = rest.indexOf('/');
  if (slash >= 0) {
    const bass = rest.slice(slash + 1);
    rest = `${rest.slice(0, slash + 1)}${transposeKey(bass, semitones)}`;
  }
  return `${transposeKey(root, semitones)}${rest}`;
}

/** +0..+6 / -0..-6 label used by the key-change stepper. */
export function shiftLabel(semitones) {
  if (!semitones) {
    return 'no change';
  }
  return semitones > 0 ? `+${semitones}` : `${semitones}`;
}
