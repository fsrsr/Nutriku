# CLAUDE.md, aturan proyek Nutriku

Kamu sedang membangun **Nutriku**, aplikasi web pemantau tumbuh kembang anak untuk pencegahan stunting (wilayah Kelurahan Margasari, Bandung). Ini Tugas Besar mata kuliah **Pemrograman Berorientasi Objek (PBO)**, jadi kualitas desain OOP sama pentingnya dengan fitur yang jalan.

## Baca dulu sebelum mengerjakan apa pun

- `docs/01-PRD.md` untuk kebutuhan fitur dan acceptance criteria
- `docs/02-ARSITEKTUR.md` untuk struktur dan konvensi
- `docs/03-ERD.md` untuk tabel dan relasi
- `docs/04-CLASS-DESIGN.md` untuk class yang wajib ada
- `docs/05-UI-GUIDE.md` dan `design/prototype-ui.html` untuk tampilan

Kalau dokumen bertentangan, urutan prioritas: PRD > Class Design > ERD > UI Guide. Jangan mengarang fitur di luar PRD.

## Stack (jangan diganti)

- Java 25, Spring Boot 3.5.x (atau terbaru yang mendukung Java 25), Maven wrapper (`./mvnw`)
- Spring Web, Spring Data JPA (Hibernate), Spring Security, Validation, Thymeleaf, thymeleaf-extras-springsecurity6, thymeleaf-layout-dialect
- MariaDB bawaan XAMPP (dev dan prod) dengan driver `mariadb-java-client`, H2 (mode MariaDB) hanya untuk test. Jangan pakai fitur SQL khusus MySQL 8 yang tidak ada di MariaDB; cukup lewat JPA/JPQL.
- Frontend: Thymeleaf + CSS sendiri (`static/css/nutriku.css`) + Chart.js + Lucide icons (CDN). **Tanpa** Bootstrap, Tailwind, React, atau framework JS lain.
- Chatbot: Gemini API lewat `RestClient` Spring

## Struktur package

Package per fitur: `com.nutriku.<fitur>` berisi sub-package `entity`, `repository`, `service`, `controller`, `dto` sesuai kebutuhan. Daftar lengkap ada di `docs/02-ARSITEKTUR.md`. Jangan menaruh class fitur di package fitur lain.

## Aturan OOP (wajib, dinilai dosen)

1. Semua atribut entity `private` (atau `protected` di abstract class induk). Akses lewat getter/setter. **Jangan pakai Lombok**, tulis getter/setter manual supaya encapsulation terlihat.
2. Hierarki inheritance di `docs/04-CLASS-DESIGN.md` harus diimplementasikan persis, termasuk method `abstract` yang di-override di turunan dengan `@Override`.
3. Interface `PenghitungRisiko` dan `ChatbotEngine` wajib ada dan dipakai lewat tipe interface (polymorphism), bukan lewat class konkret.
4. Logika bisnis ada di method domain atau Service, **bukan** di Controller atau template.
5. Inheritance entity memakai `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)` dengan `@DiscriminatorColumn`, kecuali disebut lain di ERD.
6. Gunakan enum Java untuk nilai tetap (Role, JenisKelamin, StatusGizi, dll), disimpan sebagai `@Enumerated(EnumType.STRING)`.
7. Setiap class dan method public diberi Javadoc singkat berbahasa Indonesia.

## Konvensi kode

- Nama class, method, variabel memakai Bahasa Indonesia sesuai class design (contoh `hitungUsiaBulan()`), kecuali istilah teknis Spring (`Controller`, `Repository`, `Service`).
- Controller mengembalikan nama template Thymeleaf. Endpoint JSON hanya dua: `POST /api/chatbot/pesan` dan `GET /api/nutrisi/cari`.
- Form memakai DTO + Bean Validation (`@NotBlank`, `@Positive`, dll), error ditampilkan dengan `th:errors`.
- Pesan sukses/gagal lewat flash attribute dan ditampilkan sebagai toast.
- Tanggal format Indonesia (`dd MMM yyyy`), angka desimal koma di tampilan.
- Semua teks UI berbahasa Indonesia.

## Keamanan

- Password di-hash BCrypt. Role `ORANG_TUA` dan `ADMIN`. URL `/admin/**` hanya ADMIN, `/app/**` hanya ORANG_TUA.
- Orang tua hanya boleh melihat dan mengubah data anaknya sendiri. Selalu cek kepemilikan di Service (bukan hanya sembunyikan di UI).
- CSRF aktif. Request fetch dari JavaScript membaca token dari `<meta name="_csrf">`.
- API key dan password DB dari environment variable, tidak boleh ditulis di kode atau di-commit.
- Escape output (pakai `th:text`, bukan `th:utext`, kecuali untuk konten yang sudah dibersihkan).

## Test

- Unit test JUnit 5 untuk setiap method domain yang berisi logika (z-score, hitung gizi, waktu reminder, pemilihan menu, cek jawaban quiz, deteksi darurat).
- Minimal satu `@WebMvcTest` atau `@SpringBootTest` per controller utama.
- `./mvnw clean verify` harus lulus sebelum tahap dianggap selesai.

## Cara bekerja

- Kerjakan hanya tahap yang diminta di prompt. Jangan menyentuh package fitur lain kecuali disebut.
- Sebelum menulis kode, tampilkan rencana singkat (file yang akan dibuat/diubah), lalu kerjakan.
- Setelah selesai, jalankan build dan test, lalu laporkan: file yang dibuat, cara mengecek di browser, dan sisa pekerjaan.
- Jangan menulis em dash di teks UI maupun dokumen.
