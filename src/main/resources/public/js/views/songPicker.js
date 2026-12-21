/** Library picker used inside a setlist to append songs from the member's songbook. */

import { api } from '../api.js';
import { debounce, el, plural } from '../dom.js';

/**
 * @param {{onAdd: (songId: string) => Promise<void>}} options
 * @returns {HTMLElement} picker panel
 */
export function songPicker({ onAdd }) {
  let query = '';
  let token = 0;

  const list = el('ul', { class: 'picker__list' });
  const note = el('p', { class: 'picker__empty', role: 'status' });
  const search = el('input', {
    type: 'search', name: 'picker-q', autocomplete: 'off',
    placeholder: 'Search your songbook…', 'aria-label': 'Search songs to add'
  });

  async function load() {
    const current = ++token;
    note.textContent = 'Loading songs…';
    try {
      const songs = await api.get(`/api/songs${query ? `?q=${encodeURIComponent(query)}` : ''}`);
      if (current !== token) {
        return;
      }
      if (songs.length === 0) {
        list.replaceChildren();
        note.textContent = query
          ? `No songs match “${query}”.`
          : 'Your songbook is empty — add a song first, then it can join a setlist.';
        return;
      }
      note.textContent = plural(songs.length, 'song') + ' available';
      list.replaceChildren(...songs.map((song) => el('li', { class: 'picker__row' },
        el('span', {},
          el('span', { class: 'picker__title', text: song.title }),
          el('br'),
          el('span', { class: 'picker__artist', text: song.artist || 'Traditional' })),
        el('span', { class: 'picker__meta' },
          el('span', { class: 'chip chip--key', text: song.originalKey }),
          el('button', {
            class: 'btn btn--sm btn--primary',
            type: 'button',
            onclick: async (event) => {
              const button = event.currentTarget;
              button.disabled = true;
              button.textContent = 'Adding…';
              try {
                await onAdd(song.id);
              } finally {
                button.disabled = false;
                button.textContent = 'Add';
              }
            }
          }, 'Add')))));
    } catch (error) {
      list.replaceChildren();
      note.textContent = `The songbook could not load — ${error.message || 'unknown error'}.`;
    }
  }

  search.addEventListener('input', debounce(() => {
    query = search.value.trim();
    load();
  }, 200));

  const panel = el('section', { class: 'picker', 'aria-label': 'Add songs from your library' },
    el('div', { class: 'picker__head' },
      el('h2', { text: 'Add songs from your library' }),
      el('span', { class: 'chip', text: 'appends to the end' })),
    el('div', { class: 'field' },
      el('label', { for: 'picker-search', text: 'Find a song', class: 'sr-only' }),
      search),
    note,
    list);

  search.id = 'picker-search';
  load();
  return panel;
}
