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

 fitur/cek_nutrisi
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
main
