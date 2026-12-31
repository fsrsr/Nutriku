/*
 * Nutriku, interaksi kecil bersama untuk semua halaman.
 * Isi: toast, modal, konfirmasi hapus, sidebar mobile, lihat kata sandi,
 * input OTP, hitung mundur kirim ulang OTP, auto-submit select, toggle chatbot.
 * Logika bisnis TIDAK ditaruh di sini (ada di Service Java).
 */
(function () {
  'use strict';

  /* ---------- Ikon Lucide ---------- */
  function segarkanIkon() {
    if (window.lucide) {
      window.lucide.createIcons();
    }
  }

  /* ---------- CSRF untuk fetch ---------- */
  function headerCsrf() {
    const token = document.querySelector('meta[name="_csrf"]');
    const nama = document.querySelector('meta[name="_csrf_header"]');
    const headers = {};
    if (token && nama) {
      headers[nama.getAttribute('content')] = token.getAttribute('content');
    }
    return headers;
  }

  /* ---------- Toast ---------- */
  function showToast(pesan, tipe) {
    const box = document.getElementById('toast-container');
    if (!box || !pesan) return;
    const el = document.createElement('div');
    el.className = 'toast' + (tipe ? ' toast-' + tipe : '');
    const ikon = document.createElement('i');
    ikon.setAttribute('data-lucide', tipe === 'danger' ? 'alert-circle' : 'check-circle-2');
    ikon.style.width = '16px';
    ikon.style.flexShrink = '0';
    const teks = document.createElement('span');
    teks.textContent = pesan; // textContent agar aman dari XSS
    el.appendChild(ikon);
    el.appendChild(teks);
    box.appendChild(el);
    segarkanIkon();
    setTimeout(function () { el.remove(); }, 3200);
  }

  function tampilkanToastFlash() {
    const box = document.getElementById('toast-container');
    if (!box) return;
    const pesan = box.getAttribute('data-toast');
    if (pesan) {
      showToast(pesan, box.getAttribute('data-toast-type') || '');
    }
  }

  /* ---------- Modal ---------- */
  function openModal(id) {
    const m = document.getElementById(id);
    if (m) {
      m.classList.add('show');
      segarkanIkon();
    }
  }

  function closeModal(id) {
    const m = id ? document.getElementById(id) : null;
    if (m) {
      m.classList.remove('show');
    } else {
      document.querySelectorAll('.modal-overlay.show').forEach(function (x) { x.classList.remove('show'); });
    }
  }

  /* ---------- Konfirmasi hapus generik ----------
   * Pakai: <form method="post" ...><button type="submit" data-confirm="Hapus data ini?">...</button></form>
   */
  let formMenunggu = null;

  function bukaKonfirmasi(pesan, form) {
    const modal = document.getElementById('confirm-modal');
    if (!modal) {
      if (window.confirm(pesan)) form.submit();
      return;
    }
    document.getElementById('confirm-msg').textContent = pesan || 'Apakah Anda yakin ingin menghapus data ini?';
    formMenunggu = form;
    modal.classList.add('show');
  }

  function tutupKonfirmasi() {
    const modal = document.getElementById('confirm-modal');
    if (modal) modal.classList.remove('show');
    formMenunggu = null;
  }

  /* ---------- Sidebar mobile ---------- */
  function toggleSidebar(buka) {
    const sidebar = document.getElementById('sidebar');
    const backdrop = document.getElementById('mobile-backdrop');
    if (sidebar) sidebar.classList.toggle('open', buka);
    if (backdrop) backdrop.classList.toggle('show', buka);
  }

  /* ---------- Lihat kata sandi ---------- */
  function togglePass(id) {
    const inp = document.getElementById(id);
    if (inp) inp.type = inp.type === 'password' ? 'text' : 'password';
  }

  /* ---------- Input OTP 6 kotak ---------- */
  function siapkanOtp() {
    const kotak = Array.prototype.slice.call(document.querySelectorAll('.otp-input'));
    if (!kotak.length) return;
    const tersembunyi = document.querySelector('[data-otp-gabungan]');

    function gabungkan() {
      if (tersembunyi) tersembunyi.value = kotak.map(function (k) { return k.value; }).join('');
    }

    kotak.forEach(function (inp, idx) {
      inp.addEventListener('input', function () {
        inp.value = inp.value.replace(/\D/g, '').slice(0, 1);
        if (inp.value && idx < kotak.length - 1) kotak[idx + 1].focus();
        gabungkan();
      });
      inp.addEventListener('keydown', function (e) {
        if (e.key === 'Backspace' && !inp.value && idx > 0) kotak[idx - 1].focus();
      });
      inp.addEventListener('paste', function (e) {
        const teks = (e.clipboardData || window.clipboardData).getData('text').replace(/\D/g, '');
        if (!teks) return;
        e.preventDefault();
        kotak.forEach(function (k, i) { k.value = teks.charAt(i) || ''; });
        kotak[Math.min(teks.length, kotak.length) - 1].focus();
        gabungkan();
      });
    });
  }

  /* ---------- Hitung mundur kirim ulang OTP ----------
   * Pakai: <strong data-hitung-mundur="45"></strong> dan tombol [data-kirim-ulang]
   */
  function siapkanHitungMundur() {
    const el = document.querySelector('[data-hitung-mundur]');
    if (!el) return;
    const tombol = document.querySelector('[data-kirim-ulang]');
    let detik = parseInt(el.getAttribute('data-hitung-mundur'), 10) || 0;
    el.textContent = detik;
    if (tombol) tombol.disabled = detik > 0;
    if (detik <= 0) return;
    const interval = setInterval(function () {
      detik--;
      el.textContent = Math.max(detik, 0);
      if (detik <= 0) {
        clearInterval(interval);
        if (tombol) tombol.disabled = false;
      }
    }, 1000);
  }

  /* ---------- Chatbot (buka/tutup saja, kirim pesan di chatbot.js Tahap 10) ---------- */
  function toggleChat() {
    const panel = document.getElementById('chat-panel');
    if (panel) {
      panel.classList.toggle('hidden');
      segarkanIkon();
    }
  }

  /* ---------- Pemasangan event ---------- */
  document.addEventListener('click', function (e) {
    const t = e.target.closest('[data-modal-open],[data-modal-close],[data-confirm-batal],[data-sidebar-buka],[data-sidebar-tutup],[data-toggle-pass],[data-toast-klik],[data-chat-toggle]');
    if (!t) return;
    if (t.hasAttribute('data-modal-open')) openModal(t.getAttribute('data-modal-open'));
    else if (t.hasAttribute('data-modal-close')) closeModal(t.getAttribute('data-modal-close'));
    else if (t.hasAttribute('data-confirm-batal')) tutupKonfirmasi();
    else if (t.hasAttribute('data-sidebar-buka')) toggleSidebar(true);
    else if (t.hasAttribute('data-sidebar-tutup')) toggleSidebar(false);
    else if (t.hasAttribute('data-toggle-pass')) togglePass(t.getAttribute('data-toggle-pass'));
    else if (t.hasAttribute('data-toast-klik')) showToast(t.getAttribute('data-pesan'));
    else if (t.hasAttribute('data-chat-toggle')) toggleChat();
  });

  // Tombol submit dengan data-confirm menahan form sampai dikonfirmasi
  document.addEventListener('click', function (e) {
    const tombol = e.target.closest('[data-confirm]');
    if (!tombol || !tombol.form) return;
    e.preventDefault();
    bukaKonfirmasi(tombol.getAttribute('data-confirm'), tombol.form);
  });

  // Dropdown lonceng: isi dimuat dari server setiap kali dibuka
  document.querySelectorAll('details.lonceng[data-isi-url]').forEach(function (d) {
    d.addEventListener('toggle', function () {
      if (!d.open) return;
      const wadah = d.querySelector('.lonceng-isi');
      fetch(d.getAttribute('data-isi-url'), { headers: { 'Accept': 'text/html' } })
        .then(function (r) { return r.ok ? r.text() : Promise.reject(r.status); })
        .then(function (html) { wadah.innerHTML = html; })
        .catch(function () { wadah.innerHTML = '<p class="text-sm text-muted">Gagal memuat pengingat.</p>'; });
    });
  });

  // Dropdown lonceng tertutup saat klik di luar panel
  document.addEventListener('click', function (e) {
    document.querySelectorAll('details.lonceng[open]').forEach(function (d) {
      if (!d.contains(e.target)) d.removeAttribute('open');
    });
  });

  // Select dengan data-auto-submit langsung mengirim form (misalnya ganti anak aktif)
  document.addEventListener('change', function (e) {
    if (e.target.matches('[data-auto-submit]') && e.target.form) e.target.form.submit();
  });

  // Klik area gelap di luar modal menutup modal
  document.addEventListener('click', function (e) {
    if (e.target.classList && e.target.classList.contains('modal-overlay')) {
      if (e.target.id === 'confirm-modal') tutupKonfirmasi();
      else e.target.classList.remove('show');
    }
  });

  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
      tutupKonfirmasi();
      closeModal();
      toggleSidebar(false);
    }
  });

  document.addEventListener('DOMContentLoaded', function () {
    const ok = document.getElementById('confirm-ok-btn');
    if (ok) {
      ok.addEventListener('click', function () {
        const form = formMenunggu;
        tutupKonfirmasi();
        if (form) form.submit();
      });
    }

    // Form chatbot tidak boleh reload halaman; pengiriman pesan ditangani chatbot.js (Tahap 10)
    const chatForm = document.getElementById('chat-form');
    if (chatForm) {
      chatForm.addEventListener('submit', function (e) { e.preventDefault(); });
    }

    const meta = document.getElementById('user-meta-desktop');
    if (meta && window.innerWidth >= 640) meta.classList.remove('hidden');

    siapkanOtp();
    siapkanHitungMundur();
    tampilkanToastFlash();
    segarkanIkon();
  });

  /* ---------- API publik untuk skrip halaman lain ---------- */
  window.Nutriku = {
    showToast: showToast,
    openModal: openModal,
    closeModal: closeModal,
    headerCsrf: headerCsrf,
    segarkanIkon: segarkanIkon
  };
})();
