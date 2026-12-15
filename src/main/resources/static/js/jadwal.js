/*
 * Interaksi ringan form modal Jadwal & Pengingat:
 * menampilkan field lokasi/catatan untuk Jadwal, jenis/dosis untuk Imunisasi,
 * dan pengulangan untuk Reminder. Validasi dan penyimpanan tetap di server.
 */
(function () {
  'use strict';

  function perbaruiFieldKategori() {
    const pilih = document.querySelector('[data-kategori-jadwal]');
    if (!pilih) return;
    const nilai = pilih.value;
    const isPosyandu = nilai === 'POSYANDU';
    const isImunisasi = nilai === 'IMUNISASI';
    const isJadwal = isPosyandu || isImunisasi;

    document.querySelectorAll('[data-khusus-jadwal]').forEach(function (el) {
      el.classList.toggle('hidden', !isJadwal);
    });
    document.querySelectorAll('[data-khusus-imunisasi]').forEach(function (el) {
      el.classList.toggle('hidden', !isImunisasi);
    });
    document.querySelectorAll('[data-khusus-reminder]').forEach(function (el) {
      el.classList.toggle('hidden', isJadwal);
    });
    document.querySelectorAll('[data-tanda-anak-wajib]').forEach(function (el) {
      el.classList.toggle('hidden', !isJadwal);
    });
  }

  document.addEventListener('DOMContentLoaded', function () {
    const pilih = document.querySelector('[data-kategori-jadwal]');
    if (!pilih) return;
    pilih.addEventListener('change', perbaruiFieldKategori);
    perbaruiFieldKategori();
  });
})();
