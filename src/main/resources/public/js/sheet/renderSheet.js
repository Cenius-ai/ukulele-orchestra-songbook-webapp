/** Renders a parsed sheet: an inline diagram above each syllable where the chord changes. */

import { el } from '../dom.js';
import { parseSheet } from './parseBracket.js';
import { chordDiagram, legendItem } from './renderChordDiagram.js';
import { transposeChord } from './transpose.js';

function chordTokenElement(chord, tuning) {
  return el('span', { class: 'sheet-token' },
    el('span', { class: 'sheet-token__chord' }, chordDiagram(chord, tuning, { size: 'inline' })));
}

/**
 * @param {string} body bracket-notation text
 * @param {string} tuning GCEA | BARITONE
 * @param {{semitones?: number}} options key change applied to every chord token
 */
export function renderSheet(body, tuning, { semitones = 0 } = {}) {
  const lines = parseSheet(body);
  const sheet = el('div', { class: 'sheet' });

  if (!String(body || '').trim()) {
    sheet.append(el('p', { class: 'sheet-empty', text: 'This sheet has no lyrics yet — open the editor and add a line such as [C]Twinkle.' }));
    return sheet;
  }

  for (const line of lines) {
    if (line.blank) {
      sheet.append(el('div', { class: 'sheet-blank', 'aria-hidden': 'true' }, '\u00a0'));
      continue;
    }
    const row = el('div', { class: 'sheet-line' });
    let openToken = null;
    let openTokenHasText = false;

    for (const segment of line.segments) {
      if (segment.type === 'chord') {
        const shown = semitones ? transposeChord(segment.chord, semitones) : segment.chord;
        openToken = chordTokenElement(shown, tuning);
        openTokenHasText = false;
        row.append(openToken);
        continue;
      }
      const textNode = el('span', { class: 'sheet-token__text', text: segment.text });
      if (openToken && !openTokenHasText) {
        openToken.append(textNode);
        openTokenHasText = true;
      } else {
        row.append(textNode);
        if (segment.text.trim().length > 0) {
          openToken = null;
        }
      }
    }
    sheet.append(row);
  }
  return sheet;
}

/** Legend list of every distinct chord in the sheet (already transposed if asked). */
export function renderChordLegend(chords, tuning) {
  return el('ul', { class: 'legend__list' }, ...chords.map((chord) => legendItem(chord, tuning)));
}
