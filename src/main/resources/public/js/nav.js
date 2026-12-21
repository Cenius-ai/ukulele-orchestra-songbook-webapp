/** Navigation helper so views can route without importing the router (no import cycles). */

let navigatorFn = null;

export function registerNavigator(fn) {
  navigatorFn = fn;
}

export function navigate(path, options = {}) {
  if (navigatorFn) {
    navigatorFn(path, options);
    return;
  }
  window.location.assign(path);
}

/** Re-render the current URL in place (used by Retry buttons and after a preference change). */
export function rerender() {
  navigate(window.location.pathname + window.location.search, { replace: true });
}
