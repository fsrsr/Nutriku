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
