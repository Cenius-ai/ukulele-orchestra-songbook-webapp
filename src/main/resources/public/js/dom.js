/**
 * Small DOM toolkit. Everything that carries user text goes through textContent or
 * document.createTextNode, so member-written titles and lyrics are always treated as data.
 */

const SVG_NS = 'http://www.w3.org/2000/svg';

const ICON_PATHS = {
  plus: 'M12 5v14M5 12h14',
  search: 'M10.5 4a6.5 6.5 0 1 0 0 13 6.5 6.5 0 0 0 0-13Zm4.9 11.4L20 20',
  trash: 'M4 7h16M9 7V5h6v2m-8 0 1 13h8l1-13',
  up: 'M12 19V5M6 11l6-6 6 6',
  down: 'M12 5v14M6 13l6 6 6-6',
  print: 'M7 8V4h10v4M7 18H5v-7h14v7h-2M7 14h10v6H7z',
  back: 'M19 12H5M11 6l-6 6 6 6',
  tune: 'M4 7h9M17 7h3M4 17h4M12 17h8M13 5v4M8 15v4'
};

/**
 * Create an element. Text is always assigned with textContent, so no data can become markup:
 * this toolkit deliberately has no markup-injection entry point. Nested nodes are appended as
 * nodes and strings become text nodes.
 */
export function el(tag, attrs = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(attrs || {})) {
    if (value === null || value === undefined || value === false) {
      continue;
    }
    if (key === 'class') {
      node.className = value;
    } else if (key === 'text') {
      node.textContent = String(value);
    } else if (key === 'dataset') {
      Object.assign(node.dataset, value);
    } else if (key.startsWith('on') && typeof value === 'function') {
      node.addEventListener(key.slice(2).toLowerCase(), value);
    } else if (value === true) {
      node.setAttribute(key, '');
    } else {
      node.setAttribute(key, String(value));
    }
  }
  append(node, children);
  return node;
}

function append(node, children) {
  for (const child of children.flat(4)) {
    if (child === null || child === undefined || child === false || child === '') {
      continue;
    }
    node.append(child instanceof Node ? child : document.createTextNode(String(child)));
  }
}

export function svg(tag, attrs = {}, ...children) {
  const node = document.createElementNS(SVG_NS, tag);
  for (const [key, value] of Object.entries(attrs || {})) {
    if (value === null || value === undefined || value === false) {
      continue;
    }
    node.setAttribute(key, String(value));
  }
  append(node, children);
  return node;
}

export function icon(name, size = 16) {
  const path = ICON_PATHS[name] || ICON_PATHS.plus;
  return svg('svg', {
    viewBox: '0 0 24 24', width: size, height: size, 'aria-hidden': 'true', focusable: 'false',
    fill: 'none', stroke: 'currentColor', 'stroke-width': '1.8', 'stroke-linecap': 'round',
    'stroke-linejoin': 'round'
  }, svg('path', { d: path }));
}

export function initials(name) {
  const parts = String(name || '').trim().split(/\s+/).filter(Boolean);
  if (parts.length === 0) {
    return '?';
  }
  if (parts.length === 1) {
    return parts[0].slice(0, 2).toUpperCase();
  }
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
}

function asDate(value) {
  if (!value) {
    return null;
  }
  const text = String(value);
  if (/^\d{4}-\d{2}-\d{2}$/.test(text)) {
    const [year, month, day] = text.split('-').map(Number);
    return new Date(year, month - 1, day);
  }
  const parsed = new Date(text);
  return Number.isNaN(parsed.getTime()) ? null : parsed;
}

/** Weekday + date, e.g. "Fri 13 Jun 2025". Date-only values are read in local time. */
export function formatDate(value, { withYear = true } = {}) {
  const date = asDate(value);
  if (!date) {
    return '';
  }
  return new Intl.DateTimeFormat('en-GB', {
    weekday: 'short', day: 'numeric', month: 'short',
    year: withYear ? 'numeric' : undefined
  }).format(date);
}

export function formatIsoDay(value) {
  const date = asDate(value);
  if (!date) {
    return '';
  }
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
}

export function todayIso() {
  return formatIsoDay(new Date());
}

/** Humanised "when", clamped so it never reads "-1 days ago". */
export function relativeTime(value) {
  const date = asDate(value);
  if (!date) {
    return '';
  }
  const diffMs = Date.now() - date.getTime();
  const minutes = Math.round(diffMs / 60000);
  if (minutes < 1) {
    return 'just now';
  }
  if (minutes < 60) {
    return `${minutes} min ago`;
  }
  const hours = Math.round(minutes / 60);
  if (hours < 24) {
    return `${hours} h ago`;
  }
  const days = Math.round(hours / 24);
  if (days === 1) {
    return 'yesterday';
  }
  if (days < 7) {
    return `${days} days ago`;
  }
  return formatDate(date, { withYear: false });
}

export function greetingForNow(date = new Date()) {
  const hour = date.getHours();
  if (hour < 12) {
    return 'Good morning';
  }
  if (hour < 18) {
    return 'Good afternoon';
  }
  return 'Good evening';
}

export function debounce(fn, wait = 220) {
  let timer = null;
  const wrapped = (...args) => {
    window.clearTimeout(timer);
    timer = window.setTimeout(() => fn(...args), wait);
  };
  wrapped.cancel = () => window.clearTimeout(timer);
  return wrapped;
}

/** Native confirm keeps the destructive path keyboard-accessible without a bespoke dialog. */
export function confirmAction(message) {
  return window.confirm(message);
}

export function toast(message, kind = 'info') {
  const host = document.getElementById('toasts');
  if (!host) {
    return;
  }
  const node = el('div', { class: kind === 'error' ? 'toast toast--error' : 'toast', role: 'status', text: message });
  host.append(node);
  window.setTimeout(() => node.remove(), 4200);
}

export function plural(count, singular, pluralForm = `${singular}s`) {
  return `${count} ${count === 1 ? singular : pluralForm}`;
}
