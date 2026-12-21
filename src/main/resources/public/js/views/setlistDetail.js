/** Setlist detail: the gig sheet — transposed sheets, per-item key changes, print. */

import { api } from '../api.js';
import { el, formatDate, plural, toast } from '../dom.js';
import { state } from '../store.js';
import { errorPanel, missingPanel } from './states.js';
import { chordTokens, transposeSheet } from '../sheet/parseBracket.js';
import { renderChordLegend, renderSheet } from '../sheet/renderSheet.js';
import { shiftLabel, transposeChord, transposeKey } from '../sheet/transpose.js';
import { strumFigure } from '../sheet/renderStrum.js';
import { songPicker } from './songPicker.js';

export async function render({ params }) {
  let setlist;
  try {
    setlist = await api.get(`/api/setlists/${encodeURIComponent(params.id)}`);
  } catch (error) {
    if (error.status === 404) {
      return missingPanel('That setlist is not in your gig book — it may have been deleted.', '/setlists', 'Back to setlists');
    }
    return errorPanel(error, { title: 'This setlist could not load' });
  }

  const itemsHost = el('div', { class: 'gig__items' });
  const countChip = el('span', { class: 'chip', id: 'gig-count' });
  const pickerHost = el('div', {});

  function itemsOf(source) {
    return Array.isArray(source.items) ? source.items : [];
  }

  function applySetlist(next) {
    setlist = next;
    countChip.textContent = plural(next.itemCount || 0, 'song');
    paintItems();
  }

  async function mutate(path, options) {
    try {
      const next = await api.put(path, options);
      applySetlist(next);
      toast('Setlist updated.');
    } catch (error) {
      toast(error.message || 'That change could not be saved.', 'error');
    }
  }

  async function changeShift(item, delta) {
    const next = item.semitoneShift + delta;
    if (next < -6 || next > 6) {
      return;
    }
    await mutate(`/api/setlists/${setlist.id}/items/${item.itemId}`, { semitoneShift: next });
  }

  async function moveItem(item, direction) {
    await mutate(`/api/setlists/${setlist.id}/items/${item.itemId}`, { move: direction });
  }

  async function removeItem(item) {
    try {
      const next = await api.remove(`/api/setlists/${setlist.id}/items/${item.itemId}`);
      applySetlist(next);
      toast(`Removed “${item.title}” from the set.`);
    } catch (error) {
      toast(error.message || 'That item could not be removed.', 'error');
    }
  }

  async function addSong(songId) {
    try {
      const next = await api.post(`/api/setlists/${setlist.id}/items`, { songId, semitoneShift: 0 });
      applySetlist(next);
      toast('Song added to the set.');
    } catch (error) {
      toast(error.message || 'That song could not be added.', 'error');
    }
  }

  function itemCard(item, index, total) {
    const transposed = transposeSheet(item.sheetBody, item.semitoneShift, transposeChord);
    const chords = chordTokens(transposed);
    const effectiveKey = transposeKey(item.originalKey, item.semitoneShift);
    const strum = strumFigure(item.strummingPattern);

    return el('article', { class: 'gig-item', 'aria-label': `Song ${item.position}: ${item.title}` },
      el('div', { class: 'gig-item__head' },
        el('span', { class: 'gig-item__number', text: String(item.position) }),
        el('div', { class: 'gig-item__title' },
          el('h2', { text: item.title }),
          el('span', { class: 'gig-item__artist', text: item.artist || 'Traditional' })),
        el('div', { class: 'gig-item__keys' },
          el('span', { text: `original ${item.originalKey}` }),
          el('span', { 'aria-hidden': 'true' }, '→'),
          el('strong', { text: effectiveKey }),
          el('span', { text: `(${shiftLabel(item.semitoneShift)})` })),
        el('div', { class: 'gig-item__tools' },
          el('span', { class: 'stepper', role: 'group', 'aria-label': `Key change for ${item.title}` },
            el('button', {
              class: 'stepper__btn', type: 'button', 'aria-label': 'Lower the key by one semitone',
              disabled: item.semitoneShift <= -6,
              onclick: () => changeShift(item, -1)
            }, '−'),
            el('span', { class: 'stepper__value', text: shiftLabel(item.semitoneShift) }),
            el('button', {
              class: 'stepper__btn', type: 'button', 'aria-label': 'Raise the key by one semitone',
              disabled: item.semitoneShift >= 6,
              onclick: () => changeShift(item, 1)
            }, '+')),
          el('button', {
            class: 'btn btn--sm btn--icon', type: 'button',
            'aria-label': `Move ${item.title} earlier`,
            disabled: index === 0,
            onclick: () => moveItem(item, 'up')
          }, '↑'),
          el('button', {
            class: 'btn btn--sm btn--icon', type: 'button',
            'aria-label': `Move ${item.title} later`,
            disabled: index === total - 1,
            onclick: () => moveItem(item, 'down')
          }, '↓'),
          el('button', {
            class: 'btn btn--sm btn--danger', type: 'button',
            'aria-label': `Remove ${item.title} from the set`,
            onclick: () => removeItem(item)
          }, 'Remove'))),
      el('div', { class: 'gig-item__legend' },
        el('span', { text: chords.length ? `${plural(chords.length, 'chord')} · ${item.tempoBpm} bpm` : `${item.tempoBpm} bpm` }),
        strum ? el('span', {}, strum) : null,
        el('span', { class: 'chip chip--tuning', text: state.tuningLabel })),
      el('div', { class: 'gig-item__sheet' },
        chords.length ? renderChordLegend(chords, state.tuning) : null,
        renderSheet(transposed, state.tuning)));
  }

  function paintItems() {
    const items = itemsOf(setlist);
    if (items.length === 0) {
      itemsHost.replaceChildren(el('div', { class: 'empty' },
        el('h2', { text: 'This set is empty' }),
        el('p', { text: 'Add songs from your library below and they appear here in running order, each with its full transposed sheet.' })));
      return;
    }
    itemsHost.replaceChildren(...items.map((item, index) => itemCard(item, index, items.length)));
  }

  pickerHost.replaceChildren(songPicker({ onAdd: addSong }));
  countChip.textContent = plural(setlist.itemCount || 0, 'song');
  paintItems();

  return el('section', { class: 'gig' },
    el('a', { class: 'backlink', href: '/setlists', 'data-link': true }, '← Setlists'),
    el('header', { class: 'gig__head' },
      el('span', { class: 'ghost-numeral', 'aria-hidden': 'true' }, '05'),
      el('p', { class: 'eyebrow', text: 'Gig sheet' }),
      el('div', { class: 'page__head-row' },
        el('h1', { text: setlist.name }),
        el('div', { class: 'gig__actions' },
          el('button', { class: 'btn', type: 'button', onclick: () => window.print() }, 'Print gig sheet'))),
      el('div', { class: 'gig__meta' },
        setlist.gigDate ? el('span', { text: formatDate(setlist.gigDate) }) : el('span', { text: 'No gig date' }),
        setlist.venue ? el('span', { text: setlist.venue }) : null,
        countChip,
        el('span', { class: 'chip chip--tuning', text: state.tuningLabel })),
      setlist.notes ? el('p', { class: 'gig__notes', text: setlist.notes }) : null),
    itemsHost,
    pickerHost);
}
