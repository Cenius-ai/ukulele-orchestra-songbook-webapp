/** Command palette (⌘K): fuzzy jump to a screen, a song or a gig setlist. */

import { api } from './api.js';
import { el } from './dom.js';
import { isAuthed } from './store.js';
import { navigate } from './nav.js';

const SCREEN_ITEMS = [
  { type: 'Screen', title: 'Dashboard', path: '/dashboard' },
  { type: 'Screen', title: 'Profile and tuning', path: '/profile' },
  { type: 'Screen', title: 'Songbook', path: '/songs' },
  { type: 'Action', title: 'Write a new song sheet', path: '/songs/new' },
  { type: 'Screen', title: 'Gig setlists', path: '/setlists' }
];

let overlay = null;
let input = null;
let list = null;
let items = [];
let selectedIndex = 0;
let loadedRemote = false;

export function initPalette() {
  overlay = document.getElementById('palette');
  input = document.getElementById('palette-input');
  list = document.getElementById('palette-list');
  const scrim = document.getElementById('palette-scrim');
  const trigger = document.getElementById('palette-open');

  if (!overlay || !input || !list) {
    return;
  }

  if (trigger) {
    trigger.addEventListener('click', () => openPalette());
  }
  if (scrim) {
    scrim.addEventListener('click', () => closePalette());
  }

  input.addEventListener('input', () => {
    selectedIndex = 0;
    paint();
  });

  input.addEventListener('keydown', (event) => {
    if (event.key === 'ArrowDown') {
      event.preventDefault();
      move(1);
    } else if (event.key === 'ArrowUp') {
      event.preventDefault();
      move(-1);
    } else if (event.key === 'Enter') {
      event.preventDefault();
      choose(items[selectedIndex]);
    } else if (event.key === 'Escape') {
      event.preventDefault();
      closePalette();
    }
  });

  document.addEventListener('keydown', (event) => {
    const isShortcut = (event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k';
    if (isShortcut) {
      event.preventDefault();
      if (overlay.hidden) {
        openPalette();
      } else {
        closePalette();
      }
    } else if (event.key === 'Escape' && !overlay.hidden) {
      closePalette();
    }
  });
}

export function openPalette() {
  if (!overlay) {
    return;
  }
  overlay.hidden = false;
  input.value = '';
  selectedIndex = 0;
  items = [...SCREEN_ITEMS];
  paint();
  input.focus();
  loadRemote();
}

export function closePalette() {
  if (!overlay) {
    return;
  }
  overlay.hidden = true;
}

async function loadRemote() {
  if (loadedRemote || !isAuthed()) {
    return;
  }
  try {
    const [songs, setlists] = await Promise.all([api.get('/api/songs'), api.get('/api/setlists')]);
    loadedRemote = true;
    const remote = [
      ...songs.map((song) => ({ type: 'Song', title: song.title, subtitle: song.artist, path: `/songs/${song.id}` })),
      ...setlists.map((setlist) => ({ type: 'Setlist', title: setlist.name, subtitle: setlist.gigDate || 'no date', path: `/setlists/${setlist.id}` }))
    ];
    items = [...SCREEN_ITEMS, ...remote];
    paint();
  } catch (error) {
    loadedRemote = false;
  }
}

function matches(item, needle) {
  if (!needle) {
    return true;
  }
  return item.title.toLowerCase().includes(needle)
    || (item.subtitle || '').toLowerCase().includes(needle)
    || item.type.toLowerCase().includes(needle);
}

function paint() {
  const needle = input.value.trim().toLowerCase();
  const visible = items.filter((item) => matches(item, needle));
  if (visible.length === 0) {
    list.replaceChildren(el('li', { class: 'palette__item', text: 'Nothing matches that search.' }));
    return;
  }
  if (selectedIndex >= visible.length) {
    selectedIndex = 0;
  }
  list.replaceChildren(...visible.map((item, index) => el('li', {
    class: 'palette__item',
    role: 'option',
    'aria-selected': String(index === selectedIndex),
    onclick: () => choose(item)
  },
  el('span', { class: 'palette__item-type', text: item.type }),
  el('span', { class: 'palette__item-title', text: item.title }),
  item.subtitle ? el('span', { class: 'palette__item-type spacer', text: item.subtitle }) : null)));
  list.dataset.visible = String(visible.length);
  list.dataset.index = String(selectedIndex);
}

function visibleItems() {
  const needle = input.value.trim().toLowerCase();
  return items.filter((item) => matches(item, needle));
}

function move(delta) {
  const visible = visibleItems();
  if (visible.length === 0) {
    return;
  }
  selectedIndex = (selectedIndex + delta + visible.length) % visible.length;
  paint();
  const active = list.querySelector('[aria-selected="true"]');
  if (active) {
    active.scrollIntoView({ block: 'nearest' });
  }
}

function choose(item) {
  if (!item) {
    return;
  }
  closePalette();
  navigate(item.path);
}
