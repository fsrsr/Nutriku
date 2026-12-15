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

## Tahap 5, Jadwal dan reminder (branch `fitur/jadwal`)

**Yang dibuat**
- Package `jadwal`:
  - Entity `Jadwal` (abstract, SINGLE_TABLE, diskriminator `tipe`), turunan `JadwalPosyandu` (`POSYANDU`) dan `JadwalImunisasi` (`IMUNISASI`).
  - Entity `Reminder` (abstract, SINGLE_TABLE, diskriminator `tipe`), turunan `ReminderSekali` (`SEKALI`) dan `ReminderBerulang` (`BERULANG`).
  - Enum `Pengulangan` (`HARIAN`, `MINGGUAN`, `BULANAN`) dan `KategoriReminder` (`MAKAN`, `PENGUKURAN`, `LAINNYA`).
  - Repository `JadwalRepository` dan `ReminderRepository` dengan `join fetch` untuk menghindari query N+1.
  - DTO `JadwalForm`, record `ItemPengingat`, dan record `HariKalender`.
  - `JadwalService`: simpan dari satu form terpadu (Posyandu/Imunisasi ke `Jadwal`, lainnya ke `ReminderSekali`/`ReminderBerulang`), hapus dengan cek kepemilikan, `semuaPengingat(orangTua, dari)` menggabungkan keduanya secara polimorfik lewat `hitungWaktuBerikutnya()`, `pengingatHariIni(orangTua)` untuk lonceng topbar, dan `buatKalender(email, bulan)`.
  - `JadwalController` (`/app/jadwal`): navigasi bulan `?bulan=YYYY-MM`, tambah via modal, hapus jadwal dan hapus reminder.
- Template `app/jadwal.html` dan skrip `static/js/jadwal.js` (kalender bulanan, daftar pengingat gabungan, modal tambah dengan field dinamis sesuai kategori).

**File di luar package jadwal yang diubah**
- `GlobalControllerAdvice`: menambahkan `pengingatHariIni` dan `jumlahPengingatHariIni` ke model halaman `/app/**` untuk lonceng topbar.
- `layout/fragments.html`: menambahkan titik penanda pada ikon lonceng jika ada pengingat hari ini.
- `DataSeeder`: mengisi 4 jadwal dan pengingat contoh untuk Siti Rahma mengikuti `state.schedules` di prototype (jika tabel `jadwal` dan `reminder` masih kosong).

**Keputusan desain**
- Pemisahan penyimpanan mengikuti PRD F-07 dan ERD: kategori Posyandu dan Imunisasi masuk tabel `jadwal` (wajib memilih anak), sedangkan Makan, Pengukuran, dan Lainnya masuk tabel `reminder` (anak opsional, mendukung pengulangan).
- `ReminderBerulang.hitungWaktuBerikutnya()` menghitung dari tanggal awal dengan `plusMonths(n)` sehingga pengingat bulanan tanggal 31 otomatis menyesuaikan ke 28/29 Februari atau 30 April lalu kembali ke tanggal 31 pada bulan 31 hari.
- `Reminder.isJatuhTempoPada(LocalDate)` memanggil metode polimorfik `hitungWaktuBerikutnya(hari.atStartOfDay())` sehingga kalender dan lonceng bekerja konsisten untuk pengingat sekali maupun berulang.
- Pemeriksaan kepemilikan di `JadwalService`: jadwal dicek melalui `orangTua.memiliki(jadwal.getAnak())`, sedangkan reminder dicek melalui `pemilik.getId()`. Data tidak ada menghasilkan 404, data milik orang lain menghasilkan 403.

**Uji**
- `mvnw.cmd clean verify`: 88 test lulus (13 baru: `JadwalDanReminderTest` 5, `JadwalControllerTest` 8).
