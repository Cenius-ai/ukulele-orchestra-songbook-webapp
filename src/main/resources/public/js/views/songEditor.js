/** Song editor: bracket body with a live preview, inline field errors, confirm-guarded delete. */

import { api } from '../api.js';
import { confirmAction, el, toast } from '../dom.js';
import { state } from '../store.js';
import { navigate } from '../nav.js';
import { errorPanel, missingPanel } from './states.js';
import { KEY_CHOICES } from '../sheet/transpose.js';
import { chordTokens } from '../sheet/parseBracket.js';
import { renderChordLegend, renderSheet } from '../sheet/renderSheet.js';
import { tuningInfo } from '../sheet/chordShapes.js';

const EXAMPLE_SHEET = '[C]Twinkle, twinkle, [F]little [C]star,\n[F]How I [C]wonder [G7]what you [C]are.';

export async function render({ params }) {
  const editing = Boolean(params && params.id);
  let song = null;

  if (editing) {
    try {
      song = await api.get(`/api/songs/${encodeURIComponent(params.id)}`);
    } catch (error) {
      if (error.status === 404) {
        return missingPanel('That song is not in your songbook — it may have been deleted.', '/songs', 'Back to the songbook');
      }
      return errorPanel(error, { title: 'This sheet could not open in the editor' });
    }
  }

  let busy = false;

  const titleInput = el('input', { id: 'title', name: 'title', type: 'text', maxlength: '120', required: true, autocomplete: 'off' });
  const titleError = el('p', { class: 'field-error', id: 'title-error' });

  const artistInput = el('input', { id: 'artist', name: 'artist', type: 'text', maxlength: '120', autocomplete: 'off', placeholder: 'Traditional' });
  const artistError = el('p', { class: 'field-error' });

  const keySelect = el('select', { id: 'originalKey', name: 'originalKey' },
    ...KEY_CHOICES.map((key) => el('option', { value: key }, key)));
  const keyError = el('p', { class: 'field-error' });

  const tempoInput = el('input', { id: 'tempoBpm', name: 'tempoBpm', type: 'number', min: '30', max: '240', step: '1', inputmode: 'numeric' });
  const tempoError = el('p', { class: 'field-error' });

  const strumInput = el('input', { id: 'strummingPattern', name: 'strummingPattern', type: 'text', maxlength: '64', placeholder: 'D DU UDU' });
  const strumError = el('p', { class: 'field-error' });

  const sheetError = el('p', { class: 'field-error' });

  const sheetInput = el('textarea', {
    id: 'sheetBody', name: 'sheetBody', rows: '12', spellcheck: 'false',
    placeholder: EXAMPLE_SHEET
  });

  titleInput.value = song ? song.title : '';
  artistInput.value = song ? song.artist : '';
  keySelect.value = song ? song.originalKey : 'C';
  tempoInput.value = String(song ? song.tempoBpm : 90);
  strumInput.value = song ? song.strummingPattern : 'D DU UDU';
  sheetInput.value = song ? song.sheetBody : EXAMPLE_SHEET;

  const previewHost = el('div', { class: 'editor__preview' });

  function updatePreview() {
    const body = sheetInput.value;
    const chords = chordTokens(body);
    previewHost.replaceChildren(
      el('div', { class: 'editor__preview-head' },
        el('h2', { text: 'Live preview' }),
        el('span', { class: 'chip chip--tuning', text: state.tuningLabel })),
      chords.length
        ? renderChordLegend(chords.slice(0, 14), state.tuning)
        : el('p', { class: 'editor__preview-note', text: 'No chord tokens yet — write [C] before a word to place its diagram.' }),
      renderSheet(body, state.tuning));
  }

  function clearErrors() {
    for (const node of [titleError, artistError, keyError, tempoError, strumError, sheetError]) {
      node.textContent = '';
    }
    for (const input of [titleInput, artistInput, keySelect, tempoInput, strumInput, sheetInput]) {
      input.removeAttribute('aria-invalid');
    }
    saveBanner.hidden = true;
  }

  function showFieldError(field, message) {
    const map = {
      title: [titleInput, titleError],
      artist: [artistInput, artistError],
      originalKey: [keySelect, keyError],
      tempoBpm: [tempoInput, tempoError],
      strummingPattern: [strumInput, strumError],
      sheetBody: [sheetInput, sheetError]
    };
    const entry = map[field];
    if (!entry) {
      return;
    }
    entry[1].textContent = message;
    entry[0].setAttribute('aria-invalid', 'true');
  }

  const saveButton = el('button', { class: 'btn btn--primary', type: 'submit' }, editing ? 'Save changes' : 'Create song');
  const saveBanner = el('p', { class: 'banner', role: 'alert', hidden: true });

  async function submit(event) {
    event.preventDefault();
    if (busy) {
      return;
    }
    clearErrors();

    const payload = {
      title: titleInput.value.trim(),
      artist: artistInput.value.trim(),
      originalKey: keySelect.value,
      sheetBody: sheetInput.value,
      strummingPattern: strumInput.value.trim(),
      tempoBpm: Number.parseInt(tempoInput.value, 10) || 90
    };

    if (!payload.title) {
      showFieldError('title', 'Give the song a title.');
      titleInput.focus();
      return;
    }

    busy = true;
    saveButton.disabled = true;
    saveButton.textContent = editing ? 'Saving…' : 'Creating…';
    try {
      const saved = editing
        ? await api.put(`/api/songs/${encodeURIComponent(song.id)}`, payload)
        : await api.post('/api/songs', payload);
      toast(editing ? 'Song saved.' : `“${saved.title}” added to your songbook.`);
      navigate(`/songs/${saved.id}`);
    } catch (error) {
      if (error.status === 400 && error.fields) {
        Object.entries(error.fields).forEach(([field, message]) => showFieldError(field, message));
      }
      saveBanner.textContent = error.message || 'The song could not be saved. Your text is still here — retry when ready.';
      saveBanner.hidden = false;
      busy = false;
      saveButton.disabled = false;
      saveButton.textContent = editing ? 'Save changes' : 'Create song';
    }
  }

  async function remove() {
    if (!confirmAction(`Delete “${song.title}”? It will also be removed from any setlist that uses it.`)) {
      return;
    }
    try {
      await api.remove(`/api/songs/${encodeURIComponent(song.id)}`);
      toast(`Deleted “${song.title}”.`);
      navigate('/songs');
    } catch (error) {
      toast(error.message || 'The song could not be deleted.', 'error');
    }
  }

  sheetInput.addEventListener('input', updatePreview);
  updatePreview();

  const actions = el('div', { class: 'editor__actions' },
    saveButton,
    el('a', {
      class: 'btn btn--ghost', href: editing ? `/songs/${song.id}` : '/songs', 'data-link': true
    }, 'Cancel'),
    editing
      ? el('button', { class: 'btn btn--danger spacer', type: 'button', onclick: remove }, 'Delete song')
      : null);

  return el('section', { class: 'editor' },
    el('a', {
      class: 'backlink', href: editing ? `/songs/${song.id}` : '/songs', 'data-link': true
    }, editing ? '← Back to the sheet' : '← Back to the songbook'),
    el('header', { class: 'page__head' },
      el('span', { class: 'ghost-numeral', 'aria-hidden': 'true' }, editing ? '04' : '03'),
      el('p', { class: 'eyebrow', text: editing ? 'Edit song sheet' : 'New song sheet' }),
      el('h1', { text: editing ? `Edit “${song.title}”` : 'Write a new song sheet' }),
      el('p', {
        class: 'page__sub',
        text: `Chords go in square brackets before the syllable: [C]Twinkle [F]twinkle. Diagrams render for ${tuningInfo(state.tuning).label}.`
      })),
    el('div', { class: 'editor__layout' },
      el('form', { class: 'editor__form', novalidate: true, onsubmit: submit },
        el('div', { class: 'field' },
          el('label', { for: 'title', text: 'Title' }),
          titleInput,
          titleError),
        el('div', { class: 'editor__row' },
          el('div', { class: 'field' },
            el('label', { for: 'artist', text: 'Artist' }),
            artistInput,
            artistError),
          el('div', { class: 'field' },
            el('label', { for: 'originalKey', text: 'Original key' }),
            keySelect,
            keyError)),
        el('div', { class: 'editor__row' },
          el('div', { class: 'field' },
            el('label', { for: 'tempoBpm', text: 'Tempo (bpm)' }),
            tempoInput,
            tempoError),
          el('div', { class: 'field' },
            el('label', { for: 'strummingPattern', text: 'Strumming pattern' }),
            strumInput,
            strumError)),
        el('div', { class: 'field' },
          el('label', { for: 'sheetBody', text: 'Chord body (bracket notation)' }),
          sheetInput,
          sheetError,
          el('p', { class: 'editor__hint' }, 'Write ', el('code', { text: '[C]' }), ' before the word where the chord changes. Every [ needs a matching ].')),
        saveBanner,
        actions),
      previewHost));
}
