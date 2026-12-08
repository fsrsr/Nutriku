# 05. Panduan UI: dari Prototype ke Thymeleaf

Acuan tampilan: `design/prototype-ui.html` buatan tim. Prototype itu satu file berisi semua halaman yang dirender JavaScript dengan data dummy. Di aplikasi asli, setiap halaman menjadi template Thymeleaf terpisah dengan data dari server.

## 1. Prinsip pemindahan

1. **CSS dipakai apa adanya.** Salin seluruh isi `<style>` prototype ke `src/main/resources/static/css/nutriku.css`. Jangan ganti nama class (`.btn-primary`, `.card`, `.badge-waspada`, dst) supaya tampilan sama persis.
2. **Struktur HTML dipakai, data diganti.** Bagian `el.innerHTML = \`...\`` di setiap fungsi `renderXxx()` prototype adalah markup halaman. Pindahkan ke template, ganti `${...}` dengan atribut Thymeleaf (`th:text`, `th:each`, `th:if`, `th:classappend`).
3. **Logika JS prototype dibuang.** Perhitungan z-score, filter, simpan data di `state` diganti Controller + Service. JS hanya untuk interaksi kecil: toggle sidebar, modal, toast, Chart.js, kalkulator nutrisi live, quiz pilih jawaban, chatbot.
4. **Semua tombol yang mengubah data jadi `<form method="post">`** dengan token CSRF otomatis dari Thymeleaf. Hapus memakai modal konfirmasi lalu submit form.
5. **Logo** dari fungsi `getLogoSVG()` disimpan sebagai fragment `layout/fragments.html :: logo(compact)`.
6. **Ikon** tetap Lucide dari CDN (`<i data-lucide="...">` + `lucide.createIcons()` di akhir layout). Pin versi, misalnya `https://unpkg.com/lucide@0.469.0`.

## 2. Design token (sudah ada di CSS prototype)

| Token | Nilai | Pemakaian |
| --- | --- | --- |
| `--color-primary-700` | #914A59 (dusty rose) | Tombol utama, nav aktif, header chatbot |
| `--color-secondary-500/700` | #91AD96 / #526C58 (sage) | Tombol sekunder, grafik tinggi |
| `--color-accent-500` | #E9A88F (peach) | Badge kalori |
| `--color-background` | #FAF7F3 | Latar halaman |
| `--color-success/warning/danger` | #397B57 / #946315 / #B44343 | Status Normal / Waspada / Berisiko |
| Font | Plus Jakarta Sans | Seluruh teks |
| Radius | tombol 12px, kartu 16px | |

Mapping status ke class: `NORMAL` → `badge-normal` + `alert-normal`, `WASPADA` → `badge-waspada` + `alert-warning`, `BERISIKO` → `badge-berisiko` + `alert-danger`. Simpan di `StatusGizi.cssClass()` supaya template cukup `th:classappend="${status.cssClass()}"`.

## 3. Peta halaman

| Fungsi di prototype | Template | URL | Controller |
| --- | --- | --- | --- |
| `#view-landing` | `public/landing.html` | `/` | `HomeController` |
| `#auth-login-box` | `auth/login.html` | `/login` | `AuthController` |
| `#auth-register-box` (3 step) | `auth/register.html` (fragment per langkah) | `/register`, `/register/profil`, `/register/otp` | `AuthController` |
| `renderParentDashboard` | `app/beranda.html` | `/app/beranda` | `BerandaController` |
| `renderChildData` + `openChildModal` | `app/anak.html` | `/app/anak` | `AnakController` |
| `renderMeasurements` | `app/pengukuran.html` | `/app/pengukuran` | `PengukuranController` |
| `renderReports` | `app/laporan.html` | `/app/laporan?jenis=&rentang=&tahun=` | `LaporanController` |
| `renderSchedule` + `openScheduleModal` | `app/jadwal.html` | `/app/jadwal?bulan=2026-11` | `JadwalController` |
| `renderMeals` + `openMealDetail` | `app/menu.html` | `/app/menu?sasaran=balita` | `MenuController` |
| `renderNutrition` | `app/nutrisi.html` | `/app/nutrisi` | `NutrisiController` |
| `renderEducation` | `app/edukasi/daftar.html` | `/app/edukasi?tab=&q=` | `EdukasiController` |
| `renderModuleDetail` | `app/edukasi/modul.html` | `/app/edukasi/{id}` | |
| `renderQuizView` | `app/edukasi/quiz.html`, `hasil.html` | `/app/edukasi/{id}/quiz` | |
| `renderForum` | `app/forum/daftar.html` | `/app/forum?kategori=&q=&tab=` | `ForumController` |
| `renderPostDetail` | `app/forum/detail.html` | `/app/forum/{id}` | |
| `#chatbot-wrapper` | fragment `layout/fragments.html :: chatbot` | `POST /api/chatbot/pesan` | `ChatbotApiController` |
| `renderAdminDashboard` | `admin/dashboard.html` | `/admin/dashboard` | `AdminDashboardController` |
| `renderAdminContent` | `admin/konten.html` + form per tab | `/admin/konten?tab=modul` | `KontenAdminController` |
| `renderAdminMonitoring` + `openAtRiskDetail` | `admin/pantau.html` | `/admin/pantau?status=&q=&urut=` | `PantauController` |

## 4. Layout

`layout/app.html` (Thymeleaf Layout Dialect) berisi: `.app-shell`, sidebar (menu dari peran user, item aktif lewat variabel `activePage`), topbar (judul halaman, dropdown anak aktif yang submit ke `POST /app/anak/aktif`, lonceng dengan jumlah pengingat hari ini, avatar inisial dan nama), `<main class="app-content" layout:fragment="content">`, container toast, modal konfirmasi umum, chatbot (hanya `sec:authorize="hasRole('ORANG_TUA')"`), script Lucide dan `static/js/app.js`.

`layout/public.html` untuk landing dan auth.

Menu sidebar orang tua: Beranda, Data Anak, Catatan Pengukuran, Laporan Pertumbuhan, Jadwal & Reminder, Rekomendasi Menu, Cek Nutrisi, Edukasi & Quiz, Forum Diskusi, lalu Keluar.
Menu sidebar admin: Dashboard, Kelola Konten, Pantau Anak Berisiko, Forum (moderasi), lalu Keluar.

## 5. JavaScript yang tetap ada (`static/js/`)

| File | Isi |
| --- | --- |
| `app.js` | Toggle sidebar mobile, buka/tutup modal, `showToast()` (membaca flash dari `data-toast`), konfirmasi hapus generik (`data-confirm`), toggle lihat kata sandi, auto-advance input OTP, hitung mundur kirim ulang OTP |
| `chart-beranda.js`, `chart-laporan.js`, `chart-admin.js` | Membaca data dari `<script th:inline="javascript">const dataGrafik = /*[[${grafik}]]*/ {};</script>` lalu menggambar Chart.js |
| `nutrisi.js` | Cari makanan (fetch `/api/nutrisi/cari`), ubah gram dan porsi, hitung ulang langsung di browser dari data gizi yang dikirim server (hasil akhir tetap sama dengan `Makanan.hitungTotalGizi()`) |
| `quiz.js` | Pilih opsi, tampilkan benar/salah dan pembahasan (jawaban dikirim ke server per soal lewat form) |
| `chatbot.js` | Buka/tutup panel, kirim pesan dengan fetch + header CSRF, render bubble, bubble merah untuk `darurat: true` |

## 6. Hal di prototype yang disesuaikan

| Di prototype | Di aplikasi |
| --- | --- |
| Z-score dihitung rumus kira-kira | Z-score WHO asli (LMS) lewat `PenghitungZScoreWho` |
| Garis "Acuan Demo (-2 SD)" = tinggi anak - 4.5 | Garis median dan -2 SD dari tabel WHO |
| OTP "ketik angka apa saja" | OTP acak 6 digit, di dev ditulis ke log |
| Tombol Demo Orang Tua / Demo Kader | Hanya tampil di profil `dev` (`th:if="${@environment.acceptsProfiles('dev')}"`) |
| Kotak video placeholder | Iframe YouTube dari `MateriVideo.getEmbedUrl()`, placeholder jika tidak ada |
| "Perbarui Menu (simulasi)" | Submit GET dengan kriteria, server memanggil `RekomendasiMenuService` |
| KPI admin "+48" dummy | Hitungan asli dari database |
| Chatbot balasan if/else | `ChatbotService` (PemeriksaDarurat → Gemini → RuleBased) |
| Data di variabel `state` | Seeder `DataSeeder` mengisi database dengan data yang sama |
| Lucide `@latest` | Versi dipin |

## 7. Pengecekan tampilan

Untuk setiap halaman, bandingkan dengan prototype di browser pada lebar 1280 px dan 375 px. Harus sama: warna, jarak, urutan elemen, teks. Perbedaan hanya boleh karena data asli.
