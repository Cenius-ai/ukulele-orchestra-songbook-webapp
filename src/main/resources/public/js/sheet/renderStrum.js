/** Draws a strumming pattern as D / U / X arrow strokes grouped by beat, with a small legend. */

import { el, svg } from '../dom.js';

const STROKES = new Set(['D', 'U', 'X', 'd', 'u', 'x', '-', '_']);

/**
 * Split a pattern such as "D DU UDU" into eighth-note slots, chunked two per beat.
 * @returns {{beats: Array<Array<string>>, count: number}}
 */
export function parseStrum(pattern) {
  const characters = String(pattern ?? '')
    .split('')
    .map((character) => (character === 'd' ? 'D' : character === 'u' ? 'U' : character === 'x' ? 'X' : character))
    .filter((character) => STROKES.has(character));

  const beats = [];
  for (let index = 0; index < characters.length && beats.length < 16; index += 2) {
    beats.push(characters.slice(index, index + 2));
  }
  return { beats, count: characters.length };
}

function strokeShape(stroke, x, y) {
  if (stroke === 'D') {
    return [
      svg('line', { x1: x, y1: y - 12, x2: x, y2: y + 12, stroke: '#3faff3', 'stroke-width': 2.4, 'stroke-linecap': 'round' }),
      svg('path', { d: `M${x - 4.5} ${y + 6} L${x} ${y + 12} L${x + 4.5} ${y + 6}`, stroke: '#3faff3', 'stroke-width': 2.4, fill: 'none', 'stroke-linecap': 'round', 'stroke-linejoin': 'round' }),
      svg('text', { x, y: y + 26, 'text-anchor': 'middle', fill: '#3faff3', 'font-size': 9, 'font-weight': 700 }, document.createTextNode('D'))
    ];
  }
  if (stroke === 'U') {
    return [
      svg('line', { x1: x, y1: y - 12, x2: x, y2: y + 12, stroke: '#eef0f3', 'stroke-width': 2.4, 'stroke-linecap': 'round' }),
      svg('path', { d: `M${x - 4.5} ${y - 6} L${x} ${y - 12} L${x + 4.5} ${y - 6}`, stroke: '#eef0f3', 'stroke-width': 2.4, fill: 'none', 'stroke-linecap': 'round', 'stroke-linejoin': 'round' }),
      svg('text', { x, y: y + 26, 'text-anchor': 'middle', fill: '#9a9fa5', 'font-size': 9, 'font-weight': 700 }, document.createTextNode('U'))
    ];
  }
  if (stroke === 'X') {
    return [
      svg('path', { d: `M${x - 6} ${y - 6} L${x + 6} ${y + 6} M${x + 6} ${y - 6} L${x - 6} ${y + 6}`, stroke: '#f3b3b1', 'stroke-width': 2.2, 'stroke-linecap': 'round' }),
      svg('text', { x, y: y + 26, 'text-anchor': 'middle', fill: '#f3b3b1', 'font-size': 9, 'font-weight': 700 }, document.createTextNode('X'))
    ];
  }
  return [
    svg('line', { x1: x - 4, y1: y, x2: x + 4, y2: y, stroke: 'rgba(154,159,165,0.6)', 'stroke-width': 2, 'stroke-linecap': 'round' })
  ];
}

/** @returns {SVGElement|null} the figure, or null when the pattern has no strokes at all. */
export function strumFigure(pattern) {
  const { beats } = parseStrum(pattern);
  if (beats.length === 0) {
    return null;
  }
  const slotWidth = 30;
  const beatGap = 10;
  const width = Math.max(120, beats.length * (slotWidth * 2 + beatGap) + 8);
  const height = 66;
  const parts = [];

  beats.forEach((beat, beatIndex) => {
    const beatX = 8 + beatIndex * (slotWidth * 2 + beatGap);
    beat.forEach((stroke, slotIndex) => {
      const x = beatX + slotIndex * slotWidth + slotWidth / 2;
      parts.push(...strokeShape(stroke, x, 24));
    });
    parts.push(svg('text', {
      x: beatX + slotWidth, y: height - 2, 'text-anchor': 'middle',
      fill: 'rgba(154,159,165,0.85)', 'font-size': 8.5, 'font-family': 'ui-monospace, monospace'
    }, document.createTextNode(`beat ${beatIndex + 1}`)));
    if (beatIndex < beats.length - 1) {
      parts.push(svg('line', {
        x1: beatX + slotWidth * 2 + beatGap / 2, y1: 8, x2: beatX + slotWidth * 2 + beatGap / 2, y2: 42,
        stroke: 'rgba(255,255,255,0.08)', 'stroke-width': 1
      }));
    }
  });

  return svg('svg', {
    viewBox: `0 0 ${width} ${height}`,
    width,
    height,
    role: 'img',
    'aria-label': `Strumming pattern ${String(pattern).trim()}`
  }, ...parts);
}

export function strumBlock(pattern) {
  const figure = strumFigure(pattern);
  if (!figure) {
    return el('p', { class: 'sheet-empty', text: 'No strumming pattern yet — add strokes such as D DU UDU in the editor.' });
  }
  return el('div', { class: 'strum__figure' }, figure,
    el('p', { class: 'strum__legend' },
      el('span', { text: 'D — downstroke' }),
      el('span', { text: 'U — upstroke' }),
      el('span', { text: 'X — chunk / mute' })));
}
