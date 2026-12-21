/** Boot: chrome first, session second, routes last — so a reload never flashes the wrong screen. */

import { el, toast } from './dom.js';
import { loadSession } from './store.js';
import { initShell } from './shell.js';
import { initPalette } from './palette.js';
import { startRouter } from './router.js';

async function boot() {
  initShell();
  initPalette();

  try {
    await loadSession();
  } catch (error) {
    toast('The songbook server is not reachable — showing the sign-in card.', 'error');
  }

  startRouter();
}

boot().catch((error) => {
  const main = document.getElementById('main');
  if (main) {
    main.replaceChildren(el('section', { class: 'page' },
      el('div', { class: 'banner', role: 'alert' },
        el('span', { text: `The songbook could not start — ${error && error.message ? error.message : 'unknown error'}.` }),
        el('div', { class: 'banner__actions' },
          el('button', {
            class: 'btn btn--sm', type: 'button', onclick: () => window.location.reload()
          }, 'Reload')))));
  }
});
