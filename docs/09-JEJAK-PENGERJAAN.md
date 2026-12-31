# 09. Jejak Pengerjaan

Catatan apa yang dikerjakan di setiap tahap, keputusan penting, dan hal yang perlu diketahui anggota lain. Tambahkan entri baru di bawah setiap kali satu tahap selesai.

## Tahap 1, Auth (branch `fitur/auth`, PR #1)

- Entity `User` (abstract, SINGLE_TABLE, kolom `tipe`), turunan `OrangTua` dan `Admin`, enum `Role` dan `StatusPengguna`, entity `OtpVerifikasi`.
- Registrasi 3 langkah (akun, profil, OTP 6 digit). OTP disimpan sebagai hash BCrypt, berlaku 5 menit, maksimal 5 kali salah, kirim ulang setelah 45 detik. Di profil `dev` kode OTP dicetak di log (`[OTP] email=... kode=...`).
- Login memilih peran. `PenyediaAutentikasiPeran` menolak login jika peran yang dipilih tidak sama dengan peran akun.
- Seeder akun demo (profil `dev`), kata sandi semua akun `nutriku123`:

| Peran | Email |
| --- | --- |
| Admin / Kader | `kader.margasari@nutriku.id` |
| Orang Tua | `siti.rahma@nutriku.id`, `ibu.rina@nutriku.id`, `ibu.dewi@nutriku.id`, `ibu.lilis@nutriku.id`, `ibu.maya@nutriku.id` |

- Test: 26 test (AuthControllerTest, OtpVerifikasiTest, UserTest).

## Kerangka bersama (branch `fitur/kerangka-bersama`, PR #2)

Dibuat lebih awal sesuai `06-ROADMAP.md` bagian 1, agar anggota tahap 3, 4, 6, dan 7 tidak saling menunggu.

- `laporan`: interface `PenghitungRisiko`, entity `PenilaianRisiko`, enum `StatusGizi` (batas -1 dan -2 SD), `PenghitungRisikoDummy` (hanya aktif di profil `stub`, selalu Normal).
- `nutrisi`: `KandunganGizi` (`@Embeddable`, immutable), entity `BahanMakanan`, `BahanMakananRepository`.
- `pengukuran`: kerangka minimal `Pengukuran`, karena interface `PenghitungRisiko` membutuhkannya.
- Catatan untuk tahap 3: sampai `PenghitungZScoreWho` selesai, jalankan aplikasi dengan profil `dev,stub`.

## Tahap 2, Data anak (branch `fitur/anak`)

**Yang dibuat**
- Package `anak`: enum `JenisKelamin`, entity `Anak`, `AnakRepository`, `AnakService`, `AnakAktifResolver`, `AnakController`, `AnakForm` dengan validasi `@TanggalLahirBalita`.
- `common/controller/GlobalControllerAdvice`: menambahkan `currentUser`, `daftarAnak`, dan `anakAktif` ke model semua halaman `/app/**`.
- Template `app/anak.html` (kartu anak, modal tambah/edit, konfirmasi hapus). Beranda menampilkan ajakan "Tambah Data Anak" jika belum punya anak.
- Seeder 6 anak contoh: Aisyah dan Bima (Siti Rahma), Zahra Aulia (Ibu Rina), Fajar Pratama (Ibu Dewi), Nadia Putri (Ibu Lilis), Rafa Alfarizi (Ibu Maya). Dibuat jika tabel `anak` kosong, jadi tetap muncul di database yang sudah berisi akun.

**File di luar package anak yang diubah**
- `OrangTua`: relasi komposisi `anakList` (cascade ALL, orphanRemoval) dan method `tambahAnak`, `hapusAnak`, `memiliki`.
- `Pengukuran`: relasi `anak` (`anak_id`). Anggota tahap 3 cukup melanjutkan file ini setelah `git merge main`, tidak perlu membuat relasi sendiri.
- `layout/fragments.html` dan `nutriku.css`: perbaikan tampilan (lihat di bawah).

**Keputusan desain**
- Kepemilikan selalu dicek di `AnakService.cariMilik`: anak tidak ada menghasilkan 404, anak milik orang lain menghasilkan 403.
- Anak aktif disimpan di session (`anakAktifId`). Jika belum dipilih atau anaknya sudah dihapus, anak pertama yang dipakai.
- Modal tambah/edit dibuka lewat URL (`?tambah=1`, `?edit=id`) agar pesan validasi bisa tampil di dalam modal tanpa JavaScript tambahan.
- Setelah ganti anak aktif, pengguna kembali ke halaman asal (header Referer). Hanya path di bawah `/app/` yang diterima, untuk mencegah redirect ke situs lain.
- Aturan usia (tidak di masa depan, maksimal 60 bulan) ada di `Anak.periksaTanggalLahir`, dipakai oleh validator form.
- Id anak dibuat otomatis oleh database dan tidak dipakai ulang setelah dihapus. Ini disengaja.

**Perbaikan tampilan (hasil uji manual)**
- Badge "Aktif" tidak terlihat di kartu pink: kini berlatar putih dengan garis tepi.
- Topbar meluber di layar sempit: judul terpotong rapi, dropdown anak menyusut.
- Kotak OTP keluar dari kartu: lebar kotak kini mengikuti kolom grid.
- Panah dropdown mepet ke tepi: semua `.select` memakai panah ikon berjarak 14px, sejajar dengan ikon kalender.
- Ikon lonceng tidak di tengah tombol: `.btn-icon` kini menengahkan isinya.
- Uji di iPhone (Safari, lewat Cloudflare Tunnel): info kartu anak dipecah dua baris dan badge status turun ke bawah di layar sempit; input tanggal lahir tidak lagi melewati kotak.

**Uji**
- `mvnw.cmd clean verify`: 75 test lulus (20 baru: `AnakTest` 6, `AnakControllerTest` 14).
- Uji manual oleh pengguna: tambah, edit, hapus, validasi tanggal, ganti anak aktif, akses anak milik orang lain (403), admin ditolak, tabel di phpMyAdmin, tampilan layar sempit.

## Tahap 8, Edukasi dan quiz (branch `fitur/edukasi`)

**Yang dibuat**
- Package `edukasi/entity`: `Modul`, abstract `Materi` (SINGLE_TABLE, kolom `tipe` VIDEO/TEKS) dengan turunan `MateriVideo` dan `MateriTeks`, `Quiz`, `Soal`, `HasilQuiz`, `ProgresBelajar`, dan checked exception `JawabanTidakValidException`.
- `edukasi/repository`: `ModulRepository`, `SoalRepository`, `HasilQuizRepository`, `ProgresBelajarRepository`.
- `edukasi/service`: `EdukasiService` (daftar modul + status selesai, quiz, hasil, kelola modul/soal) dan `SeederEdukasi`.
- `edukasi/controller`: `EdukasiController` (`/app/edukasi/**`) dan `KontenEdukasiController` (`/admin/konten`, `/admin/konten/modul`, `/admin/konten/soal`).
- `edukasi/dto`: `QuizSesi` (status quiz di session), `KartuModul`, `DaftarModul`, `ModulForm`, `SoalForm`.
- Template `app/edukasi/` (daftar, modul, quiz, hasil, fragmen-materi) dan `admin/konten-modul.html`, `admin/konten-soal.html`, `admin/fragmen-konten.html`.

**File di luar package edukasi yang diubah**
- `static/css/nutriku.css`: tambahan bagian "Edukasi dan quiz" di akhir file (kartu modul, video, pilihan quiz berbentuk radio).

**Keputusan desain**
- Komposisi: konstruktor `Modul` langsung membuat `Quiz`-nya, jadi setiap modul pasti punya tepat satu quiz. Materi dan soal ikut terhapus bersama modul (cascade + orphanRemoval).
- Polymorphism `Materi.tampilkan()`: mengembalikan nama fragment Thymeleaf (`materiVideo` atau `materiTeks`), halaman modul merender setiap materi lewat fragment tersebut tanpa `if` per jenis.
- Form admin modul memakai satu link YouTube (opsional) dan satu kotak poin penting (satu poin per baris). `Modul.perbaruiMateri()` mengubahnya menjadi `MateriVideo` urutan 1 dan `MateriTeks` "Poin Penting".
- Quiz satu soal per layar. Jawaban disimpan di session (`QuizSesi`) dan baru dinilai `Quiz.periksa()` setelah soal terakhir. Soal yang tidak dijawab dihitung salah. Batas lulus 70 (`HasilQuiz.NILAI_LULUS`).
- Modul ditandai selesai setelah quiz diselesaikan (PRD F-10), berapa pun skornya. Tanggal selesai pertama tidak berubah saat quiz diulang.
- Hapus modul oleh admin ikut menghapus hasil quiz dan progres belajar pengguna untuk modul itu.
- `SeederEdukasi` berjalan saat `ApplicationReadyEvent` (setelah `DataSeeder` membuat akun), jadi `DataSeeder` tidak perlu diubah. 6 modul dari prototype, "Mengenal Stunting" selesai untuk Siti Rahma. Video belum diisi karena prototype hanya memakai placeholder; admin bisa menambahkan link YouTube lewat Kelola Konten.
- Tab "Data Menu" dan "Bahan & Gizi" di `admin/fragmen-konten.html` sudah mengarah ke `/admin/konten/menu` dan `/admin/konten/bahan`. Pemilik fitur menu dan nutrisi tinggal membuat halaman di URL itu dan memakai fragment `tab(aktif)` yang sama.

**Uji**
- Unit test: `QuizTest` (7), `SoalTest` (5), `MateriTest` (7), `QuizSesiTest` (3).
- Test MVC: `EdukasiControllerTest` (10), `KontenEdukasiControllerTest` (8).

## Tahap 5, Jadwal dan reminder (branch `fitur/jadwal`)

**Yang dibuat**
- Package `jadwal`:
  - Entity `Jadwal` (abstract, SINGLE_TABLE, diskriminator `tipe`), turunan `JadwalPosyandu` (`POSYANDU`, dengan atribut `namaKegiatan` tersinkron dengan `judul`) dan `JadwalImunisasi` (`IMUNISASI`, dengan `jenisImunisasi` dan `dosisKe >= 1`). Mendukung `isSudahLewat()` dan `isSudahLewat(LocalDateTime)`.
  - Entity `Reminder` (abstract, SINGLE_TABLE, diskriminator `tipe`), turunan `ReminderSekali` (`SEKALI`) dan `ReminderBerulang` (`BERULANG`). Mendukung `isJatuhTempo(LocalDateTime)`, `isJatuhTempoPada(LocalDate)`, `hitungWaktuBerikutnya()`, `hitungWaktuBerikutnya(LocalDateTime)`, `aktifkan()`, `nonaktifkan()`, dan `waktuJatuhTempoSaat(LocalDateTime)`.
  - Enum `Pengulangan` (`HARIAN`, `MINGGUAN`, `BULANAN`) dan `KategoriReminder` (`MAKAN`, `PENGUKURAN`, `LAINNYA`).
  - Entity `LogPengingat` (tabel `log_pengingat` dengan unique constraint `(reminder_id, waktu_jatuh_tempo)`) dan `LogPengingatRepository` untuk catatan pemrosesan idempoten dan notifikasi pengingat in-app.
  - Konfigurasi `JadwalSchedulingConfig` (`@EnableScheduling`, nonaktif di profil `test`) dan `ReminderScheduler` (`@Scheduled`) untuk memeriksa pengingat jatuh tempo secara berkala.
  - Repository `JadwalRepository` dan `ReminderRepository` dengan `join fetch` untuk menghindari query N+1 serta query filter per anak dan daftar pengingat aktif/nonaktif.
  - DTO `JadwalForm`, record `ItemPengingat`, record `HariKalender`, dan record `RingkasanJadwal`.
  - `JadwalService`: validasi domain lengkap, simpan dari form terpadu, detail dengan cek kepemilikan, edit jadwal dan edit pengingat (termasuk ganti periode pengulangan dan peralihan `ReminderSekali` ke/dari `ReminderBerulang`), aktif/nonaktif pengingat (menolak pengaktifan ulang `ReminderSekali` yang sudah lewat), hapus jadwal dan hapus pengingat beserta riwayat lognya, `prosesReminderJatuhTempo()` yang idempoten, manajemen notifikasi in-app, `semuaPengingat(orangTua, dari)`, `pengingatHariIni(orangTua)`, `ringkasanHalaman(email)`, dan `buatKalender(email, bulan, anakId, tanggalDipilih)`.
  - `JadwalController` (`/app/jadwal`): kalender bulanan interaktif, filter tab (`semua`/`jadwal`/`reminder`), filter anak (`anakId`), filter tanggal (`tanggal`), modal tambah/edit/detail, endpoint detail (`/jadwal/{id}`, `/reminder/{id}`), toggle aktif/nonaktif (`/reminder/{id}/toggle`), hapus, pemeriksaan jatuh tempo manual (`/proses-sekarang`), dan tandai notifikasi dibaca (`/notifikasi/{id}/baca`, `/notifikasi/baca-semua`).
- Template `app/jadwal.html` dan skrip `static/js/jadwal.js`: ringkasan KPI, banner notifikasi pengingat in-app, filter tab dan anak, kalender bulanan dengan tanggal yang bisa diklik, kartu jadwal dan pengingat dengan status, modal tambah/edit dinamis, serta modal detail jadwal dan detail pengingat lengkap dengan informasi pengulangan dan riwayat pemrosesan.

**File di luar package jadwal yang diubah**
- `GlobalControllerAdvice`: menambahkan `pengingatHariIni` dan `jumlahPengingatHariIni` ke model halaman `/app/**` untuk lonceng topbar (dari commit awal Tahap 5).
- `layout/fragments.html`: menambahkan titik penanda pada ikon lonceng jika ada pengingat hari ini (dari commit awal Tahap 5).
- `DataSeeder`: mengisi 4 jadwal dan pengingat contoh untuk Siti Rahma mengikuti `state.schedules` di prototype (jika tabel `jadwal` dan `reminder` masih kosong).

**Keputusan desain**
- Pemisahan penyimpanan mengikuti PRD F-07 dan ERD: kategori Posyandu dan Imunisasi masuk tabel `jadwal` (wajib memilih anak), sedangkan Makan, Pengukuran, dan Lainnya masuk tabel `reminder` (anak opsional, mendukung pengulangan).
- Penyelarasan dengan `design/class-diagram.drawio` dan proposal: menambahkan atribut `namaKegiatan` di `JadwalPosyandu`, metode `isSudahLewat()`, `isJatuhTempo(LocalDateTime)`, `hitungWaktuBerikutnya()`, dan `aktifkan()` sambil tetap mempertahankan kompatibilitas dengan `04-CLASS-DESIGN.md` lewat method overloading.
- `ReminderBerulang.hitungWaktuBerikutnya()` menghitung dari tanggal awal dengan `plusMonths(n)` sehingga pengingat bulanan tanggal 31 otomatis menyesuaikan ke 28/29 Februari atau 30 April lalu kembali ke tanggal 31 pada bulan 31 hari.
- Pemrosesan pengingat menggunakan Spring Scheduler (`ReminderScheduler`) dan tabel `log_pengingat` agar tidak terjadi pemrosesan ganda, `ReminderSekali` otomatis nonaktif setelah diproses, `ReminderBerulang` tetap aktif tanpa menggeser tanggal acuan, dan pengingat nonaktif dilewati. Notifikasi tampil di dalam aplikasi (in-app), bukan melalui SMS/WhatsApp/email.
- Pemeriksaan kepemilikan di `JadwalService`: jadwal dicek melalui `orangTua.memiliki(jadwal.getAnak())`, reminder dicek melalui `pemilik.getId()`, dan notifikasi dicek melalui `log.getReminder().getPemilik().getId()`. Data tidak ada menghasilkan 404, data milik orang lain menghasilkan 403.

**Uji**
- `mvnw.cmd clean verify`: 101 test lulus (26 test pada modul jadwal: `JadwalDanReminderTest` 9, `JadwalControllerTest` 13, `ReminderSchedulerTest` 4).

## Tahap 7, Cek nutrisi (branch `fitur/nutrisi`)

**Yang dibuat**
- Package `nutrisi`: entity `Makanan` dan `KomposisiBahan`, kelas `AkgBalita`, `MakananRepository`, `KomposisiBahanRepository`, `NutrisiService`, `NutrisiController` (`/app/nutrisi`), `NutrisiApiController` (`GET /api/nutrisi/cari`), `KontenNutrisiController` (`/admin/konten/bahan`), `SeederNutrisi`.
- DTO: `HitungNutrisiForm`, `BarisBahanForm`, `HasilNutrisi`, `RincianBahan`, `PresetMakanan`, `BahanForm`.
- Template `app/nutrisi.html`, `admin/konten-bahan.html`, skrip `static/js/nutrisi.js`. `admin/fragmen-konten.html` isinya sama persis dengan di `fitur/edukasi` (tab bersama Kelola Konten).
- `SecurityConfig`: satu baris, `/api/nutrisi/**` hanya ORANG_TUA.
- Seeder: 9 bahan dan 4 preset makanan sesuai prototype (hanya jika tabel kosong).

**Keputusan desain**
- Perhitungan gizi selalu di server (`NutrisiService.hitung` membuat `Makanan` sementara lalu memanggil `hitungTotalGizi()`). `nutrisi.js` hanya mengirim ulang form dan mengganti hasil, jadi tidak ada logika gizi di JavaScript.
- Keadaan kalkulator ada di form (tidak disimpan di server). Input tidak valid dikoreksi di DTO (gram kosong atau negatif menjadi 0, porsi dibatasi 1 sampai 50), seperti perilaku prototype.
- Kolom angka yang dikosongkan pengguna (gram atau porsi) tidak boleh menyebabkan HTTP 400. `NutrisiController.aturPengikat` (`@InitBinder("form")`) memasang `PenyuntingAngkaLonggar` untuk tipe `double` dan `int`: kosong atau bukan angka menjadi 0, koma desimal ("12,5") dibaca, lalu setter DTO mengoreksi ke batas wajar.
- Gramasi di komposisi adalah gramasi satu porsi. Total gizi dan total berat dikali jumlah porsi (PRD F-09).
- `Makanan.ubahGramasi` dan `hapusBahan` tersedia dengan indeks (class design) dan dengan objek `BahanMakanan` (class diagram proposal).
- Persentase progress bar memakai `AkgBalita` (AKG balita 1 sampai 3 tahun). Prototype memakai pembagi kasar, jadi angkanya sedikit berbeda.
- Bahan yang masih dipakai preset (atau menu, lewat `DataIntegrityViolationException`) tidak bisa dihapus dan tampil sebagai pesan gagal.

**Catatan untuk tahap lain**
- Tahap 6 (menu): `BahanMakanan` sudah ada di `main` sejak kerangka bersama. Seeder menu harus berjalan setelah `SeederNutrisi` jika membutuhkan bahan.
- Tahap 8 dan 6 memakai file tab bersama `admin/fragmen-konten.html`. Jika berbeda isi, samakan sebelum merge.

**Uji**
- Test baru: `MakananTest`, `AkgBalitaTest`, `HitungNutrisiFormTest`, `PenyuntingAngkaLonggarTest`, `NutrisiControllerTest`, `KontenNutrisiControllerTest`. Jalankan `mvnw.cmd clean verify`.

## Tahap 4: Z-score WHO, laporan pertumbuhan, pantau anak berisiko (branch `fitur/laporan`)

Tahap ini awalnya tidak punya pemilik; dikerjakan oleh PIC Arsitektur. Branch dibuat dari gabungan semua branch fitur (`integrasi`) karena memakai data pengukuran.

**Yang dibuat**
- Data WHO resmi di `src/main/resources/who/` (8 file CSV). Sumber dan cara konversi di `docs/08-ZSCORE-WHO.md` bagian 3.
- `laporan/entity`: `IndikatorWho` (TB_U, BB_U, BB_PB, BB_TB), `StandarWho` (rumus LMS, `zScore`, `nilaiPadaSd`, koreksi WHO di luar +/-3 SD untuk indikator berat), `KunjunganKader`.
- `laporan/service`: `TabelWho`, `PenghitungZScoreWho implements PenghitungRisiko` (aktif kecuali profil `stub`), `DiLuarRentangWhoException`, `LaporanService` (laporan, pantau, kunjungan).
- `laporan/repository`: `PemantauanRepository` (pengukuran terakhir tiap anak, satu query dengan `JOIN FETCH`), `KunjunganKaderRepository`.
- `laporan/dto`: `JenisGrafik`, `LaporanPertumbuhan`, `RingkasanAnakDipantau`, `KunjunganForm`.
- `LaporanController` (`/app/laporan`) + `app/laporan.html` + `static/js/chart-laporan.js`.
- `PantauController` (`/admin/pantau`, `/admin/pantau/{anakId}/kunjungan`) + `admin/pantau.html`.

**Keputusan desain**
- Profil `stub` tidak wajib lagi. `PenghitungRisikoDummy` hanya untuk uji manual.
- `median` dan `batasMinus2Sd` ada di `TabelWho`, bukan di `PenghitungZScoreWho` seperti class design, supaya grafik laporan tidak bergantung pada implementasi penghitung yang aktif.
- `LaporanPertumbuhan` memisah `dataTinggi` dan `dataBerat` (class design: satu `dataAnak`) karena pilihan "Keduanya" butuh dua garis.
- Rentang laporan: pengukuran di tahun terpilih yang tanggalnya kurang dari 6 atau 12 bulan sebelum pengukuran terakhir tahun itu. Tahun bawaan adalah tahun terbaru yang punya data.
- Pantau hanya menampilkan anak Waspada dan Berisiko dari pengukuran terakhir. Modal detail dibuka lewat `?detail=idAnak` (pola sama dengan modal Data Anak).
- `KunjunganKader` memakai `@OnDelete(CASCADE)` agar data anak tetap bisa dihapus orang tua.
- Tanggal lahir anak contoh di `DataSeeder` disesuaikan agar Z-score WHO asli mendekati contoh prototype (Aisyah Normal; Bima, Zahra, Rafa Waspada; Nadia, Fajar Berisiko). Sebelumnya, dengan tanggal lama, semua anak contoh menjadi Berisiko.

**Uji**
- `mvnw.cmd clean verify`: 278 test lulus (baru: `StandarWhoTest` 6, `PenghitungZScoreWhoTest` 5, `LaporanServiceTest` 3, `LaporanPantauControllerTest` 9).
- Uji browser (H2, profil `dev` tanpa `stub`): grafik tinggi dengan median dan -2 SD WHO, mode Keduanya dengan dua sumbu, Pantau dengan filter, modal detail, dan simpan kunjungan.

## Tahap 11: Beranda, dashboard admin, lonceng (branch `fitur/beranda`, lanjutan `fitur/laporan`)

**Yang dibuat**
- `beranda`: `BerandaController` (`/app/beranda`, `/app/pengingat-hari-ini`), `BerandaService`, `RingkasanBeranda`. `HalamanAwalSementaraController` dihapus.
- `admin`: `AdminDashboardController` (`/admin/dashboard`), `DashboardService`, `DashboardRepository`, `RingkasanDashboard`.
- Template `app/beranda.html`, `admin/dashboard.html`, script `chart-beranda.js` dan `chart-admin.js`.
- Lonceng topbar (orang tua) menjadi dropdown "Pengingat Hari Ini" memakai `<details>`; isinya dimuat saat dibuka lewat fragment `layout/fragments :: lonceng-isi`.

**File di luar package sendiri yang diubah**
- `GlobalControllerAdvice`: `currentUser` juga diisi untuk halaman `/admin/**`, jadi topbar admin menampilkan nama, bukan email.
- `layout/fragments.html`, `nutriku.css`, `app.js`: dropdown lonceng dan topbar di layar 375px tidak lagi meluber.
- `AuthControllerTest`: teks sapaan beranda menyesuaikan template baru.

**Keputusan desain**
- Beranda memakai data asli: pengukuran dan penilaian terakhir, grafik tinggi 6 bulan dengan garis -2 SD WHO (dari `LaporanService`), 3 pengingat terdekat (`JadwalService.semuaPengingat`), dan satu menu balita yang cocok (`RekomendasiMenuService`) yang bergiliran per hari.
- Dashboard: KPI orang tua, total anak (plus jumlah yang belum diukur), Normal, Waspada, Berisiko dari pengukuran terakhir tiap anak (query yang sama dengan Pantau), donat, aksi cepat, 5 pengukuran terbaru. Tidak ada angka contoh.
- Isi lonceng dimuat terpisah agar judul pengingat tidak ikut tercetak di setiap halaman. Ini juga menjaga `JadwalControllerTest` (milik fitur jadwal) tetap lulus tanpa diubah.
- `/admin/konten` tidak diubah: sudah mengarah ke tab Modul dan fragmen 4 tab. Tab Data Menu menyusul revisi fitur menu.

**Uji**
- `mvnw.cmd clean verify`: 286 test lulus (baru: `BerandaDashboardControllerTest` 6, `DashboardServiceTest` 1, `BerandaServiceTest` 1).
- Uji browser (H2, profil `dev`): beranda Siti (KPI, alert, grafik, pengingat, menu), lonceng di 1280px dan 375px, dashboard kader.

## Tambahan: Profil orang tua (branch `fitur/profil`)

**Latar belakang**
- Saat uji integrasi, tab Ibu Menyusui di Rekomendasi Menu meminta berat badan ibu, tetapi tidak ada halaman untuk mengisinya. Kolom `berat_badan_ibu` selalu kosong.
- Tim setuju menambah halaman profil (dicatat sebagai F-02a di `docs/01-PRD.md`). Fitur lain tidak perlu diubah karena semua relasi data memakai id pengguna, bukan email.

**Yang dibuat**
- `auth/controller/ProfilController`: `GET/POST /app/profil`, `POST /app/profil/sandi`, `POST /app/profil/email`, `POST /app/profil/email/verifikasi`, `POST /app/profil/email/batal`.
- `auth/dto`: `ProfilEditForm`, `GantiSandiForm`, `GantiEmailForm`. `auth/service/ProfilGagalException`.
- Template `app/profil.html` (kartu Data Diri, Ganti Kata Sandi, Ganti Email).

**File yang diubah**
- `PenggunaService`: `cariOrangTua`, `ubahProfil`, `gantiSandi`, `mintaGantiEmail`, `verifikasiGantiEmail`.
- `OrangTua`: method domain `perbaruiProfil` (RW dihitung ulang, BB ibu dikosongkan jika bukan ibu menyusui) dan `rwDariAlamat` (dipindah dari `RegistrasiService`).
- `OtpVerifikasi`: method `periksa` (terkunci, kedaluwarsa, cocok) dipakai bersama oleh registrasi dan ganti email, jadi aturan OTP hanya ditulis sekali.
- `RegistrasiService`: memakai `OtpVerifikasi.periksa` dan `OrangTua.rwDariAlamat`.
- `layout/fragments.html`: avatar dan nama di topbar menjadi tautan ke `/app/profil` untuk orang tua.
- `DataSeeder`: berat badan ibu contoh untuk Siti (55 kg) dan Lilis (52 kg). Hanya berlaku untuk database baru; database lama bisa diisi lewat halaman profil.

**Keputusan desain**
- Ganti kata sandi dan ganti email wajib memasukkan kata sandi saat ini.
- Email baru diverifikasi OTP agar tidak bisa diganti ke alamat milik orang lain atau salah ketik. Setelah kode benar, sesi login diganti ke email baru (`HttpSessionSecurityContextRepository`), jadi pengguna tidak perlu login ulang. Cookie "Ingat saya" lama otomatis tidak berlaku.
- Field berat badan ibu selalu tampil dengan keterangan "isi jika Anda ibu menyusui", tanpa JavaScript tambahan. Aturan pengosongan ada di entity.

**Uji**
- `mvnw.cmd clean verify`: 89 test lulus (14 baru: `ProfilControllerTest` 10, `UserTest` +2, `OtpVerifikasiTest` +2).
- Uji browser (H2, profil `dev,stub`): buka profil dari avatar, ganti email dengan OTP dari log lalu halaman Data Anak tetap terbuka dengan email baru, tampilan 1280px dan 375px rapi.

