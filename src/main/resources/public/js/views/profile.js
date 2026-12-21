/** Member profile: the current-member record, instrument tuning and songbook totals. */

import { api } from '../api.js';
import { el, formatDate, initials, plural, toast } from '../dom.js';
import { navigate, rerender } from '../nav.js';
import { saveTuning, state, tuningNotes } from '../store.js';
import { errorPanel } from './states.js';

function fact(label, value) {
  return el('div', { class: 'profile__fact' },
    el('span', { class: 'profile__fact-label', text: label }),
    el('span', { class: 'profile__fact-value', text: value }));
}

export async function render() {
  let member;
  let songs;
  let setlists;
  try {
    [member, songs, setlists] = await Promise.all([
      api.get('/api/auth/me'),
      api.get('/api/songs'),
      api.get('/api/setlists')
    ]);
  } catch (error) {
    return errorPanel(error, { title: 'Your profile could not load' });
  }

  const chordTotal = songs.reduce((total, song) => total + (song.chordCount || 0), 0);

  async function chooseTuning(tuning) {
    if (tuning === state.tuning) {
      return;
    }
    try {
      await saveTuning(tuning);
      toast(`Tuning set to ${state.tuningLabel}.`);
      rerender();
    } catch (error) {
      toast(error.message || 'The tuning preference could not be saved.', 'error');
    }
  }

  function tuningButton(tuning, label) {
    return el('button', {
      class: 'tuning__btn',
      type: 'button',
      'data-tuning': tuning,
      'aria-pressed': String(state.tuning === tuning),
      onclick: () => chooseTuning(tuning)
    }, label);
  }

  async function signOut() {
    try {
      await api.post('/api/auth/logout');
    } catch (error) {
      toast('Signed out on this device — the server could not be reached.', 'error');
    }
    navigate('/login', { replace: true });
  }

  return el('section', { class: 'profile' },
    el('header', { class: 'page__head' },
      el('span', { class: 'ghost-numeral', 'aria-hidden': 'true' }, '06'),
      el('p', { class: 'eyebrow', text: 'Member profile' }),
      el('div', { class: 'page__head-row' },
        el('h1', { text: member.displayName }),
        el('div', { class: 'page__actions' },
          el('button', { class: 'btn', type: 'button', onclick: signOut }, 'Sign out'))),
      el('p', { class: 'page__sub', text: `Signed in as ${member.email}` })),

    el('div', { class: 'profile__grid' },
      el('section', { class: 'panel profile__identity' },
        el('div', { class: 'profile__avatar', 'aria-hidden': 'true' }, initials(member.displayName)),
        el('div', { class: 'profile__identity-text' },
          el('h2', { text: member.displayName }),
          el('p', { class: 'profile__email', text: member.email }),
          el('p', {
            class: 'state-note',
            text: member.createdAt
              ? `In the orchestra since ${formatDate(member.createdAt)}`
              : 'Member of the orchestra'
          })),
        el('dl', { class: 'profile__facts' },
          fact('Tuning', member.tuningLabel),
          fact('Songs', String(songs.length)),
          fact('Setlists', String(setlists.length)),
          fact('Chord shapes', String(chordTotal)))),

      el('section', { class: 'panel' },
        el('div', { class: 'panel__head' }, el('h2', { text: 'Instrument tuning' })),
        el('p', {
          class: 'page__sub',
          text: 'Every chord diagram in the app is drawn for the tuning saved here — on the song sheet and on the gig sheet.'
        }),
        el('div', { class: 'profile__tuning' },
          el('div', { class: 'tuning', role: 'group', 'aria-label': 'Instrument tuning' },
            tuningButton('GCEA', 'GCEA'),
            tuningButton('BARITONE', 'Baritone')),
          el('span', { class: 'tuning__notes', text: tuningNotes(member.tuning) })),
        el('p', { class: 'state-note', text: `Saved to your account: ${member.tuningLabel}` })),

      el('section', { class: 'panel' },
        el('div', { class: 'panel__head' }, el('h2', { text: 'Your songbook' })),
        el('p', {
          class: 'page__sub',
          text: `${plural(songs.length, 'song')} across ${plural(setlists.length, 'gig setlist')} — every sheet is scoped to your account.`
        }),
        el('div', { class: 'row' },
          el('a', { class: 'btn btn--primary', href: '/songs/new', 'data-link': true }, 'Write a new sheet'),
          el('a', { class: 'btn', href: '/songs', 'data-link': true }, 'Open the songbook'),
          el('a', { class: 'btn', href: '/setlists', 'data-link': true }, 'Gig setlists'))),

      el('section', { class: 'panel' },
        el('div', { class: 'panel__head' }, el('h2', { text: 'Sign-in and session' })),
        el('p', {
          class: 'page__sub',
          text: 'Signing in issues a signed JSON Web Token. The browser keeps it in an HttpOnly, SameSite=Lax cookie, and every API request is verified against its signature, issuer and expiry.'
        }),
        el('p', {
          class: 'state-note',
          text: 'Signing out revokes this token on the server, so it cannot be replayed.'
        }))));
}
