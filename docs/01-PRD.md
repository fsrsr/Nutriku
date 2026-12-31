# 01. Product Requirements Document (PRD) Nutriku

## 1. Ringkasan

**Nutriku** adalah aplikasi web untuk memantau tumbuh kembang balita sebagai upaya pencegahan stunting, dengan fokus wilayah Kelurahan Margasari, Bandung. Tagline: *Cegah stunting, penuhi nutrisimu.*

Orang tua mencatat tinggi dan berat anak setiap bulan. Sistem menghitung z-score berdasarkan standar WHO, memberi status (Normal, Waspada, Berisiko) dan saran tindak lanjut. Aplikasi juga menyediakan rekomendasi menu, cek gizi makanan, jadwal dan pengingat, edukasi dengan quiz, forum, dan chatbot AI. Admin/kader mengelola konten dan memantau anak berisiko.

## 2. Tujuan

| Tujuan | Ukuran keberhasilan (untuk demo Tubes) |
| --- | --- |
| Orang tua tahu status pertumbuhan anak | Status dan saran muncul langsung setelah pengukuran disimpan |
| Kader cepat menemukan anak berisiko | Daftar anak Waspada/Berisiko bisa difilter dan diurutkan z-score |
| Orang tua paham gizi dan stunting | Modul edukasi dan quiz bisa diselesaikan, progres tercatat |
| Menunjukkan konsep OOP | Semua hierarki class di Class Design terimplementasi dan dipakai |

## 3. Pengguna dan peran

| Peran | Deskripsi | Cara dapat akun |
| --- | --- | --- |
| Pengunjung | Belum login, melihat halaman awal | - |
| Orang Tua (`ORANG_TUA`) | Ibu menyusui dan/atau orang tua balita. Bisa punya lebih dari satu anak | Registrasi mandiri |
| Admin/Kader (`ADMIN`) | Kader posyandu/admin Kelurahan Margasari | Dibuat lewat seeder, tidak bisa daftar sendiri |

## 4. Batasan (di luar cakupan)

- Tidak terintegrasi dengan sistem posyandu, puskesmas, atau konsultasi dokter.
- Tidak ada computer vision atau machine learning. AI hanya untuk chatbot.
- Tidak ada aplikasi mobile. Website responsif saja.
- Notifikasi pengingat tampil di dalam aplikasi (beranda dan lonceng), tidak lewat SMS/WhatsApp.
- Pembayaran, multi-bahasa, dan multi-kelurahan tidak dikerjakan.

## 5. Daftar fitur

| Kode | Fitur | Peran | Prioritas | PIC |
| --- | --- | --- | --- | --- |
| F-01 | Halaman awal (landing) | Pengunjung | P1 | Arsitektur |
| F-02 | Registrasi 3 langkah + OTP, login, logout | Semua | P1 | Arsitektur |
| F-03 | Data anak (CRUD, pilih anak aktif) | Orang Tua | P1 | Arsitektur |
| F-04 | Beranda orang tua | Orang Tua | P1 | Arsitektur |
| F-05 | Catatan pengukuran | Orang Tua | P1 | Anggota 2 |
| F-06 | Laporan pertumbuhan dan risiko stunting | Orang Tua | P1 | Anggota 3 |
| F-07 | Jadwal posyandu/imunisasi dan reminder | Orang Tua | P1 | Anggota 4 |
| F-08 | Rekomendasi menu | Orang Tua | P1 | Anggota 5 |
| F-09 | Cek nutrisi makanan | Orang Tua | P1 | Anggota 6 |
| F-10 | Edukasi dan quiz | Orang Tua | P1 | Anggota 7 |
| F-11 | Forum diskusi | Orang Tua | P2 | Anggota 2 |
| F-12 | Chatbot AI | Orang Tua | P2 | Anggota 7 |
| F-13 | Dashboard admin | Admin | P1 | Arsitektur |
| F-14 | Kelola konten (modul, soal, menu, bahan) | Admin | P1 | Pemilik fitur terkait |
| F-15 | Pantau anak berisiko | Admin | P1 | Anggota 3 |

P1 wajib selesai. P2 dikerjakan setelah P1 jalan.

## 6. Detail fitur, user story, dan acceptance criteria

### F-01 Halaman awal
- Sebagai pengunjung, saya ingin tahu apa itu Nutriku dan bisa mendaftar atau masuk.
- **AC:** navbar (Beranda, Fitur, Cara Kerja, Tentang, Masuk, Get Started); hero dengan judul, deskripsi, ilustrasi, kartu contoh pantauan; 6 kartu fitur; 3 langkah cara kerja; 2 kartu manfaat (Orang Tua, Kader); footer. Pengguna yang sudah login dan membuka `/` diarahkan ke beranda sesuai peran.

### F-02 Registrasi dan login
- Sebagai orang tua, saya ingin membuat akun dalam 3 langkah lalu masuk.
- **Langkah 1 (Akun):** nama lengkap, email, kata sandi (min. 6), konfirmasi kata sandi.
- **Langkah 2 (Profil):** status pengguna (Ibu menyusui / Orang tua balita / Keduanya), nomor HP, alamat/RW Margasari.
- **Langkah 3 (OTP):** 6 digit kode. Kode dibuat acak, berlaku 5 menit, maksimal 5 kali salah. Pada profil `dev`, kode ditulis ke log server (`[OTP] email=... kode=...`); pada profil `prod`, dikirim lewat email jika `spring.mail` dikonfigurasi. Tombol kirim ulang aktif setelah 45 detik.
- Data langkah 1 dan 2 disimpan sementara di session sampai OTP benar; baru setelah itu akun dibuat.
- **Login:** pilih peran (Orang Tua / Admin-Kader), email, kata sandi, "Ingat saya" (remember-me), "Lupa kata sandi" (cukup tampilkan pesan simulasi).
- **AC:** email unik (pesan error jika sudah terdaftar); kata sandi di-hash BCrypt; login dengan peran yang tidak cocok ditolak dengan pesan jelas; setelah login, orang tua ke `/app/beranda`, admin ke `/admin/dashboard`; logout kembali ke landing.

### F-02a Profil orang tua (tambahan, disetujui tim 31 Des 2026)
- Sebagai orang tua, saya ingin mengubah data diri saya, termasuk berat badan ibu yang dipakai rekomendasi menu ibu menyusui.
- Halaman `/app/profil`, dibuka dari avatar di topbar. Tiga bagian:
  - **Data diri:** nama, nomor HP, alamat/RW (RW dihitung ulang dari alamat), status pengguna, berat badan ibu (opsional, 30 sampai 150 kg; dikosongkan otomatis jika status Orang tua balita).
  - **Ganti kata sandi:** kata sandi saat ini, kata sandi baru (min. 6), ulangi kata sandi baru.
  - **Ganti email:** email baru dan kata sandi saat ini, lalu kode OTP dikirim ke email baru (aturan sama dengan registrasi: 5 menit, maksimal 5 kali salah). Email baru disimpan hanya setelah kode benar, lalu sesi login ikut diperbarui.
- **AC:** hanya orang tua; email baru harus unik; kata sandi saat ini wajib benar untuk ganti sandi dan ganti email; semua relasi data memakai id pengguna sehingga data anak, quiz, forum, dan jadwal tetap terhubung setelah email berganti.
- Rekomendasi menu (F-08) memakai berat badan ibu dari profil sebagai nilai awal input BB ibu.

### F-03 Data anak
- Sebagai orang tua, saya ingin menambah, mengubah, menghapus, dan memilih anak aktif.
- Input: nama, tanggal lahir (tidak boleh di masa depan, usia maks. 60 bulan), jenis kelamin.
- Kartu anak: inisial, nama, jenis kelamin, tanggal lahir, umur (thn/bln), status terakhir, BB/TB terakhir, tombol Pilih/Edit/Hapus.
- Anak aktif disimpan di session dan bisa diganti lewat dropdown di topbar. Semua halaman (beranda, pengukuran, laporan) mengikuti anak aktif.
- **AC:** hapus anak memakai dialog konfirmasi dan ikut menghapus pengukurannya; orang tua tidak bisa mengakses anak milik orang lain (HTTP 403/404); jika belum punya anak, beranda menampilkan ajakan "Tambah Data Anak".

### F-04 Beranda orang tua
- Sapaan nama, ringkasan anak aktif (umur, jenis kelamin), tombol Jadwal dan Catat Pengukuran.
- 4 KPI: Status Gizi (badge), Berat Badan, Tinggi Badan, Z-Score TB/U.
- Alert status dengan deskripsi dan saran.
- Grafik tinggi badan singkat (Chart.js), 3 pengingat terdekat, menu rekomendasi hari ini, aksi cepat.

### F-05 Catatan pengukuran
- Form: pilih anak, tanggal ukur (default hari ini, tidak boleh sebelum tanggal lahir atau di masa depan), BB (2 sampai 40 kg), TB (40 sampai 130 cm), catatan.
- Saat disimpan, sistem memanggil `PenghitungRisiko` untuk menghitung z-score dan menyimpan `PenilaianRisiko`.
- Riwayat: tabel tanggal, catatan, BB, TB, status, tombol hapus. Ada pencarian berdasarkan tanggal/catatan.
- **AC:** status langsung muncul sebagai toast dan di tabel; hapus memakai konfirmasi.

### F-06 Laporan pertumbuhan dan risiko stunting
- Filter: jenis grafik (Tinggi, Berat, Keduanya), rentang (6 atau 12 bulan terakhir), tahun.
- Grafik garis data anak; untuk tinggi, tampilkan juga garis median WHO dan garis -2 SD sesuai umur dan jenis kelamin.
- Kartu status: z-score TB/U, tanggal ukur terakhir, deskripsi dan saran.
- Kartu aturan klasifikasi dan disclaimer "alat bantu, bukan pengganti tenaga kesehatan".
- **Aturan status (berdasarkan z-score TB/U):**

| Status | Rentang | Saran |
| --- | --- | --- |
| Normal | z ≥ -1 | Pertahankan protein hewani harian, timbang rutin tiap bulan |
| Waspada | -2 ≤ z < -1 | Tingkatkan makanan padat gizi dan protein hewani, pantau ketat bulan depan |
| Berisiko | z < -2 | Segera konsultasi ke kader posyandu, bidan, atau puskesmas |

- Z-score BB/U dan BB/TB juga dihitung dan disimpan (informasi tambahan), tapi status utama memakai TB/U.

### F-07 Jadwal dan reminder
- Kalender bulanan dengan navigasi bulan, tanggal hari ini disorot, tanggal yang punya jadwal diberi titik.
- Tambah jadwal: nama kegiatan, kategori (Posyandu, Imunisasi, Makan, Pengukuran, Lainnya), tanggal, jam, anak (opsional), lokasi dan catatan (opsional), pengulangan (Sekali, Harian, Mingguan, Bulanan).
- Kategori Posyandu dan Imunisasi disimpan sebagai `Jadwal`; kategori lain sebagai `Reminder`. Keduanya tampil di satu daftar "Daftar Pengingat" berurutan tanggal.
- Ikon lonceng di topbar menampilkan pengingat yang jatuh tempo hari ini.
- **AC:** reminder berulang menampilkan kejadian berikutnya yang benar (dihitung `hitungWaktuBerikutnya()`); hapus memakai konfirmasi.

### F-08 Rekomendasi menu
- Tab Balita dan Ibu Menyusui.
- Input Balita: jenis kelamin, usia anak (bulan), default dari anak aktif. Input Ibu Menyusui: BB ibu (kg), usia bayi (bulan).
- Hasil: kartu menu per waktu makan (Sarapan, Makan Siang, Makan Malam): foto/ikon, nama, deskripsi, kalori, label gizi, tombol detail berisi komposisi bahan.
- Pemilihan memakai `RekomendasiMenuService` yang memanggil `menu.cocokUntuk(kriteria)` (polymorphism).
- **AC:** jika tidak ada menu cocok, tampil pesan kosong yang jelas.

### F-09 Cek nutrisi makanan
- Pilih atau cari nama makanan (autocomplete via `GET /api/nutrisi/cari`), daftar bahan dan gramasi terisi otomatis dan bisa diubah, tambah/hapus bahan dari daftar bahan makanan, jumlah porsi.
- Hasil: nama makanan, porsi, total berat, protein, karbohidrat, lemak (kartu), vitamin A, vitamin C, kalsium, zat besi (progress bar terhadap angka kecukupan gizi balita).
- Perhitungan: `gizi = giziPer100g × gram / 100`, dijumlah, dikali porsi.
- **AC:** perubahan gram langsung memperbarui hasil.

### F-10 Edukasi dan quiz
- Daftar modul (kategori, judul, ringkasan, durasi, badge selesai), tab Topik dan Topik Selesai, pencarian.
- Detail modul: video YouTube (embed) jika ada, poin penting/teks, tombol mulai quiz.
- Quiz: satu soal per layar, progress bar, pilih jawaban, "Periksa Jawaban" menampilkan benar/salah dan pembahasan, lanjut, lalu halaman hasil (skor 0 sampai 100, jumlah benar/salah, ulangi atau kembali).
- Modul dianggap selesai setelah quiz diselesaikan. Hasil quiz dan progres disimpan per pengguna.

### F-11 Forum diskusi
- Daftar diskusi: avatar inisial, penulis, waktu relatif, kategori (MPASI, Nutrisi, Resep, Pertumbuhan), judul, isi, jumlah suka, jumlah komentar.
- Filter kategori, pencarian judul, tab Semua dan Populer (urut jumlah suka).
- Buat diskusi (judul, kategori, isi), detail diskusi dengan komentar, tambah komentar, suka/batal suka (satu pengguna satu suka).
- Penulis boleh menghapus diskusi/komentarnya sendiri; admin boleh menghapus semua (moderasi).

### F-12 Chatbot AI
- Tombol mengambang "Nutriku Assistant" di kanan bawah, hanya untuk Orang Tua. Panel: header, disclaimer, riwayat pesan, tombol pertanyaan cepat, input.
- Alur di `ChatbotService`: (1) `PemeriksaDarurat` cek kata bahaya (kejang, sesak, demam tinggi, tidak sadar, muntah terus, dll) dan jika ada langsung balas peringatan ke IGD/puskesmas; (2) jika aman, pakai `GeminiEngine`; (3) jika Gemini tidak tersedia/gagal, pakai `RuleBasedEngine`.
- Instruksi sistem Gemini: hanya topik gizi, stunting, ASI, MPASI, kesehatan umum ibu dan balita, serta cara memakai Nutriku; tidak memberi diagnosis atau dosis obat; jawaban singkat bahasa Indonesia; selalu sarankan tenaga kesehatan untuk kondisi serius. Konteks yang dikirim: umur dan status gizi anak aktif (tanpa nama).
- Riwayat chat disimpan di tabel `pesan_chat`.
- **AC:** pesan darurat ditampilkan dengan gaya merah; tanpa API key aplikasi tetap jalan.

### F-13 Dashboard admin
- KPI: jumlah orang tua, total anak, jumlah Normal, Waspada, Berisiko (dari pengukuran terakhir setiap anak).
- Grafik donat distribusi status, aksi cepat ke Pantau dan Kelola Konten, aktivitas pengukuran terbaru.

### F-14 Kelola konten
- Tab Modul Edukasi, Soal Quiz, Data Menu, Bahan & Gizi. Masing-masing tabel + tambah, edit, hapus.
- Modul: judul, kategori, ringkasan, durasi, gambar (upload), URL YouTube, isi teks/poin.
- Soal: modul, pertanyaan, 3 sampai 4 pilihan, kunci, pembahasan.
- Menu: nama, jenis (Balita/Ibu Menyusui), waktu makan, kalori, label gizi, deskripsi, foto (upload), komposisi bahan, rentang usia anak atau rentang usia bayi + BB ibu.
- Bahan: nama dan gizi per 100 g (protein, karbohidrat, lemak, vitamin A, vitamin C, kalsium, zat besi).
- Upload gambar ke folder `uploads/` (maks. 2 MB, jpg/png/webp).

### F-15 Pantau anak berisiko
- KPI total dipantau, jumlah Waspada, jumlah Berisiko.
- Filter status (Semua, Berisiko, Waspada), cari nama anak/orang tua, urut z-score (terendah/tertinggi).
- Kolom: nama anak + RW, usia + jenis kelamin, orang tua, tanggal ukur terakhir, BB/TB, z-score, status, tombol Detail.
- Detail (modal): data ukur, saran tindak lanjut, nomor HP orang tua, tombol "Jadwalkan Kunjungan" (membuat catatan kunjungan, cukup tersimpan dan tampil di detail).

## 7. Kebutuhan non-fungsional

| Aspek | Kebutuhan |
| --- | --- |
| Responsif | Nyaman di lebar 360 px sampai desktop; sidebar jadi drawer di bawah 1024 px |
| Kinerja | Halaman utama tampil < 2 detik di lokal |
| Keamanan | BCrypt, CSRF, pengecekan kepemilikan data, role-based access, validasi server |
| Aksesibilitas | Label pada input, kontras cukup, tombol minimal tinggi 36 px |
| Bahasa | Seluruh UI Bahasa Indonesia |
| Data | Disclaimer medis di laporan, menu, chatbot, forum |

## 8. Data awal (seeder)

Dibuat otomatis saat profil `dev` jalan dan tabel kosong, mengikuti data di prototype:
- 1 admin (Kader Margasari) dan 5 orang tua (Siti Rahma, Ibu Rina, Ibu Dewi, Ibu Lilis, Ibu Maya)
- Anak Aisyah dan Bima milik Siti Rahma dengan riwayat pengukuran; anak komunitas Nadia, Fajar, Zahra, Rafa
- 6 modul edukasi beserta soal quiz, 6 menu, 9 bahan makanan, 4 preset makanan, 3 diskusi forum, 4 jadwal
