/**
 * Bracket notation: [C]Twinkle [F]twinkle.
 * Parsing keeps every character the member typed — nothing is normalised or dropped, so the
 * sheet can always be re-rendered (and re-edited) exactly as written.
 */

const CHORD_TOKEN = /\[([^\]\n]{0,32})\]/g;

export function parseLine(line) {
  const text = String(line ?? '');
  const segments = [];
  let cursor = 0;
  let match;
  CHORD_TOKEN.lastIndex = 0;
  while ((match = CHORD_TOKEN.exec(text)) !== null) {
    if (match.index > cursor) {
      segments.push({ type: 'text', text: text.slice(cursor, match.index) });
    }
    segments.push({ type: 'chord', chord: match[1].trim() });
    cursor = CHORD_TOKEN.lastIndex;
  }
  if (cursor < text.length) {
    segments.push({ type: 'text', text: text.slice(cursor) });
  }
  return { text, segments, blank: text.trim().length === 0 };
}

export function parseSheet(body) {
  return String(body ?? '').split(/\r?\n/).map(parseLine);
}

/** Distinct chord tokens in first-seen order, used by the legend and the library card counts. */
export function chordTokens(body) {
  const tokens = [];
  for (const line of parseSheet(body)) {
    for (const segment of line.segments) {
      if (segment.type === 'chord' && segment.chord
        && !tokens.some((token) => token.toLowerCase() === segment.chord.toLowerCase())) {
        tokens.push(segment.chord);
      }
    }
  }
  return tokens;
}

export function hasChords(body) {
  return chordTokens(body).length > 0;
}

/** Apply a key change to every chord token, leaving lyrics untouched. */
export function transposeSheet(body, semitones, transposeChord) {
  const lines = String(body ?? '').split(/\r?\n/).map((line) => line.replace(
    CHORD_TOKEN,
    (whole, token) => {
      const name = token.trim();
      if (!name) {
        return whole;
      }
      return `[${transposeChord(name, semitones)}]`;
    }
  ));
  return lines.join('\n');
}
