/** Gig setlists: create, rename, open and delete; each row carries its song count. */

import { api } from '../api.js';
import { confirmAction, el, formatDate, plural, toast, todayIso } from '../dom.js';
import { state } from '../store.js';
import { navigate } from '../nav.js';
import { emptyPanel, skeletonRows } from './states.js';

function newSetlistForm(onCreated) {
  let busy = false;

  const nameInput = el('input', { id: 'setlist-name', name: 'name', type: 'text', maxlength: '80', required: true, placeholder: 'Friday Club Night' });
  const nameError = el('p', { class: 'field-error' });
  const dateInput = el('input', { id: 'setlist-date', name: 'gigDate', type: 'date', value: todayIso() });
  const dateError = el('p', { class: 'field-error' });
  const venueInput = el('input', { id: 'setlist-venue', name: 'venue', type: 'text', maxlength: '120', placeholder: 'The Bandstand, Victoria Park' });
  const notesInput = el('input', { id: 'setlist-notes', name: 'notes', type: 'text', maxlength: '500', placeholder: 'Sound check 6:30, on at 7' });
  const banner = el('p', { class: 'banner', role: 'alert', hidden: true });
  const submit = el('button', { class: 'btn btn--primary', type: 'submit' }, 'Create setlist');

  async function onSubmit(event) {
    event.preventDefault();
    if (busy) {
      return;
    }
    nameError.textContent = '';
    dateError.textContent = '';
    banner.hidden = true;
    const payload = {
      name: nameInput.value.trim(),
      gigDate: dateInput.value || '',
      venue: venueInput.value.trim(),
      notes: notesInput.value.trim()
    };
    if (!payload.name) {
      nameError.textContent = 'Name the gig or set.';
      nameInput.focus();
      return;
    }
    busy = true;
    submit.disabled = true;
    submit.textContent = 'Creating…';
    try {
      const created = await api.post('/api/setlists', payload);
      toast(`“${created.name}” created.`);
      nameInput.value = '';
      venueInput.value = '';
      notesInput.value = '';
      onCreated(created);
    } catch (error) {
      if (error.status === 400 && error.fields) {
        if (error.fields.name) {
          nameError.textContent = error.fields.name;
        }
        if (error.fields.gigDate) {
          dateError.textContent = error.fields.gigDate;
        }
      }
      banner.textContent = error.message || 'The setlist could not be created.';
      banner.hidden = false;
    } finally {
      busy = false;
      submit.disabled = false;
      submit.textContent = 'Create setlist';
    }
  }

  return el('form', { class: 'setlist-new', novalidate: true, onsubmit: onSubmit },
    el('div', { class: 'field setlist-new__wide' },
      el('label', { for: 'setlist-name', text: 'New setlist name' }),
      nameInput,
      nameError),
    el('div', { class: 'field' },
      el('label', { for: 'setlist-date', text: 'Gig date' }),
      dateInput,
      dateError),
    el('div', { class: 'field' },
      el('label', { for: 'setlist-venue', text: 'Venue' }),
      venueInput),
    el('div', { class: 'field setlist-new__wide' },
      el('label', { for: 'setlist-notes', text: 'Notes' }),
      notesInput),
    banner,
    el('div', { class: 'setlist-new__actions' }, submit));
}

function editRow(setlist, onSaved, onCancel) {
  let busy = false;
  const nameInput = el('input', { type: 'text', maxlength: '80', value: setlist.name, 'aria-label': 'Setlist name' });
  const dateInput = el('input', { type: 'date', value: setlist.gigDate || '', 'aria-label': 'Gig date' });
  const venueInput = el('input', { type: 'text', maxlength: '120', value: setlist.venue || '', 'aria-label': 'Venue' });
  const notesInput = el('input', { type: 'text', maxlength: '500', value: setlist.notes || '', 'aria-label': 'Notes' });
  const banner = el('p', { class: 'banner', role: 'alert', hidden: true });
  const save = el('button', { class: 'btn btn--primary btn--sm', type: 'submit' }, 'Save');

  async function onSubmit(event) {
    event.preventDefault();
    if (busy) {
      return;
    }
    busy = true;
    save.disabled = true;
    try {
      await api.put(`/api/setlists/${encodeURIComponent(setlist.id)}`, {
        name: nameInput.value.trim(),
        gigDate: dateInput.value || '',
        venue: venueInput.value.trim(),
        notes: notesInput.value.trim()
      });
      toast('Setlist updated.');
      onSaved();
    } catch (error) {
      banner.textContent = error.message || 'The setlist could not be saved.';
      banner.hidden = false;
      busy = false;
      save.disabled = false;
    }
  }

  return el('form', { class: 'setlist-edit', novalidate: true, onsubmit: onSubmit },
    el('div', { class: 'field setlist-edit__wide' },
      el('label', { text: 'Setlist name' }),
      nameInput),
    el('div', { class: 'field' },
      el('label', { text: 'Gig date' }),
      dateInput),
    el('div', { class: 'field' },
      el('label', { text: 'Venue' }),
      venueInput),
    el('div', { class: 'field setlist-edit__wide' },
      el('label', { text: 'Notes' }),
      notesInput),
    banner,
    el('div', { class: 'setlist-edit__wide row' },
      save,
      el('button', { class: 'btn btn--ghost btn--sm', type: 'button', onclick: onCancel }, 'Cancel')));
}

export async function render() {
  const rowsHost = el('div', {}, skeletonRows(3));

  async function load() {
    rowsHost.replaceChildren(skeletonRows(3));
    try {
      const setlists = await api.get('/api/setlists');
      if (setlists.length === 0) {
        rowsHost.replaceChildren(emptyPanel({
          title: 'No gig setlists yet',
          body: 'Create your first gig setlist above, then add songs from your songbook and move each one into a singable key.',
          actions: [el('a', { class: 'btn', href: '/songs', 'data-link': true }, 'Browse the songbook')]
        }));
        return;
      }
      const list = el('ul', { class: 'setlist-rows' });
      for (const setlist of setlists) {
        list.append(rowFor(setlist));
      }
      rowsHost.replaceChildren(list);
    } catch (error) {
      rowsHost.replaceChildren(el('div', { class: 'banner', role: 'alert' },
        el('span', { text: `The setlists could not load — ${error.message || 'unknown error'}.` }),
        el('div', { class: 'banner__actions' },
          el('button', { class: 'btn btn--sm', type: 'button', onclick: load }, 'Retry'))));
    }
  }

  async function removeSetlist(setlist) {
    if (!confirmAction(`Delete “${setlist.name}” and its ${plural(setlist.itemCount, 'item')}?`)) {
      return;
    }
    try {
      await api.remove(`/api/setlists/${encodeURIComponent(setlist.id)}`);
      toast(`Deleted “${setlist.name}”.`);
      await load();
    } catch (error) {
      toast(error.message || 'The setlist could not be deleted.', 'error');
    }
  }

  function rowFor(setlist) {
    const row = el('li', { class: 'setlist-row' });
    const isUpcoming = setlist.gigDate && setlist.gigDate >= todayIso();

    const view = () => {
      row.replaceChildren(
        el('span', {
          class: isUpcoming ? 'setlist-row__date setlist-row__date--open' : 'setlist-row__date',
          text: setlist.gigDate ? formatDate(setlist.gigDate) : 'No date yet'
        }),
        el('span', { class: 'setlist-row__main' },
          el('span', { class: 'setlist-row__name', text: setlist.name }),
          setlist.venue ? el('span', { class: 'setlist-row__venue', text: setlist.venue }) : null),
        el('span', { class: 'setlist-row__count' },
          el('strong', { text: String(setlist.itemCount) }),
          setlist.itemCount === 1 ? ' song' : ' songs'),
        el('span', { class: 'setlist-row__actions' },
          el('button', {
            class: 'btn btn--sm btn--primary', type: 'button',
            onclick: () => navigate(`/setlists/${setlist.id}`)
          }, 'Open'),
          el('button', {
            class: 'btn btn--sm',
            type: 'button',
            onclick: () => {
              const form = editRow(setlist, () => load(), () => view());
              row.replaceChildren(form);
              const first = form.querySelector('input');
              if (first) {
                first.focus();
              }
            }
          }, 'Rename'),
          el('button', {
            class: 'btn btn--sm btn--danger', type: 'button', onclick: () => removeSetlist(setlist)
          }, 'Delete')));
    };

    view();
    return row;
  }

  const page = el('section', { class: 'setlists' },
    el('header', { class: 'page__head' },
      el('span', { class: 'ghost-numeral', 'aria-hidden': 'true' }, '03'),
      el('p', { class: 'eyebrow', text: 'Gig book' }),
      el('div', { class: 'page__head-row' },
        el('h1', { text: 'Setlists for the next gig' }),
        el('div', { class: 'page__actions' },
          el('span', { class: 'chip chip--tuning', text: state.tuningLabel }))),
      el('p', {
        class: 'page__sub',
        text: 'Build the running order, then open a setlist to shift each song into a singable key and print the gig sheet.'
      })),
    newSetlistForm(async (created) => {
      await load();
      navigate(`/setlists/${created.id}`);
    }),
    rowsHost);

  await load();
  return page;
}
