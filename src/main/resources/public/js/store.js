/** Signed-in member and instrument tuning: the two pieces of client state every screen reads. */

import { api } from './api.js';

export const TUNING_NOTES = {
  GCEA: 'G · C · E · A',
  BARITONE: 'D · G · B · E'
};

export const state = {
  member: null,
  tuning: 'GCEA',
  tuningLabel: 'GCEA · High-G'
};

const listeners = new Set();

export function subscribe(listener) {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

function notify() {
  for (const listener of listeners) {
    listener(state);
  }
}

export function setMember(member) {
  state.member = member || null;
  if (member) {
    state.tuning = member.tuning || 'GCEA';
    state.tuningLabel = member.tuningLabel || (state.tuning === 'BARITONE' ? 'Baritone · DGBE' : 'GCEA · High-G');
  } else {
    state.tuning = 'GCEA';
    state.tuningLabel = 'GCEA · High-G';
  }
  notify();
}

export function isAuthed() {
  return Boolean(state.member);
}

export function tuningNotes(tuning = state.tuning) {
  return TUNING_NOTES[tuning] || TUNING_NOTES.GCEA;
}

/** Resolve the session server-side. Returns the member, or null when signed out. */
export async function loadSession() {
  try {
    const member = await api.get('/api/auth/me');
    setMember(member);
    return member;
  } catch (error) {
    if (error.status === 401) {
      setMember(null);
      return null;
    }
    throw error;
  }
}

export async function saveTuning(tuning) {
  const result = await api.put('/api/preferences', { tuning });
  state.tuning = result.tuning;
  state.tuningLabel = result.tuningLabel;
  if (state.member) {
    state.member = { ...state.member, tuning: result.tuning, tuningLabel: result.tuningLabel };
  }
  notify();
  return result;
}
