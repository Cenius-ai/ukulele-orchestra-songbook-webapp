/** Shared region states: error with retry, empty, missing resource, skeletons. */

import { el } from '../dom.js';
import { rerender } from '../nav.js';

export function errorPanel(error, { onRetry = rerender, title = 'We could not load this screen' } = {}) {
  const message = error && error.message ? error.message : 'Something went wrong. Please try again.';
  return el('section', { class: 'page' },
    el('div', { class: 'banner', role: 'alert' },
      el('span', { text: `${title} — ${message}` }),
      el('div', { class: 'banner__actions' },
        el('button', { class: 'btn btn--sm', type: 'button', onclick: onRetry }, 'Retry'))));
}

export function missingPanel(message, href, label) {
  return el('section', { class: 'page' },
    el('div', { class: 'empty' },
      el('h1', { text: 'Not in this songbook' }),
      el('p', { text: message }),
      el('a', { class: 'btn btn--primary', href, 'data-link': true }, label)));
}

export function emptyPanel({ title, body, actions = [] }) {
  return el('div', { class: 'empty' },
    el('h2', { text: title }),
    el('p', { text: body }),
    actions.length ? el('div', { class: 'row' }, ...actions) : null);
}

export function skeletonCards(count = 6) {
  return el('div', { class: 'library__grid', 'aria-hidden': 'true' },
    ...Array.from({ length: count }, () => el('div', { class: 'skeleton skeleton--card' })));
}

export function skeletonRows(count = 4) {
  return el('div', { class: 'stack', 'aria-hidden': 'true' },
    ...Array.from({ length: count }, () => el('div', { class: 'skeleton skeleton--row' })));
}
