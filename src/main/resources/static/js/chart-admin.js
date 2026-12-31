/*
 * Grafik donat distribusi status gizi di dashboard kader (Chart.js).
 * Angka dibaca dari atribut data-* pada canvas.
 */
(function () {
  'use strict';
  const kanvas = document.getElementById('grafik-admin');
  if (!kanvas || typeof Chart === 'undefined') return;
  const d = kanvas.dataset;
  new Chart(kanvas, {
    type: 'doughnut',
    data: {
      labels: ['Normal', 'Waspada', 'Berisiko'],
      datasets: [{ data: [Number(d.normal), Number(d.waspada), Number(d.berisiko)],
        backgroundColor: ['#397B57', '#E9A88F', '#B44343'], borderWidth: 0 }]
    },
    options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'bottom' } } }
  });
})();
