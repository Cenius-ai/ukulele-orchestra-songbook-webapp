/** App chrome: member identity, the tuning switch and sign out. */

import { api } from './api.js';
import { initials, toast } from './dom.js';
import { navigate, rerender } from './nav.js';
import { isAuthed, saveTuning, setMember, state, subscribe, tuningNotes } from './store.js';
import { openPalette } from './palette.js';

let topbar = null;
let tuningButtons = [];
let notesLabel = null;
let initialsChip = null;
let nameChip = null;

export function initShell() {
  topbar = document.getElementById('topbar');
  tuningButtons = Array.from(document.querySelectorAll('.tuning__btn'));
  notesLabel = document.getElementById('tuning-notes');
  initialsChip = document.getElementById('member-initials');
  nameChip = document.getElementById('member-name');
  const signout = document.getElementById('signout');
  const paletteTrigger = document.getElementById('palette-open');

  tuningButtons.forEach((button) => {
    button.addEventListener('click', async () => {
      const tuning = button.dataset.tuning;
      if (!tuning || tuning === state.tuning) {
        return;
      }
      tuningButtons.forEach((other) => {
        other.disabled = true;
      });
      try {
        await saveTuning(tuning);
        toast(`Tuning set to ${state.tuningLabel}.`);
        rerender();
      } catch (error) {
        toast(error.message || 'The tuning preference could not be saved.', 'error');
      } finally {
        tuningButtons.forEach((other) => {
          other.disabled = false;
        });
      }
    });
  });

  if (signout) {
    signout.addEventListener('click', async () => {
      try {
        await api.post('/api/auth/logout');
      } catch (error) {
        toast('Signed out locally — the server could not be reached.', 'error');
      }
      setMember(null);
      navigate('/login', { replace: true });
    });
  }

  if (paletteTrigger) {
    paletteTrigger.addEventListener('click', () => openPalette());
  }

  subscribe(renderChrome);
  renderChrome();
}

export function renderChrome() {
  if (!topbar) {
    return;
  }
  const authed = isAuthed();
  if (!authed) {
    topbar.hidden = true;
    return;
  }
  initialsChip.textContent = initials(state.member.displayName);
  nameChip.textContent = state.member.displayName;
  notesLabel.textContent = tuningNotes(state.tuning);
  tuningButtons.forEach((button) => {
    button.setAttribute('aria-pressed', String(button.dataset.tuning === state.tuning));
  });
}

/** The app shell owns the top bar; the login screen renders without it. */
export function setChromeVisible(visible) {
  if (!topbar) {
    return;
  }
  topbar.hidden = !visible;
  if (visible) {
    renderChrome();
  }
}

const NAV_KEYS = {
  dashboard: 'dashboard',
  profile: 'profile',
  songs: 'songs',
  'song-new': 'songs',
  song: 'songs',
  'song-edit': 'songs',
  setlists: 'setlists',
  setlist: 'setlists'
};

export function setActiveNav(routeName) {
  const activeKey = NAV_KEYS[routeName] || null;
  document.querySelectorAll('.topnav a').forEach((link) => {
    if (activeKey && link.dataset.nav === activeKey) {
      link.setAttribute('aria-current', 'page');
    } else {
      link.removeAttribute('aria-current');
    }
  });
}
