# 02. Arsitektur dan Teknologi

## 1. Gambaran

Nutriku adalah **satu aplikasi Spring Boot** dengan arsitektur berlapis (layered MVC). Halaman HTML dirender di server oleh Thymeleaf. Data disimpan di MariaDB (bawaan XAMPP) lewat JPA. Satu-satunya layanan luar adalah Gemini API untuk chatbot.

```
Browser (HTML + nutriku.css + Chart.js + Lucide, dari Thymeleaf)
   │  request halaman / form   │  fetch JSON (chatbot, cari makanan)
   ▼                           ▼
Controller (@Controller)     ApiController (@RestController)
   ▼
Service (logika bisnis, transaksi, cek kepemilikan)
   ▼                     ▼                       ▼
Repository (JPA)     GeminiEngine → Gemini API   FileStorageService → folder uploads/
   ▼
MariaDB (XAMPP)
```

## 2. Teknologi

| Komponen | Pilihan | Catatan |
| --- | --- | --- |
| Bahasa | Java 25 | |
| Framework | Spring Boot 3.5.x | Web, Data JPA, Security, Validation, Thymeleaf, Mail (opsional) |
| Template | Thymeleaf + Layout Dialect + Extras Spring Security 6 | |
| CSS | `static/css/nutriku.css` (diambil dari prototype) | Tanpa framework CSS |
| JS | Vanilla JS per halaman di `static/js/` | Chart.js 4.4.1 dan Lucide dari CDN |
| Database | MariaDB bawaan XAMPP (driver `mariadb-java-client`) | H2 mode MariaDB untuk test |
| ORM | Spring Data JPA (Hibernate) | `ddl-auto=update` di dev |
| Build | Maven wrapper | |
| Test | JUnit 5, Spring Boot Test, MockMvc | |

## 3. Struktur project

```
nutriku/
├── pom.xml
├── CLAUDE.md
├── docs/  design/
├── uploads/                         (diabaikan git)
└── src/
    ├── main/java/com/nutriku/
    │   ├── NutrikuApplication.java
    │   ├── common/        BaseEntity, exception, util (FormatUtil), FileStorageService, GlobalControllerAdvice
    │   ├── config/        SecurityConfig, WebConfig (resource uploads), GeminiConfig, DataSeeder
    │   ├── auth/          User, OrangTua, Admin, Role, StatusPengguna, OtpVerifikasi, AuthController, RegistrasiService, UserDetailsServiceImpl
    │   ├── anak/          Anak, JenisKelamin, AnakService, AnakController, AnakAktifResolver
    │   ├── pengukuran/    Pengukuran, PengukuranService, PengukuranController
    │   ├── laporan/       PenilaianRisiko, StatusGizi, PenghitungRisiko, PenghitungZScoreWho, StandarWho, LaporanService, LaporanController, PantauController
    │   ├── jadwal/        Jadwal, JadwalPosyandu, JadwalImunisasi, Reminder, ReminderSekali, ReminderBerulang, Pengulangan, JadwalService, JadwalController
    │   ├── menu/          Menu, MenuBalita, MenuIbuMenyusui, WaktuMakan, KriteriaMenu, BahanMenu, RekomendasiMenuService, MenuController
    │   ├── nutrisi/       BahanMakanan, KandunganGizi, Makanan, KomposisiBahan, NutrisiService, NutrisiController, NutrisiApiController
    │   ├── edukasi/       Modul, Materi, MateriVideo, MateriTeks, Quiz, Soal, HasilQuiz, ProgresBelajar, EdukasiService, EdukasiController
    │   ├── forum/         KontenForum, Postingan, Komentar, Suka, KategoriForum, ForumService, ForumController
    │   ├── chatbot/       ChatbotEngine, GeminiEngine, RuleBasedEngine, PemeriksaDarurat, PesanChat, ChatbotService, ChatbotApiController
    │   └── admin/         AdminDashboardController, KontenAdminController, KunjunganKader
    ├── main/resources/
    │   ├── application.yml, application-dev.yml, application-prod.yml
    │   ├── who/           tabel LMS WHO (CSV), lihat 08-ZSCORE-WHO.md
    │   ├── templates/
    │   │   ├── layout/    public.html, app.html, fragments.html (sidebar, topbar, toast, modal, chatbot)
    │   │   ├── public/    landing.html
    │   │   ├── auth/      login.html, register.html
    │   │   ├── app/       beranda, anak, pengukuran, laporan, jadwal, menu, nutrisi, edukasi/*, forum/*
    │   │   ├── admin/     dashboard, konten, pantau
    │   │   └── error/     403.html, 404.html, 500.html
    │   └── static/  css/nutriku.css, js/*.js, img/logo.svg
    └── test/java/com/nutriku/...
```

Sub-package di tiap fitur: `entity`, `repository`, `service`, `controller`, `dto`.

## 4. Routing

| URL | Akses | Keterangan |
| --- | --- | --- |
| `/` | publik | landing |
| `/login`, `/register`, `/register/profil`, `/register/otp` | publik | auth |
| `/app/beranda` | ORANG_TUA | F-04 |
| `/app/anak/**` | ORANG_TUA | F-03, `POST /app/anak/aktif` ganti anak aktif |
| `/app/pengukuran/**` | ORANG_TUA | F-05 |
| `/app/laporan` | ORANG_TUA | F-06 |
| `/app/jadwal/**` | ORANG_TUA | F-07 |
| `/app/menu` | ORANG_TUA | F-08 |
| `/app/nutrisi` | ORANG_TUA | F-09 |
| `/app/edukasi/**` | ORANG_TUA | F-10 |
| `/app/forum/**` | ORANG_TUA, ADMIN (moderasi) | F-11 |
| `/api/chatbot/pesan` | ORANG_TUA | F-12, JSON |
| `/api/nutrisi/cari` | ORANG_TUA | F-09, JSON |
| `/admin/dashboard` | ADMIN | F-13 |
| `/admin/konten/**` | ADMIN | F-14 |
| `/admin/pantau/**` | ADMIN | F-15 |
| `/uploads/**` | login | file gambar |

Pola form: GET tampilkan halaman, POST simpan lalu redirect (PRG) dengan flash message.

## 5. Konfigurasi

`application.yml`
```yaml
spring:
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}
  jpa:
    open-in-view: false
  servlet:
    multipart:
      max-file-size: 2MB
nutriku:
  upload-dir: ${NUTRIKU_UPLOAD_DIR:uploads}
  gemini:
    api-key: ${GEMINI_API_KEY:}
    model: ${GEMINI_MODEL:gemini-2.5-flash}
    base-url: https://generativelanguage.googleapis.com/v1beta
```

`application-dev.yml`
```yaml
spring:
  datasource:
    url: jdbc:mariadb://localhost:3306/nutriku?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Jakarta
    username: ${DB_USER:nutriku}
    password: ${DB_PASS:nutriku123}
    driver-class-name: org.mariadb.jdbc.Driver
  jpa:
    hibernate.ddl-auto: update
    show-sql: false
  thymeleaf:
    cache: false
nutriku:
  seed: true
```

`application-prod.yml` sama, tetapi URL, user, dan password wajib dari environment variable (`DB_URL`, `DB_USER`, `DB_PASS`).

Test memakai H2 mode MariaDB (`src/test/resources/application-test.yml`, `MODE=MariaDB`, `ddl-auto: create-drop`, `nutriku.seed: false`).

## 6. Keputusan teknis

| Topik | Keputusan |
| --- | --- |
| Database | Seluruh tim memakai XAMPP (MariaDB) agar perilaku database sama di semua laptop. Akses lewat JPA/JPQL, hindari SQL native khusus MySQL 8 |
| Inheritance di DB | `SINGLE_TABLE` + kolom diskriminator (sederhana, satu tabel per hierarki) |
| Anak aktif | Disimpan di `HttpSession` (`anakAktifId`), divalidasi kepemilikannya setiap request lewat `AnakAktifResolver` |
| Data layout bersama | `GlobalControllerAdvice` menambah `currentUser`, daftar anak, anak aktif, jumlah pengingat hari ini ke setiap model `/app/**` |
| Z-score | `PenghitungZScoreWho` membaca tabel LMS dari `resources/who/*.csv` saat startup, disimpan di memori |
| OTP | Disimpan di tabel `otp_verifikasi` (hash kode, kedaluwarsa, percobaan) |
| Gambar | Disimpan di folder `uploads/`, path di DB, disajikan lewat `/uploads/**` |
| Chatbot | `RestClient` ke Gemini `generateContent`, timeout 15 detik, fallback ke `RuleBasedEngine` |
| Waktu | Zona `Asia/Jakarta`, tanggal "hari ini" lewat bean `Clock` supaya mudah dites |
| Error | Halaman 403/404/500 custom, exception `DataTidakDitemukanException`, `AksesDitolakException` |

## 7. Alur Git

- Branch `main` selalu bisa jalan. Fitur di branch `fitur/<nama>` (contoh `fitur/pengukuran`).
- Pull request wajib dicek satu anggota lain dan `./mvnw clean verify` hijau.
- File yang tidak di-commit: `target/`, `uploads/`, `.idea/`, `.vscode/`, `nbproject/`, `.env`.
