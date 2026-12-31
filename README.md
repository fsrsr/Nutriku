# Nutriku

Nutriku adalah aplikasi web untuk memantau tumbuh kembang anak dan membantu pencegahan stunting di Kelurahan Margasari, Bandung. Orang tua mencatat pengukuran anak, melihat laporan pertumbuhan berdasarkan standar WHO, mengatur jadwal posyandu, dan mendapat rekomendasi menu. Kader memantau anak yang berisiko.

Proyek ini adalah Tugas Besar mata kuliah Pemrograman Berorientasi Objek (PBO), Telkom University.

## Status pengerjaan

Terakhir diperbarui: 15 Des 2026. Acuan progres yang paling akurat adalah branch `main` di GitHub dan [`docs/09-JEJAK-PENGERJAAN.md`](docs/09-JEJAK-PENGERJAAN.md).

| Tahap | Isi | Branch | Status |
| --- | --- | --- | --- |
| 0 | Setup project, layout, CSS, landing, halaman error | `main` | Selesai |
| 1 | Login, registrasi 3 langkah + OTP, akun demo | `fitur/auth` | Selesai |
| - | Kerangka bersama laporan dan nutrisi | `fitur/kerangka-bersama` | Selesai |
| 2 | Data anak dan anak aktif | `fitur/anak` | Selesai |
| 3 | Catatan pengukuran | `fitur/pengukuran` | Sedang dikerjakan |
| 4 | Z-score WHO, laporan, pantau anak berisiko | `fitur/laporan` | Belum |
| 5 | Jadwal dan reminder | `fitur/jadwal` | Selesai |
| 6 | Rekomendasi menu + kelola menu | `fitur/menu` | Belum |
| 7 | Cek nutrisi + kelola bahan | `fitur/nutrisi` | Belum |
| 8 | Edukasi dan quiz | `fitur/edukasi` | Belum |
| 9 | Forum diskusi | `fitur/forum` | Belum |
| 10 | Chatbot AI | `fitur/chatbot` | Belum |
| 11 | Beranda, dashboard admin, lonceng | `fitur/beranda` | Belum |
| 12 | Uji menyeluruh dan rapikan | `rilis` | Belum |

Pembagian PIC per tahap ada di [`docs/06-ROADMAP.md`](docs/06-ROADMAP.md).

## Teknologi

- Java 25, Spring Boot 3.5 (Web, Security, Data JPA, Validation)
- Thymeleaf + CSS sendiri (`static/css/nutriku.css`), Chart.js, ikon Lucide
- MariaDB bawaan XAMPP untuk aplikasi, H2 untuk test
- Gemini API untuk chatbot

## Menjalankan di laptop (Windows)

### 1. Prasyarat

- JDK 25 (`java -version` harus menunjukkan 25)
- XAMPP
- Git
- Apache NetBeans atau VS Code (Extension Pack for Java)

### 2. Siapkan database (sekali saja)

1. Buka XAMPP Control Panel, klik **Start** pada modul **MySQL** (isinya MariaDB) dan **Apache** (untuk phpMyAdmin).
2. Buka http://localhost/phpmyadmin, pilih tab **SQL**, lalu jalankan:

```sql
CREATE DATABASE nutriku CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'nutriku'@'localhost' IDENTIFIED BY 'nutriku123';
CREATE USER 'nutriku'@'127.0.0.1' IDENTIFIED BY 'nutriku123';
GRANT ALL PRIVILEGES ON nutriku.* TO 'nutriku'@'localhost';
GRANT ALL PRIVILEGES ON nutriku.* TO 'nutriku'@'127.0.0.1';
FLUSH PRIVILEGES;
```

Tabel dibuat otomatis oleh aplikasi saat pertama kali jalan.

### 3. Jalankan aplikasi

Pastikan modul MySQL di XAMPP menyala, lalu pilih salah satu cara:

- **CMD**, dari folder proyek:
  ```
  mvnw.cmd spring-boot:run
  ```
- **NetBeans**: File > Open Project, pilih folder proyek, lalu klik **Run**. Jika port 8080 sudah dipakai program lain, isi Properties > Run > VM Options dengan `-Dserver.port=8081`.

Buka http://localhost:8080 (atau http://localhost:8081).

Catatan:
- Jika modul MySQL gagal start karena port 3306 dipakai, matikan layanan MySQL lain di Windows (Services).
- Saat start, Hibernate mungkin menampilkan peringatan versi MariaDB XAMPP. Peringatan ini aman diabaikan.

## Akun demo

Dibuat otomatis saat aplikasi berjalan di profil `dev`. Semua akun memakai kata sandi **`nutriku123`**. Saat login, pilih peran yang sesuai.

| Peran | Nama | Email | Anak |
| --- | --- | --- | --- |
| Admin / Kader | Kader Margasari | `kader.margasari@nutriku.id` | - |
| Orang Tua | Siti Rahma | `siti.rahma@nutriku.id` | Aisyah, Bima |
| Orang Tua | Ibu Rina | `ibu.rina@nutriku.id` | Zahra Aulia |
| Orang Tua | Ibu Dewi | `ibu.dewi@nutriku.id` | Fajar Pratama |
| Orang Tua | Ibu Lilis | `ibu.lilis@nutriku.id` | Nadia Putri |
| Orang Tua | Ibu Maya | `ibu.maya@nutriku.id` | Rafa Alfarizi |

Saat mendaftar akun baru di profil `dev`, kode OTP tidak dikirim ke email, tetapi dicetak di log aplikasi (`[OTP] email=... kode=...`).

## Profil dan konfigurasi

| Profil | Kegunaan |
| --- | --- |
| `dev` | Bawaan. MariaDB XAMPP, akun demo dibuat otomatis, OTP dicetak di log. |
| `stub` | Opsional. Mengganti penghitung WHO dengan penghitung sementara (selalu Normal), hanya untuk uji. Sejak Tahap 4 cukup `dev`. |
| `prod` | Untuk server. Tanpa akun demo, koneksi database wajib dari environment variable. |
| `test` | Dipakai otomatis oleh test, memakai database H2 di memori. |

Mengganti profil: VM Options `-Dspring.profiles.active=dev`, atau environment variable `SPRING_PROFILES_ACTIVE`.

| Environment variable | Isi |
| --- | --- |
| `DB_USER`, `DB_PASS` | User dan kata sandi database (di `dev` bawaannya `nutriku` / `nutriku123`) |
| `DB_URL` | Alamat JDBC database (hanya profil `prod`) |
| `GEMINI_API_KEY` | API key Gemini dari Google AI Studio. Tanpa key, chatbot memakai mesin cadangan berbasis aturan. |
| `NUTRIKU_REMEMBER_KEY` | Kunci fitur "Ingat saya". Jika kosong, dibuat acak setiap aplikasi start. |
| `NUTRIKU_UPLOAD_DIR` | Folder unggahan (bawaan `uploads`) |

**Jangan pernah menulis API key atau kata sandi asli di kode atau meng-commit-nya.** Simpan di environment variable.

## Test

```
mvnw.cmd clean verify
```

Build dan semua test harus lulus sebelum membuat pull request. Test memakai H2, jadi tidak butuh XAMPP.

## Alur kerja tim

1. Sebelum mulai, ambil `main` terbaru:
   ```
   git checkout main
   git pull
   ```
2. Buat branch untuk tahapmu, misalnya `git checkout -b fitur/jadwal`. Jika branch sudah ada, jalankan `git merge main` di branch itu.
3. Kerjakan satu tahap saja, lalu pastikan `mvnw.cmd clean verify` lulus.
4. Commit dengan pesan singkat, misalnya `Tahap 5: jadwal dan reminder`.
5. **Push semua commit dulu, baru merge PR.** Commit yang di-push setelah PR di-merge tidak ikut masuk `main` dan butuh PR baru.
6. Buat pull request ke `main` dan minta satu anggota lain mengecek.
7. Saat tahapmu selesai, perbarui baris statusnya di README ini dan tambahkan entri di [`docs/09-JEJAK-PENGERJAAN.md`](docs/09-JEJAK-PENGERJAAN.md).

## Memakai Claude Code

- Satu sesi Claude Code untuk satu tahap. Tempel prompt tahapmu dari [`docs/07-PROMPTS.md`](docs/07-PROMPTS.md), dan sebutkan bahwa kamu memakai Windows CMD (`mvnw.cmd`).
- Agent otomatis membaca `CLAUDE.md` (aturan proyek, OOP, dan keamanan).
- Cek hasil di browser setiap tahap. Kalau ada yang salah, minta perbaikan di sesi yang sama.
- Pahami class di fiturmu sendiri. Dosen akan bertanya, dan nilai PBO ada di pemahaman OOP, bukan hanya kode yang jalan.

## Demo online sementara (opsional)

Untuk menunjukkan aplikasi dari laptop ke HP atau ke orang lain, bisa memakai Cloudflare Tunnel (gratis):

1. Pasang sekali: `winget install --id Cloudflare.cloudflared`
2. Jalankan aplikasi dengan VM Options `-Dserver.port=8081 -Dserver.forward-headers-strategy=framework`
3. Di CMD: `cloudflared tunnel --url http://localhost:8081`, lalu bagikan link `https://....trycloudflare.com` yang muncul.
4. Tekan `Ctrl+C` untuk mematikan.

Link hanya hidup selama laptop, XAMPP, aplikasi, dan tunnel menyala. Siapa pun yang punya link bisa masuk dengan akun demo, jadi bagikan hanya ke orang yang dipercaya dan matikan setelah selesai.

## Dokumen

| File | Isi |
| --- | --- |
| `CLAUDE.md` | Aturan proyek: stack, struktur, konvensi, aturan OOP, keamanan |
| `docs/01-PRD.md` | Kebutuhan fitur, user story, acceptance criteria |
| `docs/02-ARSITEKTUR.md` | Arsitektur berlapis, struktur package dan folder, konfigurasi |
| `docs/03-ERD.md` | Rancangan database: ERD, tabel, kolom, relasi |
| `docs/04-CLASS-DESIGN.md` | Desain class per package, inheritance, interface |
| `docs/05-UI-GUIDE.md` | Panduan memindahkan prototype ke Thymeleaf, design token |
| `docs/06-ROADMAP.md` | Urutan tahap, pembagian per anggota, Definition of Done |
| `docs/07-PROMPTS.md` | Prompt Claude Code untuk tiap tahap |
| `docs/08-ZSCORE-WHO.md` | Rumus z-score WHO dan tabel acuan |
| `docs/09-JEJAK-PENGERJAAN.md` | Catatan apa yang dikerjakan dan diputuskan di setiap tahap |
| `design/prototype-ui.html` | Prototype UI (acuan tampilan) |
| `design/class-diagram.drawio` | Class diagram proposal |
