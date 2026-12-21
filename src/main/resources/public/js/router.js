/** History router: one shell, real URLs, a guard for every signed-in screen. */

import { el } from './dom.js';
import { isAuthed } from './store.js';
import { navigate, registerNavigator } from './nav.js';
import { setActiveNav, setChromeVisible } from './shell.js';
import * as loginView from './views/login.js';
import * as dashboardView from './views/dashboard.js';
import * as profileView from './views/profile.js';
import * as libraryView from './views/library.js';
import * as songSheetView from './views/songSheet.js';
import * as songEditorView from './views/songEditor.js';
import * as setlistsView from './views/setlists.js';
import * as setlistDetailView from './views/setlistDetail.js';

const PRODUCT = 'Ukulele Orchestra Songbook';

const ROUTES = [
  { name: 'login', pattern: /^\/login$/, title: 'Sign in', isPublic: true, view: loginView.render },
  { name: 'dashboard', pattern: /^\/dashboard$/, title: 'Dashboard', view: dashboardView.render },
  { name: 'profile', pattern: /^\/profile$/, title: 'Profile', view: profileView.render },
  { name: 'songs', pattern: /^\/songs$/, title: 'Songbook', view: libraryView.render },
  { name: 'song-new', pattern: /^\/songs\/new$/, title: 'New song', view: songEditorView.render },
  { name: 'song-edit', pattern: /^\/songs\/([^/]+)\/edit$/, title: 'Edit song', params: ['id'], view: songEditorView.render },
  { name: 'song', pattern: /^\/songs\/([^/]+)$/, title: 'Song sheet', params: ['id'], view: songSheetView.render },
  { name: 'setlists', pattern: /^\/setlists$/, title: 'Setlists', view: setlistsView.render },
  { name: 'setlist', pattern: /^\/setlists\/([^/]+)$/, title: 'Gig setlist', params: ['id'], view: setlistDetailView.render }
];

let renderToken = 0;

export function startRouter() {
  registerNavigator(handleNavigate);
  document.addEventListener('click', onDocumentClick);
  window.addEventListener('popstate', () => {
    render();
  });
  render();
}

function handleNavigate(path, options = {}) {
  const url = new URL(path, window.location.origin);
  if (options.replace) {
    window.history.replaceState({}, '', url.pathname + url.search);
  } else {
    window.history.pushState({}, '', url.pathname + url.search);
  }
  render();
}

function onDocumentClick(event) {
  if (event.defaultPrevented || event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
    return;
  }
  const anchor = event.target instanceof Element ? event.target.closest('a') : null;
  if (!anchor) {
    return;
  }
  const href = anchor.getAttribute('href');
  if (!href || !href.startsWith('/') || anchor.target === '_blank' || anchor.hasAttribute('download')) {
    return;
  }
  event.preventDefault();
  navigate(href);
}

function normalize(path) {
  const trimmed = path.replace(/\/+$/, '');
  return trimmed === '' ? '/' : trimmed;
}

function resolve(path) {
  for (const route of ROUTES) {
    const match = route.pattern.exec(path);
    if (match) {
      const params = {};
      (route.params || []).forEach((name, index) => {
        params[name] = decodeURIComponent(match[index + 1]);
      });
      return { route, params };
    }
  }
  return null;
}

function notFoundView(path) {
  return el('section', { class: 'page' },
    el('div', { class: 'empty' },
      el('h1', { text: 'That page is not part of the songbook' }),
      el('p', { text: `Nothing lives at ${path}. Try the dashboard, your songbook or the gig setlists.` }),
      el('div', { class: 'row' },
        el('a', { class: 'btn btn--primary', href: '/dashboard', 'data-link': true }, 'Dashboard'),
        el('a', { class: 'btn', href: '/songs', 'data-link': true }, 'Songbook'))));
}

function fatalView(error) {
  return el('section', { class: 'page' },
    el('div', { class: 'banner', role: 'alert' },
      el('span', { text: `This screen failed to render — ${error && error.message ? error.message : 'unknown error'}.` }),
      el('div', { class: 'banner__actions' },
        el('button', { class: 'btn btn--sm', type: 'button', onclick: () => render() }, 'Retry'))));
}

async function render() {
  const main = document.getElementById('main');
  if (!main) {
    return;
  }
  const path = normalize(window.location.pathname);

  if (path === '/') {
    navigate(isAuthed() ? '/dashboard' : '/login', { replace: true });
    return;
  }

  const found = resolve(path);
  const authed = isAuthed();

  if (found && found.route.name === 'login' && authed) {
    navigate('/dashboard', { replace: true });
    return;
  }

  if (!found) {
    document.title = `Not found · ${PRODUCT}`;
    setChromeVisible(authed);
    setActiveNav(null);
    main.replaceChildren(notFoundView(path));
    return;
  }

  if (!found.route.isPublic && !authed) {
    navigate(`/login?next=${encodeURIComponent(path)}`, { replace: true });
    return;
  }

  document.title = `${found.route.title} · ${PRODUCT}`;
  setChromeVisible(!found.route.isPublic && authed);
  setActiveNav(found.route.name);

  const token = ++renderToken;
  main.setAttribute('aria-busy', 'true');
  let node;
  try {
    node = await found.route.view({ params: found.params });
  } catch (error) {
    node = fatalView(error);
  }
  if (token !== renderToken) {
    return;
  }
  main.removeAttribute('aria-busy');
  main.replaceChildren(node || el('div'));
  window.scrollTo({ top: 0, left: 0, behavior: 'auto' });
  main.focus({ preventScroll: true });
}
