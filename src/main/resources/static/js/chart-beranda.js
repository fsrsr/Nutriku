/*
 * Grafik tinggi badan singkat di beranda orang tua (Chart.js).
 * Data dari window.NUTRIKU_BERANDA yang diisi server.
 */
(function () {
  'use strict';
  const d = window.NUTRIKU_BERANDA;
  const kanvas = document.getElementById('grafik-beranda');
  if (!d || !kanvas || typeof Chart === 'undefined') return;
  const formatAngka = new Intl.NumberFormat('id-ID', { maximumFractionDigits: 1 });
  new Chart(kanvas, {
    type: 'line',
    data: {
      labels: d.label,
      datasets: [
        { label: 'Tinggi (cm)', data: d.tinggi, borderColor: '#526C58', backgroundColor: 'rgba(145,173,150,0.15)', tension: 0.3, fill: true },
        { label: 'Batas -2 SD WHO', data: d.minus2Sd, borderColor: '#B44343', borderDash: [5, 5], pointRadius: 0 }
      ]
    },
    options: {
      responsive: true, maintainAspectRatio: false,
      plugins: { legend: { display: false },
        tooltip: { callbacks: { label: function (c) { return c.dataset.label + ': ' + formatAngka.format(c.parsed.y); } } } },
      scales: { y: { ticks: { callback: function (v) { return formatAngka.format(v); } } } }
    }
  });
})();
