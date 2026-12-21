/** The read view of a song: legend, strumming pattern and the sheet with real diagrams. */

import { api } from '../api.js';
import { confirmAction, el, formatDate, relativeTime, toast } from '../dom.js';
import { state } from '../store.js';
import { navigate } from '../nav.js';
import { missingPanel, errorPanel } from './states.js';
import { renderChordLegend, renderSheet } from '../sheet/renderSheet.js';
import { chordTokens } from '../sheet/parseBracket.js';
import { strumBlock } from '../sheet/renderStrum.js';

export async function render({ params }) {
  let song;
  try {
    song = await api.get(`/api/songs/${encodeURIComponent(params.id)}`);
  } catch (error) {
    if (error.status === 404) {
      return missingPanel('That song is not in your songbook — it may have been deleted.', '/songs', 'Back to the songbook');
    }
    return errorPanel(error, { title: 'This sheet could not load' });
  }

  const chords = chordTokens(song.sheetBody);

  async function remove() {
    if (!confirmAction(`Delete “${song.title}”? It will also be removed from any setlist that uses it.`)) {
      return;
    }
    try {
      await api.remove(`/api/songs/${encodeURIComponent(song.id)}`);
      toast(`Deleted “${song.title}”.`);
      navigate('/songs');
    } catch (error) {
      toast(error.message || 'The song could not be deleted.', 'error');
    }
  }

  const legend = el('section', { class: 'legend' },
    el('div', { class: 'legend__head' },
      el('h2', { text: chords.length ? 'Chords in this song' : 'No chords to diagram' }),
      el('span', { class: 'chip chip--tuning', id: 'sheet-tuning', text: state.tuningLabel })),
    chords.length
      ? renderChordLegend(chords, state.tuning)
      : el('p', { class: 'sheet-empty', text: 'This sheet is lyrics only — add [C]-style chord tokens in the editor and their shapes appear here.' }));

  const strum = el('section', { class: 'strum' },
    el('div', { class: 'strum__head' },
      el('h2', { text: 'Strumming pattern' }),
      el('span', { class: 'strum__pattern', text: song.strummingPattern || '—' })),
    strumBlock(song.strummingPattern));

  const sheet = el('section', { 'aria-label': 'Song sheet' }, renderSheet(song.sheetBody, state.tuning));

  return el('article', { class: 'sheet-page' },
    el('a', { class: 'backlink', href: '/songs', 'data-link': true }, '← Songbook'),
    el('header', { class: 'sheet-head' },
      el('div', { class: 'sheet-head__top' },
        el('div', {},
          el('p', { class: 'eyebrow', text: 'Song sheet' }),
          el('h1', { text: song.title }),
          el('p', { class: 'sheet-head__artist', text: song.artist || 'Traditional' })),
        el('div', { class: 'sheet-actions' },
          el('a', { class: 'btn', href: `/songs/${song.id}/edit`, 'data-link': true }, 'Edit sheet'),
          el('button', { class: 'btn btn--danger', type: 'button', onclick: remove }, 'Delete'))),
      el('ul', { class: 'chips' },
        el('li', { class: 'chip chip--key', text: `Key of ${song.originalKey}` }),
        el('li', { class: 'chip', text: `${song.tempoBpm} bpm` }),
        el('li', { class: 'chip', text: chords.length ? `${chords.length} chord${chords.length === 1 ? '' : 's'}` : 'no chords' }),
        el('li', { class: 'chip', text: `Edited ${relativeTime(song.updatedAt)}` }))),
    legend,
    strum,
    sheet,
    el('p', { class: 'state-note', text: `Diagrams render for ${state.tuningLabel} — switch tuning in the header to redraw every shape.` }),
    el('p', { class: 'state-note', text: `First written ${formatDate(song.createdAt)}.` }));
}
