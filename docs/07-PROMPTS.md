# 07. Prompt untuk Claude Code

Cara pakai: buka terminal di folder repo, pindah ke branch tahap (`git checkout -b fitur/xxx`), jalankan `claude`, tempel prompt tahap tersebut. Satu sesi = satu tahap. Setelah agent selesai, cek di browser, lalu commit.

Kalau hasil kurang sesuai, lanjutkan di sesi yang sama, misalnya: *"Tampilan kartu KPI belum sama dengan prototype, samakan dengan fungsi renderParentDashboard di design/prototype-ui.html."*

---

## Tahap 0, Setup project

```
Baca CLAUDE.md, docs/02-ARSITEKTUR.md, dan docs/05-UI-GUIDE.md.

Tugas Tahap 0:
1. Buat project Spring Boot (Maven wrapper, Java 25, groupId com.nutriku, artifactId nutriku) dengan dependency: web, data-jpa, security, validation, thymeleaf, thymeleaf-extras-springsecurity6, thymeleaf-layout-dialect, mariadb-java-client (database MariaDB dari XAMPP), h2 (test, mode MariaDB), spring-boot-starter-test, spring-security-test, spring-boot-starter-mail (opsional).
2. Buat application.yml, application-dev.yml, application-prod.yml, dan src/test/resources/application-test.yml sesuai docs/02-ARSITEKTUR.md bagian 5.
3. Buat struktur package sesuai docs/02-ARSITEKTUR.md bagian 3 (boleh kosong dengan package-info.java).
4. Buat common/BaseEntity, exception (DataTidakDitemukanException, AksesDitolakException), GlobalExceptionHandler, FormatUtil (tanggal dan angka format Indonesia), FileStorageService (simpan ke folder upload, validasi tipe dan ukuran), bean Clock zona Asia/Jakarta.
5. Salin seluruh CSS dari <style> di design/prototype-ui.html ke static/css/nutriku.css tanpa mengubah nama class.
6. Buat layout/public.html, layout/app.html, layout/fragments.html (logo, sidebar, topbar, toast, modal konfirmasi, slot chatbot) dan static/js/app.js sesuai docs/05-UI-GUIDE.md bagian 4 dan 5.
7. Buat halaman landing (public/landing.html) yang sama persis dengan #view-landing di prototype, dan halaman error 403/404/500.
8. SecurityConfig sementara: / , /css/**, /js/**, /img/** publik, sisanya butuh login (login form dibuat di Tahap 1).
9. Tambahkan .gitignore (target/, uploads/, .idea/, .vscode/, nbproject/, .env, *.log).
10. Jalankan ./mvnw clean verify dan pastikan aplikasi bisa jalan di http://localhost:8080 menampilkan landing.

Tampilkan rencana file dulu, lalu kerjakan. Laporkan cara mengecek hasilnya.
```

## Tahap 1, Auth

```
Baca CLAUDE.md, docs/01-PRD.md (F-01, F-02), docs/03-ERD.md (users, otp_verifikasi), docs/04-CLASS-DESIGN.md bagian 2, dan bagian #view-auth di design/prototype-ui.html.

Tugas Tahap 1:
1. Entity abstract User (SINGLE_TABLE, diskriminator tipe), OrangTua, Admin, enum Role dan StatusPengguna, OtpVerifikasi, beserta repository.
2. UserDetailsServiceImpl, SecurityConfig lengkap: form login di /login, remember-me, role-based (/app/** ORANG_TUA, /admin/** ADMIN), logout ke /, redirect setelah login ke user.getHalamanAwal(). Tolak login jika peran yang dipilih di form tidak sama dengan peran akun (pesan error jelas).
3. RegistrasiService + AuthController untuk registrasi 3 langkah sesuai PRD F-02. Data langkah 1-2 disimpan di session. OTP 6 digit acak, hash BCrypt, kedaluwarsa 5 menit, maks 5 percobaan, kirim ulang setelah 45 detik. Profil dev: tulis kode ke log "[OTP] email=... kode=...".
4. Template auth/login.html dan auth/register.html sama persis dengan prototype (tab Masuk/Daftar, pilih peran, stepper 3 langkah, input OTP 6 kotak). Tombol demo login hanya muncul di profil dev.
5. DataSeeder (profil dev, jika tabel users kosong): admin kader.margasari@nutriku.id dan orang tua siti.rahma@nutriku.id, ibu.rina@, ibu.dewi@, ibu.lilis@, ibu.maya@ (password nutriku123).
6. Halaman sementara /app/beranda dan /admin/dashboard berisi sapaan saja (diisi di Tahap 11) memakai layout/app.html dengan sidebar sesuai peran.
7. Unit test: OtpVerifikasi (kedaluwarsa, terkunci), User.getInisial, getRole/getHalamanAwal tiap turunan. Test MVC: registrasi sukses, email duplikat, akses /admin sebagai orang tua ditolak.
```

## Tahap 2, Data anak

```
Baca CLAUDE.md, docs/01-PRD.md (F-03), docs/03-ERD.md (anak), docs/04-CLASS-DESIGN.md bagian 3, dan fungsi renderChildData/openChildModal di design/prototype-ui.html.

Tugas Tahap 2:
1. Entity Anak (relasi komposisi dengan OrangTua), enum JenisKelamin, AnakRepository, AnakService (cek kepemilikan di setiap operasi).
2. AnakAktifResolver (anak aktif di session, default anak pertama) dan GlobalControllerAdvice yang menambahkan currentUser, daftarAnak, anakAktif ke model semua halaman /app/**.
3. AnakController: daftar, tambah, edit (modal), hapus (konfirmasi), POST /app/anak/aktif untuk ganti anak aktif dari dropdown topbar.
4. Template app/anak.html sama dengan prototype. Dropdown anak aktif di topbar berfungsi.
5. Validasi: tanggal lahir tidak di masa depan, usia maks 60 bulan.
6. Seeder: anak Aisyah (P, 2024-01-15) dan Bima (L, 2023-05-10) untuk Siti Rahma; Nadia Putri (Ibu Lilis), Fajar Pratama (Ibu Dewi), Zahra Aulia (Ibu Rina), Rafa Alfarizi (Ibu Maya) dengan tanggal lahir sesuai usia di prototype.
7. Unit test hitungUsiaBulan dan getUsiaTeks; test MVC akses anak orang lain ditolak.
```

## Tahap 3, Catatan pengukuran (Anggota 2)

```
Baca CLAUDE.md, docs/01-PRD.md (F-05), docs/03-ERD.md (pengukuran, penilaian_risiko), docs/04-CLASS-DESIGN.md bagian 4, dan fungsi renderMeasurements di design/prototype-ui.html.

Tugas Tahap 3 (hanya package pengukuran, ditambah laporan/ jika interface belum ada):
1. Entity Pengukuran dan relasinya ke Anak dan PenilaianRisiko.
2. Jika PenghitungRisiko, PenilaianRisiko, StatusGizi belum ada di main, buat sesuai class design dan buat PenghitungRisikoDummy (@Profile("stub")) agar bisa dites. Jangan membuat PenghitungZScoreWho, itu tugas Tahap 4.
3. PengukuranService.simpan(): validasi (BB 2-40, TB 40-130, tanggal >= tanggal lahir dan <= hari ini), panggil pengukuran.nilai(penghitungRisiko) lewat tipe interface, simpan. Hapus dengan cek kepemilikan.
4. PengukuranController + template app/pengukuran.html sama dengan prototype (form kiri, riwayat kanan, pencarian, badge status, toast status setelah simpan).
5. Seeder riwayat pengukuran Aisyah (6 data) dan Bima (4 data) sesuai state.children di prototype, plus 1 pengukuran untuk tiap anak komunitas.
6. Unit test validasi dan bahwa Service memanggil PenghitungRisiko (Mockito).
```

## Tahap 4, Z-score WHO, laporan, pantau (Anggota 3)

```
Baca CLAUDE.md, docs/01-PRD.md (F-06, F-15), docs/04-CLASS-DESIGN.md bagian 4 dan 11, docs/08-ZSCORE-WHO.md, serta fungsi renderReports, renderAdminMonitoring, openAtRiskDetail di design/prototype-ui.html.

Tugas Tahap 4:
1. StandarWho, IndikatorWho, PenghitungZScoreWho (implements PenghitungRisiko) yang memuat CSV dari resources/who/. JANGAN mengarang nilai LMS. Jika file belum ada, buat loader + test dengan data sintetis di src/test/resources/who/ dan beri pesan jelas saat startup bahwa file WHO belum tersedia.
2. StatusGizi lengkap (dariZScore, label, cssClass, deskripsi, saranDefault).
3. LaporanService.buatLaporan(anak, jenis, rentang, tahun) menghasilkan LaporanPertumbuhan (label, data anak, median WHO, garis -2 SD).
4. LaporanController + app/laporan.html + static/js/chart-laporan.js sama dengan prototype (filter chip, select rentang dan tahun, grafik, kartu status, kartu aturan klasifikasi, disclaimer).
5. Admin: PantauController + admin/pantau.html (KPI, filter status, cari, urut z-score, tabel, modal detail dengan nomor HP orang tua) dan entity KunjunganKader untuk tombol "Jadwalkan Kunjungan".
6. Unit test rumus LMS (L != 0 dan L = 0), batas status, nilaiPadaSd, dan filter pantau.
```

## Tahap 5, Jadwal dan reminder (Anggota 4)

```
Baca CLAUDE.md, docs/01-PRD.md (F-07), docs/03-ERD.md (jadwal, reminder), docs/04-CLASS-DESIGN.md bagian 5, dan fungsi renderSchedule/openScheduleModal di design/prototype-ui.html.

Tugas Tahap 5:
1. Hierarki abstract Jadwal (JadwalPosyandu, JadwalImunisasi) dan abstract Reminder (ReminderSekali, ReminderBerulang), enum Pengulangan dan KategoriReminder, repository.
2. JadwalService: simpan dari satu form (kategori Posyandu/Imunisasi -> Jadwal, lainnya -> Reminder; pengulangan selain Sekali -> ReminderBerulang), hapus dengan cek kepemilikan, semuaPengingat(orangTua, dari) menggabungkan keduanya menjadi List<ItemPengingat> urut waktu memakai polymorphism hitungWaktuBerikutnya(), pengingatHariIni() untuk lonceng.
3. JadwalController + app/jadwal.html sama dengan prototype: kalender bulanan (navigasi ?bulan=YYYY-MM, hari ini disorot, titik di tanggal berjadwal), daftar pengingat, modal tambah dengan field tambahan (anak, lokasi, jenis imunisasi, pengulangan) yang muncul sesuai kategori.
4. Seeder 4 jadwal sesuai state.schedules di prototype.
5. Unit test hitungWaktuBerikutnya untuk sekali, harian, mingguan, bulanan (termasuk tanggal 31) dan isJatuhTempoPada.
```

## Tahap 6, Rekomendasi menu (Anggota 5)

```
Baca CLAUDE.md, docs/01-PRD.md (F-08, F-14 bagian menu), docs/03-ERD.md (menu, bahan_menu), docs/04-CLASS-DESIGN.md bagian 6, dan fungsi renderMeals/openMealDetail serta tab menu di renderAdminContent di design/prototype-ui.html.

Tugas Tahap 6:
1. Hierarki abstract Menu (MenuBalita, MenuIbuMenyusui), BahanMenu, enum WaktuMakan, record KriteriaMenu, repository. BahanMakanan dipakai dari package nutrisi.
2. RekomendasiMenuService.rekomendasikan(kriteria) memakai polymorphism cocokUntuk() dan mengelompokkan per WaktuMakan.
3. MenuController + app/menu.html sama dengan prototype (tab Balita/Ibu Menyusui, input kriteria dengan default dari anak aktif dan profil ibu, kartu menu, modal detail bahan, pesan kosong).
4. Admin: tab Data Menu di /admin/konten?tab=menu (tabel, tambah, edit, hapus, upload foto lewat FileStorageService).
5. Seeder 6 menu sesuai state.meals di prototype, beri rentang usia yang masuk akal (balita 12-36 bulan, ibu: usia bayi 0-24 bulan, BB ibu 40-90 kg).
6. Unit test cocokUntuk kedua turunan dan rekomendasikan.
```

## Tahap 7, Cek nutrisi (Anggota 6)

```
Baca CLAUDE.md, docs/01-PRD.md (F-09, F-14 bagian bahan), docs/03-ERD.md (bahan_makanan, makanan, komposisi_bahan), docs/04-CLASS-DESIGN.md bagian 7, dan fungsi renderNutrition serta tab bahan di renderAdminContent di design/prototype-ui.html.

Tugas Tahap 7:
1. KandunganGizi (@Embeddable, immutable tambah/kali), BahanMakanan, Makanan, KomposisiBahan, repository. Push entity BahanMakanan lebih dulu karena dipakai Tahap 6.
2. NutrisiService.hitung(form) membuat objek Makanan sementara lalu memanggil hitungTotalGizi(). NutrisiApiController GET /api/nutrisi/cari?nama= mengembalikan preset makanan dan komposisinya (JSON).
3. NutrisiController + app/nutrisi.html + static/js/nutrisi.js sama dengan prototype: pilih/cari makanan, porsi, daftar bahan dengan input gram, tambah/hapus bahan, kartu protein/karbohidrat/lemak, progress bar vitamin A, vitamin C, kalsium, zat besi. Update langsung di browser.
4. Admin: tab Bahan & Gizi di /admin/konten?tab=bahan (CRUD).
5. Seeder 9 bahan dan 4 preset makanan sesuai state.ingredientsDB dan state.foodPresets di prototype.
6. Unit test KandunganGizi, BahanMakanan.hitungGizi, Makanan.hitungTotalGizi dengan porsi.
```

## Tahap 8, Edukasi dan quiz (Anggota 7)

```
Baca CLAUDE.md, docs/01-PRD.md (F-10, F-14 bagian modul dan soal), docs/03-ERD.md (modul, materi, quiz, soal, hasil_quiz, progres_belajar), docs/04-CLASS-DESIGN.md bagian 8, dan fungsi renderEducation, renderModuleDetail, renderQuizView serta tab modul/quiz di renderAdminContent di design/prototype-ui.html.

Tugas Tahap 8:
1. Modul, abstract Materi (MateriVideo, MateriTeks), Quiz, Soal, HasilQuiz, ProgresBelajar, repository.
2. EdukasiService: daftar modul dengan status selesai per pengguna, mulai quiz (state jawaban di session), jawab per soal, selesai -> Quiz.periksa() -> simpan HasilQuiz dan tandai ProgresBelajar.
3. EdukasiController + template daftar, modul, quiz, hasil sama dengan prototype (tab Topik/Topik Selesai, pencarian, embed YouTube, poin penting, progress soal, pembahasan, skor).
4. Admin: tab Modul Edukasi dan Soal Quiz di /admin/konten (CRUD, upload gambar modul).
5. Seeder 6 modul beserta poin dan soal sesuai state.modules di prototype (Mengenal Stunting ditandai selesai untuk Siti Rahma).
6. Unit test Quiz.periksa, Soal.isBenar, MateriVideo.getEmbedUrl, MateriTeks.getPoin.
```

## Tahap 9, Forum (Anggota 2)

```
Baca CLAUDE.md, docs/01-PRD.md (F-11), docs/03-ERD.md (konten_forum, suka), docs/04-CLASS-DESIGN.md bagian 9, dan fungsi renderForum, renderPostDetail, openPostModal di design/prototype-ui.html.

Tugas Tahap 9:
1. Abstract KontenForum (Postingan, Komentar), Suka, enum KategoriForum, repository.
2. ForumService: daftar dengan filter kategori, cari judul, tab Semua (terbaru) atau Populer (jumlah suka), buat postingan, komentar, toggle suka, hapus (bolehDihapusOleh).
3. ForumController + app/forum/daftar.html dan detail.html sama dengan prototype (chip kategori, cari, tab, kartu diskusi, waktu relatif "2 hari lalu", modal buat diskusi, komentar).
4. Admin bisa membuka forum dan menghapus konten (moderasi).
5. Seeder 3 diskusi dan komentarnya sesuai state.posts di prototype.
6. Unit test sukaiOleh (toggle), getRingkasan kedua turunan, bolehDihapusOleh.
```

## Tahap 10, Chatbot (Anggota 7)

```
Baca CLAUDE.md, docs/01-PRD.md (F-12), docs/03-ERD.md (pesan_chat), docs/04-CLASS-DESIGN.md bagian 10, dan bagian #chatbot-wrapper serta fungsi sendChat di design/prototype-ui.html.

Tugas Tahap 10:
1. Interface ChatbotEngine, GeminiEngine (RestClient ke generativelanguage.googleapis.com v1beta models/{model}:generateContent, API key dari nutriku.gemini.api-key, timeout 15 detik, instruksi sistem sesuai PRD F-12), RuleBasedEngine (FAQ kata kunci dari prototype ditambah asi dan demam), PemeriksaDarurat, PesanChat, ChatbotService dengan fallback.
2. ChatbotApiController POST /api/chatbot/pesan (JSON {pertanyaan} -> {jawaban, darurat, engine}), hanya ORANG_TUA, validasi panjang maks 500 karakter.
3. Fragment chatbot di layout + static/js/chatbot.js sama dengan prototype (tombol mengambang, panel, disclaimer, pertanyaan cepat, bubble merah untuk darurat), memuat riwayat 20 pesan terakhir.
4. Jangan pernah log atau mengembalikan API key. Jika key kosong, langsung pakai RuleBasedEngine.
5. Unit test PemeriksaDarurat, RuleBasedEngine, dan ChatbotService (engine utama tidak tersedia, engine utama melempar exception, pesan darurat tidak memanggil engine).
```

## Tahap 11, Beranda dan dashboard admin (Arsitektur)

```
Baca CLAUDE.md, docs/01-PRD.md (F-04, F-13), dan fungsi renderParentDashboard serta renderAdminDashboard di design/prototype-ui.html.

Tugas Tahap 11:
1. BerandaController + app/beranda.html sama dengan prototype: sapaan, 4 KPI, alert status, grafik tinggi (chart-beranda.js), 3 pengingat terdekat (JadwalService), menu hari ini (RekomendasiMenuService), aksi cepat, keadaan kosong jika belum ada anak.
2. Lonceng topbar menampilkan dropdown pengingat hari ini.
3. AdminDashboardController + admin/dashboard.html: KPI orang tua, total anak, Normal, Waspada, Berisiko dari pengukuran terakhir tiap anak (data asli, tanpa angka dummy), donat (chart-admin.js), aksi cepat, 5 pengukuran terbaru.
4. /admin/konten menyatukan 4 tab dari tahap 6, 7, 8.
5. Test MVC beranda dengan dan tanpa anak.
```

## Tahap 12, Rilis

```
Baca CLAUDE.md dan docs/06-ROADMAP.md bagian 3 dan 4.

Tugas Tahap 12:
1. Jalankan checklist uji akhir di docs/06-ROADMAP.md bagian 4 sejauh bisa diotomasi (test integrasi @SpringBootTest dengan H2), laporkan yang harus dicek manual.
2. Cari dan perbaiki: atribut entity yang tidak private/protected, logika di controller, query N+1 di halaman daftar, endpoint yang lupa cek kepemilikan, teks UI yang bukan bahasa Indonesia, em dash di teks.
3. Pastikan semua class punya Javadoc dan semua test hijau.
4. Perbarui README.md: cara install, cara menjalankan, akun demo, struktur project, daftar fitur dan PIC.
5. Buat docs/LAPORAN-OOP.md: tabel tiap hierarki inheritance, abstract class, interface, contoh polymorphism, encapsulation, dan relasi (komposisi, agregasi, asosiasi) lengkap dengan nama file sumbernya, sebagai bahan presentasi.
```
