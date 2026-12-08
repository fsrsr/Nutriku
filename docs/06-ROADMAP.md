# 06. Roadmap dan Pembagian Kerja

## 1. Urutan tahap

Tahap 0 sampai 2 harus selesai dan masuk `main` lebih dulu, karena semua fitur lain bergantung pada login dan data anak. Setelah itu tahap 3 sampai 10 boleh dikerjakan paralel di branch masing-masing.

| Tahap | Isi | PIC | Bergantung pada | Branch |
| --- | --- | --- | --- | --- |
| 0 | Setup project, config, layout, CSS, landing, halaman error | Arsitektur | - | `setup` |
| 1 | Auth: User, OrangTua, Admin, registrasi 3 langkah + OTP, login, seeder akun | Arsitektur | 0 | `fitur/auth` |
| 2 | Data anak + anak aktif | Arsitektur | 1 | `fitur/anak` |
| 3 | Catatan pengukuran | Anggota 2 | 2, 4 (interface) | `fitur/pengukuran` |
| 4 | Z-score WHO, laporan, pantau anak berisiko | Anggota 3 | 2 | `fitur/laporan` |
| 5 | Jadwal dan reminder | Anggota 4 | 2 | `fitur/jadwal` |
| 6 | Rekomendasi menu + kelola menu (admin) | Anggota 5 | 1, 7 (BahanMakanan) | `fitur/menu` |
| 7 | Cek nutrisi + kelola bahan (admin) | Anggota 6 | 1 | `fitur/nutrisi` |
| 8 | Edukasi, quiz + kelola modul/soal (admin) | Anggota 7 | 1 | `fitur/edukasi` |
| 9 | Forum diskusi | Anggota 2 | 1 | `fitur/forum` |
| 10 | Chatbot AI | Anggota 7 | 2 | `fitur/chatbot` |
| 11 | Beranda orang tua, dashboard admin, lonceng | Arsitektur | 3 sampai 8 | `fitur/beranda` |
| 12 | Uji menyeluruh, rapikan, data seed lengkap, README | Semua | semua | `rilis` |

Ketergantungan kecil antar anggota:
- Tahap 3 butuh interface `PenghitungRisiko` dari tahap 4. **Solusi:** anggota 3 push dulu interface + `StatusGizi` + `PenilaianRisiko` (tanpa implementasi WHO) di hari pertama. Anggota 2 bisa memakai implementasi sementara (`PenghitungRisikoDummy`) sampai WHO selesai.
- Tahap 6 butuh `BahanMakanan` dari tahap 7. **Solusi:** anggota 6 push dulu entity `BahanMakanan` + `KandunganGizi` + repository di hari pertama.

## 2. Jadwal contoh (4 minggu)

| Minggu | Target |
| --- | --- |
| 1 | Tahap 0, 1, 2 selesai di `main`. Anggota lain mempelajari class design fiturnya, menyiapkan data seed fitur, dan (anggota 3) mengumpulkan tabel WHO |
| 2 | Tahap 3 sampai 8 berjalan paralel, entity + service + test selesai |
| 3 | Tahap 3 sampai 8 selesai dengan tampilan, tahap 9 dan 10 berjalan, tahap 11 dimulai |
| 4 | Tahap 11 dan 12, latihan demo dan presentasi |

Sesuaikan dengan deadline asli dari dosen.

## 3. Definition of Done (setiap tahap)

- [ ] Semua acceptance criteria fitur di PRD terpenuhi
- [ ] Class sesuai `04-CLASS-DESIGN.md` (nama, atribut, method, inheritance)
- [ ] Atribut private/protected, getter/setter manual, ada Javadoc
- [ ] Unit test logika domain + minimal 1 test controller, `./mvnw clean verify` hijau
- [ ] Tampilan sama dengan prototype di desktop dan HP
- [ ] Orang tua tidak bisa mengakses data milik orang lain
- [ ] Data seed fitur ada di `DataSeeder`
- [ ] Pull request dicek satu anggota lain
- [ ] PIC bisa menjelaskan class, relasi, dan konsep OOP di fiturnya

## 4. Checklist uji akhir (tahap 12)

1. Daftar akun baru sampai OTP, login, tambah 2 anak, ganti anak aktif.
2. Catat 3 pengukuran, cek status dan grafik di beranda dan laporan, ubah filter laporan.
3. Tambah jadwal posyandu, jadwal imunisasi, reminder makan harian. Cek kalender dan lonceng.
4. Buka rekomendasi menu untuk balita dan ibu menyusui, buka detail menu.
5. Cek nutrisi: pilih preset, ubah gram, tambah dan hapus bahan, ubah porsi.
6. Selesaikan satu modul dan quiz, cek tab Topik Selesai.
7. Buat diskusi, komentar, suka, filter Populer.
8. Chatbot: pertanyaan biasa, pertanyaan darurat, matikan API key dan pastikan fallback jalan.
9. Login admin: dashboard, tambah/edit/hapus modul, soal, menu, bahan, upload gambar, pantau anak berisiko, jadwalkan kunjungan, hapus diskusi forum.
10. Coba akses `/admin/**` sebagai orang tua dan `/app/anak/{id}` milik orang lain (harus ditolak).
11. Uji di lebar 375 px.
