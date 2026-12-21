/** Member dashboard: counts, the next gig and the most recently edited sheets. */

import { api } from '../api.js';
import { el, formatDate, greetingForNow, plural, relativeTime, todayIso } from '../dom.js';
import { state } from '../store.js';
import { errorPanel } from './states.js';

function nextGig(setlists) {
  const dated = setlists
    .filter((setlist) => Boolean(setlist.gigDate))
    .sort((a, b) => a.gigDate.localeCompare(b.gigDate));
  const today = todayIso();
  return dated.find((setlist) => setlist.gigDate >= today) || dated[0] || null;
}

function statCard({ label, value, hint, accent = false }) {
  return el('div', { class: accent ? 'stat stat--accent' : 'stat' },
    el('span', { class: 'stat__label', text: label }),
    el('span', { class: 'stat__value', text: String(value) }),
    hint ? el('span', { class: 'stat__hint', text: hint }) : null);
}

export async function render() {
  const member = state.member;
  let songs;
  let setlists;
  try {
    [songs, setlists] = await Promise.all([api.get('/api/songs'), api.get('/api/setlists')]);
  } catch (error) {
    return errorPanel(error, { title: 'The dashboard could not load your songbook' });
  }

  const firstName = (member && member.displayName ? member.displayName : 'player').split(/\s+/)[0];
  const chordTotal = songs.reduce((total, song) => total + (song.chordCount || 0), 0);
  const gig = nextGig(setlists);
  const recent = songs.slice(0, 5);
  const isEmpty = songs.length === 0 && setlists.length === 0;

  const head = el('header', { class: 'dashboard__greeting' },
    el('span', { class: 'ghost-numeral', 'aria-hidden': 'true' }, '01'),
    el('p', { class: 'eyebrow', text: 'Rehearsal room' }),
    el('h1', { text: `${greetingForNow()}, ${firstName}` }),
    el('div', { class: 'dashboard__meta' },
      el('span', { text: `${plural(songs.length, 'song')} · ${plural(setlists.length, 'setlist')}` }),
      el('span', { class: 'chip chip--tuning', text: state.tuningLabel }),
      el('span', { text: 'Rehearsals are Thursdays, 7pm' })));

  const quickActions = el('div', { class: 'page__actions' },
    el('a', { class: 'btn btn--primary', href: '/songs/new', 'data-link': true }, 'Add a song'),
    el('a', { class: 'btn', href: '/setlists', 'data-link': true }, 'New setlist'));

  if (isEmpty) {
    return el('section', { class: 'dashboard' },
      head,
      el('div', { class: 'first-run' },
        el('div', { class: 'first-run__step' },
          el('span', { class: 'first-run__index', text: 'Step 01' }),
          el('h2', { text: 'Add your first song' }),
          el('p', { text: 'Paste bracket-notation lyrics such as [C]Twinkle [F]twinkle and the sheet renders real chord shapes.' }),
          el('a', { class: 'btn btn--primary', href: '/songs/new', 'data-link': true }, 'Add a song')),
        el('div', { class: 'first-run__step' },
          el('span', { class: 'first-run__index', text: 'Step 02' }),
          el('h2', { text: 'Build a gig setlist' }),
          el('p', { text: 'Group songs for the next gig and move each one into a singable key.' }),
          el('a', { class: 'btn', href: '/setlists', 'data-link': true }, 'Create a setlist'))));
  }

  const gigPanel = el('section', { class: 'panel' },
    el('div', { class: 'panel__head' },
      el('h2', { text: 'Next gig' }),
      el('span', { class: 'panel__head-aside', text: `${plural(setlists.length, 'setlist')}` })),
    gig
      ? el('div', { class: 'gig-callout' },
        el('span', { class: 'gig-callout__date', text: formatDate(gig.gigDate) || 'Date to be confirmed' }),
        el('h2', { text: gig.name }),
        gig.venue ? el('p', { class: 'gig-callout__venue', text: gig.venue }) : null,
        el('p', { class: 'gig-callout__count', text: plural(gig.itemCount, 'song') }),
        el('div', { class: 'row' },
          el('a', {
            class: 'btn btn--primary btn--sm', href: `/setlists/${gig.id}`, 'data-link': true
          }, 'Open the setlist'),
          el('a', { class: 'btn btn--ghost btn--sm', href: '/setlists', 'data-link': true }, 'All setlists')))
      : el('div', { class: 'empty' },
        el('h2', { text: 'No gig scheduled' }),
        el('p', { text: 'Create a setlist with a gig date and it will appear here as the next gig.' }),
        el('a', { class: 'btn', href: '/setlists', 'data-link': true }, 'Create a setlist')));

  const recentPanel = el('section', { class: 'panel' },
    el('div', { class: 'panel__head' },
      el('h2', { text: 'Recently edited' }),
      el('span', {
        class: 'panel__head-aside',
        text: recent.length ? `last ${recent.length}` : ''
      })),
    recent.length
      ? el('ul', { class: 'recent-list' },
        ...recent.map((song) => el('li', {},
          el('a', { class: 'recent-item', href: `/songs/${song.id}`, 'data-link': true },
            el('span', { class: 'recent-item__title', text: song.title }),
            el('span', { class: 'recent-item__meta' },
              el('span', { class: 'chip chip--key', text: song.originalKey }),
              el('span', { class: 'recent-item__when', text: relativeTime(song.updatedAt) }))))))
      : el('p', { class: 'state-note', text: 'Nothing edited yet — add a song to get started.' }));

  return el('section', { class: 'dashboard' },
    head,
    el('div', { class: 'stat-row' },
      statCard({ label: 'Songs', value: songs.length, hint: 'in your songbook' }),
      statCard({ label: 'Setlists', value: setlists.length, hint: 'gigs on the books' }),
      statCard({ label: 'Chord shapes', value: chordTotal, hint: 'across every sheet', accent: true })),
    quickActions,
    el('div', { class: 'grid-2' }, gigPanel, recentPanel));
}
