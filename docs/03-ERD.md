# 03. Rancangan Database (ERD)

Nama database: `nutriku` (MariaDB bawaan XAMPP, utf8mb4). Semua tabel punya `id BIGINT AUTO_INCREMENT` sebagai primary key, dan tabel utama punya `dibuat_pada` dan `diubah_pada` (dari `BaseEntity`). Nama tabel dan kolom snake_case.

Hierarki class disimpan dengan **SINGLE_TABLE**: satu tabel per hierarki, kolom `tipe` sebagai diskriminator, kolom milik turunan boleh NULL.

## 1. Diagram

```mermaid
erDiagram
  USERS ||--o{ ANAK : "memiliki (orang tua)"
  USERS ||--o{ REMINDER : membuat
  USERS ||--o{ HASIL_QUIZ : mengerjakan
  USERS ||--o{ PROGRES_BELAJAR : punya
  USERS ||--o{ KONTEN_FORUM : menulis
  USERS ||--o{ SUKA : memberi
  USERS ||--o{ PESAN_CHAT : mengirim
  USERS ||--o{ KUNJUNGAN_KADER : "mencatat (admin)"
  ANAK ||--o{ PENGUKURAN : memiliki
  ANAK ||--o{ JADWAL : untuk
  ANAK |o--o{ REMINDER : "untuk (opsional)"
  ANAK ||--o{ KUNJUNGAN_KADER : dikunjungi
  PENGUKURAN ||--|| PENILAIAN_RISIKO : menghasilkan
  MENU ||--o{ BAHAN_MENU : terdiri
  BAHAN_MAKANAN ||--o{ BAHAN_MENU : dipakai
  MAKANAN ||--|{ KOMPOSISI_BAHAN : "terdiri dari"
  BAHAN_MAKANAN ||--o{ KOMPOSISI_BAHAN : dipakai
  MODUL ||--|{ MATERI : berisi
  MODUL ||--|| QUIZ : "ditutup dengan"
  QUIZ ||--|{ SOAL : berisi
  QUIZ ||--o{ HASIL_QUIZ : dinilai
  MODUL ||--o{ PROGRES_BELAJAR : dilacak
  KONTEN_FORUM ||--o{ KONTEN_FORUM : "komentar milik postingan"
  KONTEN_FORUM ||--o{ SUKA : disukai

  USERS {
    bigint id PK
    varchar tipe "ORANG_TUA | ADMIN"
    varchar nama
    varchar email UK
    varchar password_hash
    varchar no_hp
    varchar role
    boolean aktif
    varchar status_pengguna "orang tua"
    varchar alamat "orang tua"
    varchar rw "orang tua"
    double berat_badan_ibu "orang tua, nullable"
    varchar wilayah_kerja "admin"
  }
  OTP_VERIFIKASI {
    bigint id PK
    varchar email
    varchar kode_hash
    datetime kedaluwarsa
    int percobaan
    boolean terpakai
  }
  ANAK {
    bigint id PK
    bigint orang_tua_id FK
    varchar nama
    date tanggal_lahir
    varchar jenis_kelamin
  }
  PENGUKURAN {
    bigint id PK
    bigint anak_id FK
    date tanggal_ukur
    double berat_badan
    double tinggi_badan
    varchar catatan
  }
  PENILAIAN_RISIKO {
    bigint id PK
    bigint pengukuran_id FK,UK
    int usia_bulan
    double z_tb_u
    double z_bb_u
    double z_bb_tb
    varchar status
    varchar saran
  }
  JADWAL {
    bigint id PK
    varchar tipe "POSYANDU | IMUNISASI"
    bigint anak_id FK
    varchar judul
    date tanggal
    time jam
    varchar lokasi
    varchar catatan
    varchar jenis_imunisasi "imunisasi"
    int dosis_ke "imunisasi"
  }
  REMINDER {
    bigint id PK
    varchar tipe "SEKALI | BERULANG"
    bigint pemilik_id FK
    bigint anak_id FK "nullable"
    varchar judul
    varchar kategori
    date tanggal
    time jam
    boolean aktif
    varchar pengulangan "berulang"
  }
  MENU {
    bigint id PK
    varchar tipe "BALITA | IBU_MENYUSUI"
    varchar nama
    varchar deskripsi
    varchar foto_path
    varchar waktu_makan
    double kalori
    varchar label_gizi "dipisah koma"
    int usia_min_bulan "balita"
    int usia_maks_bulan "balita"
    int usia_bayi_min_bulan "ibu"
    int usia_bayi_maks_bulan "ibu"
    double bb_ibu_min "ibu"
    double bb_ibu_maks "ibu"
  }
  BAHAN_MENU {
    bigint id PK
    bigint menu_id FK
    bigint bahan_id FK
    double gram
  }
  BAHAN_MAKANAN {
    bigint id PK
    varchar nama UK
    double protein
    double karbohidrat
    double lemak
    double vitamin_a
    double vitamin_c
    double kalsium
    double zat_besi
  }
  MAKANAN {
    bigint id PK
    varchar nama UK
    int jumlah_porsi
  }
  KOMPOSISI_BAHAN {
    bigint id PK
    bigint makanan_id FK
    bigint bahan_id FK
    double gram
  }
  MODUL {
    bigint id PK
    varchar judul
    varchar kategori
    varchar ringkasan
    int durasi_menit
    varchar gambar_path
  }
  MATERI {
    bigint id PK
    varchar tipe "VIDEO | TEKS"
    bigint modul_id FK
    varchar judul
    int urutan
    varchar url_youtube "video"
    text isi "teks"
  }
  QUIZ {
    bigint id PK
    bigint modul_id FK,UK
  }
  SOAL {
    bigint id PK
    bigint quiz_id FK
    varchar pertanyaan
    varchar pilihan_a
    varchar pilihan_b
    varchar pilihan_c
    varchar pilihan_d "nullable"
    char kunci
    varchar pembahasan
  }
  HASIL_QUIZ {
    bigint id PK
    bigint pengguna_id FK
    bigint quiz_id FK
    int skor
    int jumlah_benar
    int jumlah_salah
    datetime dikerjakan_pada
  }
  PROGRES_BELAJAR {
    bigint id PK
    bigint pengguna_id FK
    bigint modul_id FK
    boolean selesai
    date tanggal_selesai
  }
  KONTEN_FORUM {
    bigint id PK
    varchar tipe "POSTINGAN | KOMENTAR"
    bigint penulis_id FK
    text isi
    varchar judul "postingan"
    varchar kategori "postingan"
    bigint postingan_id FK "komentar"
  }
  SUKA {
    bigint id PK
    bigint konten_id FK
    bigint pengguna_id FK
  }
  PESAN_CHAT {
    bigint id PK
    bigint pengguna_id FK
    text pertanyaan
    text jawaban
    boolean darurat
    varchar engine
  }
  KUNJUNGAN_KADER {
    bigint id PK
    bigint anak_id FK
    bigint admin_id FK
    date tanggal_rencana
    varchar catatan
  }
```

## 2. Catatan tabel

| Tabel | Class | Catatan |
| --- | --- | --- |
| `users` | `User` (abstract), `OrangTua`, `Admin` | Diskriminator `tipe`. Email unik |
| `otp_verifikasi` | `OtpVerifikasi` | Kode disimpan dalam bentuk hash BCrypt |
| `anak` | `Anak` | FK `orang_tua_id` ke `users`, `ON DELETE CASCADE` dari sisi JPA (`orphanRemoval`) |
| `pengukuran` | `Pengukuran` | Index `(anak_id, tanggal_ukur)` |
| `penilaian_risiko` | `PenilaianRisiko` | One-to-one dengan pengukuran (komposisi) |
| `jadwal` | `Jadwal` (abstract), `JadwalPosyandu`, `JadwalImunisasi` | Diskriminator `tipe` |
| `reminder` | `Reminder` (abstract), `ReminderSekali`, `ReminderBerulang` | Diskriminator `tipe` |
| `menu` | `Menu` (abstract), `MenuBalita`, `MenuIbuMenyusui` | Diskriminator `tipe` |
| `bahan_menu` | `BahanMenu` | Komposisi bahan untuk detail menu |
| `bahan_makanan` | `BahanMakanan` + `KandunganGizi` (`@Embeddable`) | Kolom gizi per 100 g |
| `makanan`, `komposisi_bahan` | `Makanan`, `KomposisiBahan` | Preset makanan untuk cek nutrisi |
| `materi` | `Materi` (abstract), `MateriVideo`, `MateriTeks` | Diskriminator `tipe` |
| `konten_forum` | `KontenForum` (abstract), `Postingan`, `Komentar` | Diskriminator `tipe`, komentar menunjuk `postingan_id` |
| `suka` | `Suka` | Unique `(konten_id, pengguna_id)` |
| `kunjungan_kader` | `KunjunganKader` | Dibuat dari tombol Jadwalkan Kunjungan (F-15) |

Constraint penting:
- `users.email` unique
- `suka (konten_id, pengguna_id)` unique
- `progres_belajar (pengguna_id, modul_id)` unique
- `penilaian_risiko.pengukuran_id` unique
- `quiz.modul_id` unique

## 3. Mapping enum

| Enum | Nilai |
| --- | --- |
| `Role` | ORANG_TUA, ADMIN |
| `StatusPengguna` | IBU_MENYUSUI, ORANG_TUA_BALITA, KEDUANYA |
| `JenisKelamin` | LAKI_LAKI, PEREMPUAN |
| `StatusGizi` | NORMAL, WASPADA, BERISIKO |
| `Pengulangan` | HARIAN, MINGGUAN, BULANAN |
| `KategoriReminder` | MAKAN, PENGUKURAN, LAINNYA |
| `WaktuMakan` | SARAPAN, MAKAN_SIANG, MAKAN_MALAM |
| `KategoriForum` | MPASI, NUTRISI, RESEP, PERTUMBUHAN |

Semua disimpan sebagai `VARCHAR` (`EnumType.STRING`).
