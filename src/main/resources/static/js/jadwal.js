/*
 * Interaksi ringan form modal Jadwal & Pengingat:
 * menampilkan field lokasi/catatan untuk Jadwal, jenis/dosis untuk Imunisasi,
 * dan pengulangan beserta penjelasannya untuk Reminder.
 * Validasi dan penyimpanan tetap di server.
 */
(function () {
  'use strict';

  const INFO_PENGULANGAN = {
    SEKALI: 'Pengingat sekali hanya dijalankan satu kali pada tanggal dan jam yang dipilih, lalu otomatis nonaktif setelah diproses.',
    HARIAN: 'Pengingat berulang setiap hari pada jam yang sama mulai dari tanggal yang dipilih.',
    MINGGUAN: 'Pengingat berulang setiap 7 hari sekali pada hari dan jam yang sama.',
    BULANAN: 'Pengingat berulang setiap bulan pada tanggal yang sama (menyesuaikan akhir bulan untuk tanggal 29, 30, atau 31).'
  };

  function perbaruiFieldKategori() {
    const pilih = document.querySelector('[data-kategori-jadwal]');
    if (!pilih) return;
    const nilai = (pilih.value || '').toUpperCase();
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

  function perbaruiInfoPengulangan() {
    const select = document.querySelector('[data-pengulangan-jadwal]');
    const info = document.querySelector('[data-info-pengulangan]');
    if (!select || !info) return;
    const kode = (select.value || 'SEKALI').toUpperCase();
    info.textContent = INFO_PENGULANGAN[kode] || INFO_PENGULANGAN.SEKALI;
  }

  document.addEventListener('DOMContentLoaded', function () {
    const pilih = document.querySelector('[data-kategori-jadwal]');
    if (pilih) {
      if (pilih.tagName === 'SELECT') {
        pilih.addEventListener('change', perbaruiFieldKategori);
      }
      perbaruiFieldKategori();
    }

    const selectPengulangan = document.querySelector('[data-pengulangan-jadwal]');
    if (selectPengulangan) {
      selectPengulangan.addEventListener('change', perbaruiInfoPengulangan);
      perbaruiInfoPengulangan();
    }
  });
})();
