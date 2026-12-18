/*
 * Nutriku, halaman Cek Nutrisi (F-09).
 * Tugas skrip ini hanya interaksi: kirim ulang form saat gramasi, porsi, atau bahan berubah
 * lalu ganti isi halaman dengan hasil dari server (perhitungan gizi dilakukan NutrisiService, bukan di sini),
 * dan mengisi autocomplete nama makanan dari GET /api/nutrisi/cari.
 * Tanpa JavaScript, form tetap berfungsi lewat tombol Muat, + Bahan, dan tombol hapus.
 */
(function () {
  'use strict';

  const area = document.getElementById('nutrisi-area');
  if (!area || !window.fetch || !window.DOMParser || !window.URLSearchParams) return;

  const URL_CARI = area.getAttribute('data-url-cari');
  const JEDA_KIRIM = 200;   // ms, memberi waktu klik tombol sebelum halaman diganti
  const JEDA_CARI = 250;    // ms, menunggu pengguna selesai mengetik
  let timerKirim = null;
  let timerCari = null;
  let nomorPermintaan = 0;

  function tampilkanPesan(pesan) {
    if (window.Nutriku) window.Nutriku.showToast(pesan, 'danger');
  }

  /** Mengirim isi form ke server lalu mengganti isi #nutrisi-area dengan hasilnya. */
  function kirim(form, aksi) {
    const data = new URLSearchParams(new FormData(form));
    if (aksi && aksi.name) data.set(aksi.name, aksi.value);

    const saya = ++nomorPermintaan;
    area.style.opacity = '0.6';
    const header = Object.assign({
      'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
      'X-Requested-With': 'fetch'
    }, window.Nutriku ? window.Nutriku.headerCsrf() : {});

    fetch(form.action, { method: 'POST', headers: header, body: data.toString(), credentials: 'same-origin' })
      .then(function (res) {
        if (res.redirected) {          // sesi habis, server mengarahkan ke halaman login
          window.location.href = res.url;
          return null;
        }
        if (!res.ok) throw new Error('Permintaan gagal');
        return res.text();
      })
      .then(function (html) {
        if (html === null || saya !== nomorPermintaan) return;
        const dokumen = new DOMParser().parseFromString(html, 'text/html');
        const baru = dokumen.getElementById('nutrisi-area');
        if (!baru) throw new Error('Isi halaman tidak dikenali');
        area.innerHTML = baru.innerHTML;
        if (window.Nutriku) window.Nutriku.segarkanIkon();
      })
      .catch(function () { tampilkanPesan('Gagal menghitung nutrisi. Coba lagi.'); })
      .finally(function () { if (saya === nomorPermintaan) area.style.opacity = ''; });
  }

  function kirimTertunda(form, aksi) {
    clearTimeout(timerKirim);
    timerKirim = setTimeout(function () { kirim(form, aksi); }, JEDA_KIRIM);
  }

  /** Mengisi daftar saran nama makanan dari API. */
  function isiDaftarMakanan(kata) {
    fetch(URL_CARI + '?nama=' + encodeURIComponent(kata), {
      credentials: 'same-origin',
      headers: { Accept: 'application/json' }
    })
      .then(function (res) { return res.ok ? res.json() : []; })
      .then(function (daftar) {
        const datalist = document.getElementById('daftar-makanan');
        if (!datalist) return;
        datalist.textContent = '';
        daftar.forEach(function (preset) {
          const opsi = document.createElement('option');
          opsi.value = preset.nama;   // value (bukan innerHTML) agar aman dari XSS
          datalist.appendChild(opsi);
        });
      })
      .catch(function () { /* saran gagal dimuat: daftar lama tetap dipakai */ });
  }

  function formNutrisi(elemen) {
    const form = elemen && elemen.form;
    return form && form.id === 'form-nutrisi' ? form : null;
  }

  // Tombol Muat, + Bahan, dan hapus: kirim lewat fetch, tombol yang ditekan ikut dikirim.
  area.addEventListener('submit', function (e) {
    if (e.target.id !== 'form-nutrisi') return;
    e.preventDefault();
    clearTimeout(timerKirim);   // klik tombol sudah membawa nilai terbaru, batalkan kiriman tertunda
    const pengirim = e.submitter && e.submitter.name
      ? { name: e.submitter.name, value: e.submitter.value } : null;
    kirim(e.target, pengirim);
  });

  // Gramasi atau porsi berubah: hitung ulang. Nama makanan berubah: muat preset jika namanya cocok.
  area.addEventListener('change', function (e) {
    const form = formNutrisi(e.target);
    if (!form) return;
    if (e.target.name === 'namaMakanan') {
      kirimTertunda(form, { name: 'aksi', value: 'muat' });
    } else if (e.target.hasAttribute('data-hitung')) {
      kirimTertunda(form, null);
    }
  });

  // Enter di kolom nama makanan memuat preset, bukan sekadar menghitung ulang.
  area.addEventListener('keydown', function (e) {
    if (e.key !== 'Enter' || e.target.name !== 'namaMakanan') return;
    const form = formNutrisi(e.target);
    if (!form) return;
    e.preventDefault();
    clearTimeout(timerKirim);
    kirim(form, { name: 'aksi', value: 'muat' });
  });

  // Mengetik nama makanan: perbarui saran autocomplete.
  area.addEventListener('input', function (e) {
    if (e.target.name !== 'namaMakanan') return;
    const kata = e.target.value;
    clearTimeout(timerCari);
    timerCari = setTimeout(function () { isiDaftarMakanan(kata); }, JEDA_CARI);
  });
})();
