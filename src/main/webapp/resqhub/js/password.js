/* login.jsp, register.jsp: an eye button inside every .password field that shows or hides the password. */
(function () {
  'use strict';

  const EYE = '<svg viewBox="0 0 24 24" aria-hidden="true">'
    + '<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>';

  const EYE_OFF = '<svg viewBox="0 0 24 24" aria-hidden="true">'
    + '<path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94'
    + 'M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19'
    + 'm-6.72-1.07a3 3 0 1 1-4.24-4.24"/><path d="M1 1l22 22"/></svg>';

  document.querySelectorAll('.password').forEach((field) => {
    const input = field.querySelector('input');
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'password__toggle';

    function show(visible) {
      input.type = visible ? 'text' : 'password';
      button.innerHTML = visible ? EYE_OFF : EYE;
      button.setAttribute('aria-label', visible ? 'Hide password' : 'Show password');
    }

    button.addEventListener('click', () => {
      show(input.type === 'password');
      input.focus();
    });

    // Hide it again on submit, so the browser treats the value as a password (and offers to save it)
    input.form.addEventListener('submit', () => show(false));

    show(false);
    field.appendChild(button);
  });
})();
