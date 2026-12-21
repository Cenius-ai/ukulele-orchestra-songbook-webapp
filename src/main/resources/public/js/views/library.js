/** Songbook library: card grid with live search, empty states and inline retry. */

import { api } from '../api.js';
import { debounce, el, plural, relativeTime } from '../dom.js';
import { state } from '../store.js';
import { emptyPanel, skeletonCards } from './states.js';

function songCard(song) {
  return el('li', {},
    el('a', { class: 'song-card', href: `/songs/${song.id}`, 'data-link': true },
      el('span', { class: 'song-card__key', text: song.originalKey }),
      el('span', { class: 'song-card__title', text: song.title }),
      el('span', { class: 'song-card__artist', text: song.artist || 'Traditional' }),
      el('span', { class: 'song-card__meta' },
        el('span', {}, el('strong', { text: String(song.chordCount) }), song.chordCount === 1 ? ' chord' : ' chords'),
        el('span', { text: song.strummingPattern || 'no strum pattern' }),
        el('span', { text: relativeTime(song.updatedAt) }))));
}

export async function render() {
  let query = '';
  let requestToken = 0;

  const results = el('div', { class: 'library__results' });
  const countLabel = el('p', { class: 'library__count', role: 'status' });

  const searchInput = el('input', {
    id: 'song-search', name: 'q', type: 'search', autocomplete: 'off',
    placeholder: 'Search by title or artist…', 'aria-label': 'Search your songbook'
  });

  function showLoading() {
    results.replaceChildren(skeletonCards(6));
    countLabel.textContent = 'Loading your songbook…';
  }

  function showError(error, retry) {
    results.replaceChildren(el('div', { class: 'banner', role: 'alert' },
      el('span', { text: `The songbook could not load — ${error.message || 'unknown error'}.` }),
      el('div', { class: 'banner__actions' },
        el('button', { class: 'btn btn--sm', type: 'button', onclick: retry }, 'Retry'))));
    countLabel.textContent = '';
  }

  function showSongs(songs) {
    if (songs.length === 0) {
      results.replaceChildren(query
        ? emptyPanel({
          title: `No songs match “${query}”`,
          body: 'Try a shorter search, or clear it to see the whole songbook.',
          actions: [el('button', {
            class: 'btn', type: 'button',
            onclick: () => {
              searchInput.value = '';
              query = '';
              load();
              searchInput.focus();
            }
          }, 'Clear search')]
        })
        : emptyPanel({
          title: 'Your songbook is empty',
          body: 'Add your first song with bracket-notation lyrics — [C]Twinkle [F]twinkle — and it renders real chord diagrams for your tuning.',
          actions: [el('a', { class: 'btn btn--primary', href: '/songs/new', 'data-link': true }, 'Add your first song')]
        }));
      countLabel.textContent = query ? `0 of your songs match “${query}”` : 'No songs yet';
      return;
    }
    results.replaceChildren(el('ul', { class: 'library__grid' }, ...songs.map(songCard)));
    countLabel.textContent = query
      ? `${songs.length} of your songs match “${query}”`
      : plural(songs.length, 'song') + ' in your songbook';
  }

  async function load() {
    const token = ++requestToken;
    showLoading();
    try {
      const songs = await api.get(`/api/songs${query ? `?q=${encodeURIComponent(query)}` : ''}`);
      if (token !== requestToken) {
        return;
      }
      showSongs(songs);
    } catch (error) {
      if (token !== requestToken) {
        return;
      }
      showError(error, load);
    }
  }

  searchInput.addEventListener('input', debounce(() => {
    query = searchInput.value.trim();
    load();
  }, 220));

  const page = el('section', { class: 'page' },
    el('header', { class: 'page__head' },
      el('span', { class: 'ghost-numeral', 'aria-hidden': 'true' }, '02'),
      el('p', { class: 'eyebrow', text: 'Songbook' }),
      el('div', { class: 'page__head-row' },
        el('h1', { text: 'Every sheet in one place' }),
        el('div', { class: 'page__actions' },
          el('span', { class: 'chip chip--tuning', text: state.tuningLabel }),
          el('a', { class: 'btn btn--primary', href: '/songs/new', 'data-link': true }, 'Add song'))),
      el('p', {
        class: 'page__sub',
        text: 'Search by title or artist. Each card shows the original key and how many distinct chord shapes the sheet needs.'
      })),
    el('div', { class: 'library__toolbar' },
      el('div', { class: 'field library__search' },
        el('label', { for: 'song-search', text: 'Search the songbook' }),
        searchInput),
      countLabel),
    results);

  await load();
  return page;
}
