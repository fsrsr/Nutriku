/*
 * Nutriku, forum diskusi: tombol suka tanpa memuat ulang halaman, supaya layar tidak bergeser.
 * Server tetap yang menentukan hasilnya: form dikirim lewat fetch, lalu jumlah suka dibaca dari halaman balasan.
 * Tanpa JavaScript, form tetap terkirim biasa.
 */
(function () {
  'use strict';

  function tampilkan(form, formBaru) {
    const tombol = form.querySelector('button');
    const tombolBaru = formBaru.querySelector('button');
    const disukai = tombolBaru.getAttribute('aria-pressed') === 'true';
    tombol.setAttribute('aria-pressed', String(disukai));
    tombol.setAttribute('aria-label', tombolBaru.getAttribute('aria-label'));
    tombol.querySelector('span').textContent = tombolBaru.querySelector('span').textContent;
    const ikon = tombol.querySelector('svg');
    if (ikon) ikon.style.fill = disukai ? 'var(--color-primary-700)' : '';
  }

  async function kirim(form) {
    const respons = await fetch(form.action, { method: 'POST', body: new URLSearchParams(new FormData(form)) });
    if (new URL(respons.url).pathname.endsWith('/login')) {
      window.location.href = respons.url; // sesi habis
      return;
    }
    const halaman = new DOMParser().parseFromString(await respons.text(), 'text/html');
    const formBaru = halaman.querySelector('form[data-suka="' + form.getAttribute('data-suka') + '"]');
    if (!respons.ok || !formBaru) throw new Error('Suka gagal disimpan');
    tampilkan(form, formBaru);
  }

  document.addEventListener('submit', function (e) {
    const form = e.target;
    if (!form.matches('form[data-suka]')) return;
    e.preventDefault();
    if (form.hasAttribute('data-proses')) return; // cegah klik ganda
    form.setAttribute('data-proses', '');
    kirim(form)
      .catch(function () { window.Nutriku.showToast('Suka gagal disimpan. Coba lagi.', 'danger'); })
      .finally(function () { form.removeAttribute('data-proses'); });
  });
})();
