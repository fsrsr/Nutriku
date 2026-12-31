/*
 * Grafik laporan pertumbuhan (Chart.js). Data dari window.NUTRIKU_LAPORAN yang diisi server.
 * Tinggi anak dengan garis median dan -2 SD WHO; berat anak memakai sumbu kanan jika digabung.
 */
(function () {
  'use strict';
  const d = window.NUTRIKU_LAPORAN;
  const kanvas = document.getElementById('grafik-laporan');
  if (!d || !kanvas || typeof Chart === 'undefined') return;

  const adaTinggi = d.tinggi.length > 0;
  const adaBerat = d.berat.length > 0;
  const gabung = adaTinggi && adaBerat;
  const datasets = [];

  if (adaTinggi) {
    datasets.push({ label: 'Tinggi Anak (cm)', data: d.tinggi, borderColor: '#526C58',
      backgroundColor: 'rgba(145,173,150,0.15)', tension: 0.3, fill: !gabung, yAxisID: 'y' });
    datasets.push({ label: 'Median WHO (cm)', data: d.median, borderColor: '#8A8F98',
      borderDash: [2, 4], pointRadius: 0, yAxisID: 'y' });
    datasets.push({ label: 'Batas -2 SD WHO (cm)', data: d.minus2Sd, borderColor: '#B44343',
      borderDash: [5, 5], pointRadius: 0, yAxisID: 'y' });
  }
  if (adaBerat) {
    datasets.push({ label: 'Berat Anak (kg)', data: d.berat, borderColor: '#914A59',
      backgroundColor: 'rgba(199,127,139,0.15)', tension: 0.3, fill: !gabung,
      yAxisID: gabung ? 'y1' : 'y' });
  }

  const formatAngka = new Intl.NumberFormat('id-ID', { maximumFractionDigits: 1 });
  const scales = { y: { title: { display: true, text: adaTinggi ? 'cm' : 'kg' }, ticks: { callback: function (v) { return formatAngka.format(v); } } } };
  if (gabung) {
    scales.y1 = { position: 'right', grid: { drawOnChartArea: false }, title: { display: true, text: 'kg' },
      ticks: { callback: function (v) { return formatAngka.format(v); } } };
  }

  new Chart(kanvas, {
    type: 'line',
    data: { labels: d.label, datasets: datasets },
    options: {
      responsive: true, maintainAspectRatio: false, scales: scales,
      plugins: { tooltip: { callbacks: { label: function (c) { return c.dataset.label + ': ' + formatAngka.format(c.parsed.y); } } } }
    }
  });
})();
