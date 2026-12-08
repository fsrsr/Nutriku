# Nutriku, Starter Kit untuk Claude Code

Paket ini berisi semua dokumen yang dibutuhkan agent Claude Code untuk membangun aplikasi web **Nutriku** (Tugas Besar PBO). Agent membaca `CLAUDE.md` otomatis, lalu mengikuti dokumen di folder `docs/`.

## Isi paket

| File | Isi |
| --- | --- |
| `CLAUDE.md` | Aturan wajib untuk agent: stack, struktur, konvensi, aturan OOP |
| `docs/01-PRD.md` | Product Requirements: tujuan, pengguna, fitur, user story, acceptance criteria |
| `docs/02-ARSITEKTUR.md` | Stack, arsitektur berlapis, struktur package dan folder, konfigurasi |
| `docs/03-ERD.md` | Rancangan database: diagram ERD (Mermaid), tabel, kolom, relasi |
| `docs/04-CLASS-DESIGN.md` | Desain class per package, inheritance, abstract class, interface |
| `docs/05-UI-GUIDE.md` | Cara memindahkan prototype HTML ke Thymeleaf, design token, peta halaman |
| `docs/06-ROADMAP.md` | Tahapan kerja, pembagian per anggota, Definition of Done |
| `docs/07-PROMPTS.md` | Prompt siap tempel untuk tiap tahap di Claude Code |
| `docs/08-ZSCORE-WHO.md` | Rumus z-score WHO dan cara menyiapkan tabel acuan |
| `design/prototype-ui.html` | Prototype UI buatan tim (acuan tampilan) |
| `design/class-diagram.drawio` | Class diagram proposal |

## Langkah menjalankan

### 1. Siapkan perangkat (sekali saja, semua anggota)

- JDK 25 (`java -version` harus menunjukkan 25)
- XAMPP (dipakai untuk database MariaDB). Semua anggota memakai XAMPP agar sama.
- Git dan akun GitHub
- VS Code (Extension Pack for Java, Spring Boot Extension Pack) atau Apache NetBeans terbaru
- Claude Code (`claude` di terminal)

### 2. Buat repo dan masukkan kit ini (PIC Arsitektur)

```bash
mkdir nutriku && cd nutriku
git init
# salin seluruh isi folder nutriku-kit ke sini (CLAUDE.md, docs/, design/)
git add . && git commit -m "docs: starter kit Nutriku"
```

Buat repo di GitHub, lalu push. Undang semua anggota.

### 3. Buat database kosong (XAMPP)

1. Buka XAMPP Control Panel, klik **Start** pada modul **MySQL** (isinya MariaDB) dan **Apache** (untuk phpMyAdmin).
2. Buka http://localhost/phpmyadmin, pilih tab **SQL**, jalankan:

```sql
CREATE DATABASE nutriku CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'nutriku'@'localhost' IDENTIFIED BY 'nutriku123';
CREATE USER 'nutriku'@'127.0.0.1' IDENTIFIED BY 'nutriku123';
GRANT ALL PRIVILEGES ON nutriku.* TO 'nutriku'@'localhost';
GRANT ALL PRIVILEGES ON nutriku.* TO 'nutriku'@'127.0.0.1';
FLUSH PRIVILEGES;
```

Catatan XAMPP:
- Modul MySQL harus menyala setiap kali menjalankan aplikasi (`./mvnw spring-boot:run`). Test (`./mvnw clean verify`) tidak butuh XAMPP karena memakai H2.
- Jika modul MySQL gagal start karena port 3306 dipakai, matikan layanan MySQL lain di Windows (Services) atau ubah port di XAMPP dan di `DB_URL`.
- Saat start, log Hibernate mungkin menampilkan peringatan versi MariaDB XAMPP lebih lama dari versi minimum yang didukung. Peringatan ini aman diabaikan untuk proyek ini.
- Jangan pakai user `root` tanpa password di config. Pakai user `nutriku` di atas (atau set `DB_USER` dan `DB_PASS`).

### 4. Jalankan Claude Code tahap demi tahap

Buka terminal di folder repo, jalankan `claude`, lalu tempel prompt dari `docs/07-PROMPTS.md` **satu tahap per sesi**, berurutan:

| Tahap | Isi | Siapa |
| --- | --- | --- |
| 0 | Setup project Spring Boot, config, layout, CSS | PIC Arsitektur |
| 1 | Auth, User, OrangTua, Admin, registrasi 3 langkah | PIC Arsitektur |
| 2 | Data Anak | PIC Arsitektur |
| 3 sampai 10 | Fitur masing-masing anggota (boleh paralel, beda branch) | Anggota 2 sampai 7 |
| 11 | Beranda dan dashboard admin (menyatukan semua fitur) | PIC Arsitektur |
| 12 | Uji menyeluruh dan rapikan | Semua |

Setelah tiap tahap:

```bash
./mvnw clean verify          # build + test harus hijau
./mvnw spring-boot:run       # buka http://localhost:8080
git add . && git commit -m "feat: <nama tahap>"
git push origin <nama-branch>
```

Lalu buat pull request ke `main`, minta satu anggota lain mengecek.

### 5. Akun demo (dibuat otomatis oleh seeder)

| Peran | Email | Kata sandi |
| --- | --- | --- |
| Orang Tua | siti.rahma@nutriku.id | nutriku123 |
| Admin/Kader | kader.margasari@nutriku.id | nutriku123 |

## Hal yang perlu diputuskan tim sebelum mulai

1. **Nama aplikasi.** Proposal memakai "Nutriva", prototype memakai "Nutriku". Kit ini memakai **Nutriku** mengikuti prototype. Kalau mau Nutriva, cari dan ganti sebelum Tahap 0.
2. **Registrasi.** Prototype memakai OTP di langkah 3 dan tidak meminta data anak saat daftar. Kit ini mengikuti prototype, dengan OTP versi sederhana (kode ditampilkan di log server saat mode dev, lihat PRD F-02). Data anak diisi setelah login.
3. **API key chatbot.** Ambil API key Gemini gratis di Google AI Studio, simpan di environment variable `GEMINI_API_KEY`. Tanpa key, chatbot otomatis memakai mesin cadangan berbasis aturan.
4. **Tabel WHO.** Unduh tabel LMS WHO sesuai `docs/08-ZSCORE-WHO.md` sebelum Tahap 4.

## Aturan emas saat memakai agent

- Satu sesi Claude Code = satu tahap. Jangan minta semua fitur sekaligus.
- Selalu minta agent membaca `docs/` yang relevan dulu (prompt di `07-PROMPTS.md` sudah memuatnya).
- Cek hasil di browser setiap tahap. Kalau ada yang salah, minta perbaikan di sesi yang sama.
- Pastikan setiap anggota **memahami** class di fiturnya. Dosen akan bertanya, dan nilai PBO ada di pemahaman OOP, bukan hanya kode yang jalan.
