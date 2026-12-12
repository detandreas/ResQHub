/* index.jsp: filters the needs on the page by search, category and disaster. */
(function () {
  'use strict';

  const form = UI.$('filters');
  const search = UI.$('search');
  const category = UI.$('category');
  const disaster = UI.$('disaster');
  const cards = [...document.querySelectorAll('#results .card')];

  const matches = (card) =>
    (category.value === 'All' || card.dataset.category === category.value) &&
    (disaster.value === 'All' || card.dataset.disaster === disaster.value) &&
    card.textContent.toLowerCase().includes(search.value.trim().toLowerCase());

  function render() {
    cards.forEach((card) => { card.hidden = !matches(card); });

    const shown = cards.filter((card) => !card.hidden).length;
    UI.$('result-count').textContent = `Showing ${shown} of ${UI.plural(cards.length, 'need', 'needs')}`;
    UI.$('no-results').hidden = shown > 0;
  }

  form.addEventListener('submit', (event) => event.preventDefault());
  search.addEventListener('input', render);
  category.addEventListener('change', render);
  disaster.addEventListener('change', render);
  render();
})();
