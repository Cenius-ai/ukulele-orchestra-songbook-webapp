/** Draws a real SVG ukulele chord diagram: four strings, frets, finger dots, open/muted marks. */

import { el, svg } from '../dom.js';
import { shapeFor, tuningInfo } from './chordShapes.js';

const SIZES = {
  inline: { width: 44, height: 58 },
  legend: { width: 66, height: 82 },
  print: { width: 40, height: 52 }
};

/**
 * @returns {HTMLElement} a figure holding the SVG, or a clearly labelled "no shape" card.
 */
export function chordDiagram(chord, tuning, { size = 'legend' } = {}) {
  const info = tuningInfo(tuning);
  const shape = shapeFor(chord, tuning);
  if (!shape) {
    return missingShape(chord, info);
  }

  const box = SIZES[size] || SIZES.legend;
  const paddingX = 9;
  const top = 14;
  const bottom = box.height - 8;
  const stringGap = (box.width - paddingX * 2) / 3;
  const fretGap = (bottom - top) / 4;
  const baseFret = shape.baseFret;

  const parts = [];

  for (let string = 0; string < 4; string += 1) {
    const x = paddingX + string * stringGap;
    parts.push(svg('line', {
      x1: x, y1: top, x2: x, y2: bottom, stroke: 'rgba(238,240,243,0.35)', 'stroke-width': 1
    }));
  }

  for (let fret = 0; fret <= 4; fret += 1) {
    const y = top + fret * fretGap;
    parts.push(svg('line', {
      x1: paddingX, y1: y, x2: box.width - paddingX, y2: y,
      stroke: fret === 0 ? 'rgba(238,240,243,0.75)' : 'rgba(238,240,243,0.28)',
      'stroke-width': fret === 0 ? 2 : 1
    }));
  }

  shape.frets.forEach((fret, string) => {
    const x = paddingX + string * stringGap;
    if (fret === -1) {
      parts.push(svg('path', {
        d: `M${x - 3} ${top - 9} l6 6 M${x + 3} ${top - 9} l-6 6`,
        stroke: '#c9302d', 'stroke-width': 1.6, fill: 'none', 'stroke-linecap': 'round'
      }));
      return;
    }
    if (fret === 0) {
      parts.push(svg('circle', {
        cx: x, cy: top - 6, r: 3, fill: 'none', stroke: '#eef0f3', 'stroke-width': 1.4
      }));
      return;
    }
    const row = fret - baseFret;
    const y = top + fretGap * (row + 0.5);
    parts.push(svg('circle', { cx: x, cy: y, r: stringGap * 0.22, fill: '#3faff3' }));
  });

  if (baseFret > 1) {
    parts.push(svg('text', {
      x: 1, y: top + fretGap * 0.75, fill: '#9a9fa5', 'font-size': 8, 'font-family': 'ui-monospace, monospace'
    }, document.createTextNode(`${baseFret}fr`)));
  }

  parts.push(...shape.strings.map((note, index) => svg('text', {
    x: paddingX + index * stringGap,
    y: box.height - 1,
    'text-anchor': 'middle',
    fill: 'rgba(154,159,165,0.9)',
    'font-size': 7,
    'font-family': 'ui-monospace, monospace'
  }, document.createTextNode(note))));

  const figure = svg('svg', {
    class: 'chord-figure',
    viewBox: `0 0 ${box.width} ${box.height}`,
    width: box.width,
    height: box.height,
    role: 'img',
    'aria-label': `${chord} chord diagram for ${info.label}`
  }, ...parts);

  return el('span', { class: 'chord-figure-wrap' }, figure);
}

export function missingShape(chord, info = tuningInfo('GCEA')) {
  return el('span', {
    class: 'chord-missing',
    role: 'img',
    'aria-label': `No ${info.label} shape stored for ${chord}`
  },
  el('strong', { text: chord || '?' }),
  el('span', { text: 'no shape' }));
}

/** A legend row: diagram above the chord name. */
export function legendItem(chord, tuning) {
  const shape = shapeFor(chord, tuning);
  return el('li', { class: 'legend__item' },
    shape ? chordDiagram(chord, tuning, { size: 'legend' }) : missingShape(chord, tuningInfo(tuning)),
    el('span', { class: 'legend__name', text: chord }));
}
