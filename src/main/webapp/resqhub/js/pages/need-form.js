/* need-form.jsp: puts the delivery times chosen in the picker into the form before it is sent. */
(function () {
  'use strict';

  const slots = UI.$('slots'); // e.g. '2026-12-20T10:00,2026-12-21T14:00'
  const picker = SlotPicker.mount(UI.$('slot-picker'), slots.value ? slots.value.split(',') : []);

  UI.$('need-form').addEventListener('submit', (event) => {
    slots.value = picker.get().join(',');
    if (!slots.value) {
      event.preventDefault();
      UI.notice('Add at least one delivery time.', 'error', 'form-message');
      return;
    }
    UI.$('submit-need').disabled = true; // a double click must not publish twice
  });
})();
