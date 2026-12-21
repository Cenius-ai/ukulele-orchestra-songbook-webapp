/** Sign-in / create-account card with the demo credential published by the server. */

import { api } from '../api.js';
import { el } from '../dom.js';
import { setMember } from '../store.js';
import { navigate } from '../nav.js';

const EMAIL_PATTERN = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;

/** The platform preview member. Seeded by the startup seeder with the same songbook. */
const PREVIEW_ACCOUNT = { email: 'cenius@cenius.ai', password: 'cenius' };

export async function render() {
  let mode = 'signin';
  let busy = false;
  let demoAccount = null;

  const emailInput = el('input', {
    id: 'email', name: 'email', type: 'email', autocomplete: 'username',
    placeholder: 'you@orchestra.club', required: true, 'aria-describedby': 'email-error'
  });
  const emailError = el('p', { class: 'field-error', id: 'email-error' });

  const nameField = el('div', { class: 'field', hidden: true },
    el('label', { for: 'display-name', text: 'Display name' }),
    el('input', {
      id: 'display-name', name: 'displayName', type: 'text', autocomplete: 'name',
      placeholder: 'Ada Strummer', 'aria-describedby': 'name-error'
    }),
    el('p', { class: 'field-error', id: 'name-error' }));
  const nameInput = nameField.querySelector('input');

  const passwordInput = el('input', {
    id: 'password', name: 'password', type: 'password', autocomplete: 'current-password',
    placeholder: 'At least 8 characters', required: true, 'aria-describedby': 'password-error'
  });
  const passwordError = el('p', { class: 'field-error', id: 'password-error' });

  const showToggle = el('button', {
    class: 'field-with-toggle__btn', type: 'button', 'aria-pressed': 'false',
    'aria-label': 'Show password'
  }, 'Show');
  showToggle.addEventListener('click', () => {
    const showing = passwordInput.type === 'text';
    passwordInput.type = showing ? 'password' : 'text';
    showToggle.textContent = showing ? 'Show' : 'Hide';
    showToggle.setAttribute('aria-pressed', String(!showing));
    showToggle.setAttribute('aria-label', showing ? 'Show password' : 'Hide password');
  });

  const formError = el('p', { class: 'banner', role: 'alert', hidden: true });
  const submitButton = el('button', { class: 'btn btn--primary auth__submit', type: 'submit' }, 'Sign in');

  const tabSignin = el('button', {
    class: 'auth__tab', type: 'button', role: 'tab', 'aria-selected': 'true', 'data-mode': 'signin'
  }, 'Sign in');
  const tabRegister = el('button', {
    class: 'auth__tab', type: 'button', role: 'tab', 'aria-selected': 'false', 'data-mode': 'register'
  }, 'Create account');

  const demoClub = el('p', { class: 'auth__demo-line', text: 'Demo: loading the seeded credential…' });
  const demoRetry = el('p', { class: 'auth__offline', hidden: true },
    el('span', { text: 'Demo credentials unavailable —' }),
    el('button', {
      class: 'btn btn--ghost btn--sm', type: 'button',
      onclick: () => {
        demoRetry.hidden = true;
        demoClub.textContent = 'Demo: loading the seeded credential…';
        loadDemoAccount();
      }
    }, 'retry'));

  const useClubButton = el('button', {
    class: 'btn btn--sm', type: 'button', disabled: true,
    onclick: () => fill(demoAccount)
  }, 'Use demo account');

  const usePreviewButton = el('button', {
    class: 'btn btn--ghost btn--sm', type: 'button',
    onclick: () => fill(PREVIEW_ACCOUNT)
  }, 'Use preview login');

  function fill(account) {
    if (!account) {
      return;
    }
    emailInput.value = account.email;
    passwordInput.value = account.password;
    clearErrors();
    submitButton.focus();
  }

  function clearErrors() {
    emailError.textContent = '';
    passwordError.textContent = '';
    nameErrorText().textContent = '';
    emailInput.removeAttribute('aria-invalid');
    passwordInput.removeAttribute('aria-invalid');
    nameInput.removeAttribute('aria-invalid');
    formError.hidden = true;
    formError.textContent = '';
  }

  function nameErrorText() {
    return nameField.querySelector('.field-error');
  }

  function showFieldError(field, message) {
    if (field === 'email') {
      emailError.textContent = message;
      emailInput.setAttribute('aria-invalid', 'true');
    } else if (field === 'password') {
      passwordError.textContent = message;
      passwordInput.setAttribute('aria-invalid', 'true');
    } else if (field === 'displayName') {
      nameErrorText().textContent = message;
      nameInput.setAttribute('aria-invalid', 'true');
    }
  }

  function showFormError(message) {
    formError.textContent = message;
    formError.hidden = false;
  }

  function setMode(next) {
    mode = next;
    const registering = mode === 'register';
    tabSignin.setAttribute('aria-selected', String(!registering));
    tabRegister.setAttribute('aria-selected', String(registering));
    nameField.hidden = !registering;
    passwordInput.autocomplete = registering ? 'new-password' : 'current-password';
    submitButton.textContent = registering ? 'Create account' : 'Sign in';
    clearErrors();
  }

  tabSignin.addEventListener('click', () => setMode('signin'));
  tabRegister.addEventListener('click', () => setMode('register'));

  async function loadDemoAccount() {
    try {
      demoAccount = await api.get('/api/auth/demo-account');
      demoClub.textContent = `Demo: ${demoAccount.email} / ${demoAccount.password}`;
      useClubButton.disabled = false;
    } catch (error) {
      demoClub.textContent = '';
      demoRetry.hidden = false;
      useClubButton.disabled = true;
    }
  }

  async function submit(event) {
    event.preventDefault();
    if (busy) {
      return;
    }
    clearErrors();
    const email = emailInput.value.trim();
    const password = passwordInput.value;
    const displayName = nameInput.value.trim();

    if (!email) {
      showFieldError('email', 'Enter your email address.');
      emailInput.focus();
      return;
    }
    if (!EMAIL_PATTERN.test(email)) {
      showFieldError('email', "That email address doesn't look right.");
      emailInput.focus();
      return;
    }
    if (!password) {
      showFieldError('password', 'Enter your password.');
      passwordInput.focus();
      return;
    }
    if (mode === 'register') {
      if (displayName.length < 2) {
        showFieldError('displayName', 'Tell us the name your orchestra knows you by.');
        nameInput.focus();
        return;
      }
      if (password.length < 8) {
        showFieldError('password', 'Use at least 8 characters.');
        passwordInput.focus();
        return;
      }
    }

    busy = true;
    submitButton.disabled = true;
    submitButton.textContent = mode === 'register' ? 'Creating account…' : 'Signing in…';
    try {
      const member = mode === 'register'
        ? await api.post('/api/auth/register', { email, password, displayName })
        : await api.post('/api/auth/login', { email, password });
      setMember(member);
      const next = new URLSearchParams(window.location.search).get('next');
      navigate(next && next.startsWith('/') && !next.startsWith('/login') ? next : '/dashboard', { replace: true });
    } catch (error) {
      if (error.status === 401) {
        showFormError('Email or password is incorrect.');
      } else if (error.status === 400 && error.fields && Object.keys(error.fields).length > 0) {
        Object.entries(error.fields).forEach(([field, message]) => showFieldError(field, message));
        showFormError(error.message);
      } else {
        showFormError(error.message || 'Something went wrong. Please try again.');
      }
      busy = false;
      submitButton.disabled = false;
      submitButton.textContent = mode === 'register' ? 'Create account' : 'Sign in';
    }
  }

  const form = el('form', { class: 'auth__form', novalidate: true, onsubmit: submit },
    el('div', { class: 'field' },
      el('label', { for: 'email', text: 'Email' }),
      emailInput,
      emailError),
    nameField,
    el('div', { class: 'field' },
      el('label', { for: 'password', text: 'Password' }),
      el('div', { class: 'field-with-toggle' }, passwordInput, showToggle),
      passwordError),
    formError,
    submitButton);

  const card = el('div', { class: 'auth__card' },
    el('div', { class: 'auth__brand' },
      el('span', { class: 'auth__wordmark', text: 'Ukulele Orchestra Songbook' }),
      el('h1', { text: 'Play from the right shapes' }),
      el('p', { class: 'auth__sub', text: 'Chord sheets, tunings and gig setlists for the whole orchestra. Sign in to your songbook.' })),
    el('div', { class: 'auth__tabs', role: 'tablist', 'aria-label': 'Sign in or create an account' }, tabSignin, tabRegister),
    form,
    el('div', { class: 'auth__demo' },
      demoClub,
      el('div', { class: 'auth__demo-actions' }, useClubButton),
      el('p', { class: 'auth__demo-line', text: 'Demo: cenius@cenius.ai / cenius' }),
      el('div', { class: 'auth__demo-actions' }, usePreviewButton),
      demoRetry),
    el('p', { class: 'auth__footnote', text: 'Demo accounts are seeded for preview and evaluation — remove them before a production deploy.' }));

  loadDemoAccount();

  return el('section', { class: 'auth' }, card);
}
