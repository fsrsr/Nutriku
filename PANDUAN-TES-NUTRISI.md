# Panduan menjalankan dan menguji Cek Nutrisi

## 1. Persiapan (sekali saja)
- JDK 25, XAMPP (modul MySQL menyala), database `nutriku` sudah dibuat (lihat README.md bagian 2).

## 2. Uji otomatis
```
mvnw.cmd clean verify
```
Semua test harus lulus. Test fitur ini ada di `src/test/java/com/nutriku/nutrisi/`:
`MakananTest`, `AkgBalitaTest`, `HitungNutrisiFormTest`, `PenyuntingAngkaLonggarTest`,
`NutrisiControllerTest`, `KontenNutrisiControllerTest`.

## 3. Jalankan aplikasi
```
mvnw.cmd spring-boot:run
```
Buka http://localhost:8080 (profil `dev`: 9 bahan dan 4 preset makanan dibuat otomatis).
Kata sandi semua akun demo: `nutriku123`.

## 4. Uji manual sebagai Orang Tua (`siti.rahma@nutriku.id`, peran Orang Tua)
Menu **Cek Nutrisi** (`/app/nutrisi`).
1. Halaman terbuka dengan preset pertama: **Nasi Tim Ayam**, total berat 115 g.
2. Ubah gram Beras Putih. Hasil harus langsung berubah (tanpa reload).
3. **Kosongkan** kolom gram lalu pindah kolom. Tidak boleh muncul toast "Gagal menghitung nutrisi". Gram dianggap 0.
4. Ketik `12,5` di kolom gram. Harus dibaca 12,5.
5. Ubah jumlah porsi ke 2. Total berat dan gizi harus berlipat dua. Kosongkan porsi: kembali 1.
6. Pilih bahan di dropdown lalu **+ Bahan**: baris baru muncul dengan 30 g.
7. Klik tanda x pada satu bahan: baris hilang. Hapus semua: muncul "Belum ada bahan", gizi 0.
8. Ketik "bubur" di kolom nama, pilih **Bubur Kacang Hijau**: bahan dan takaran terisi otomatis.
9. Cek progress bar vitamin A, vitamin C, kalsium, zat besi (persen terhadap AKG balita, maksimal 100%).
10. Buka http://localhost:8080/api/nutrisi/cari?nama=nasi saat login: harus keluar JSON preset.

## 5. Uji manual sebagai Admin (`kader.margasari@nutriku.id`, peran Admin / Kader)
Menu **Kelola Konten**, tab **Bahan & Gizi** (`/admin/konten/bahan`).
1. Tabel 9 bahan tampil. Tambah bahan baru (semua kolom wajib, makro tidak boleh lebih dari 100 g).
2. Tambah nama yang sama dengan bahan lain: muncul pesan "sudah ada".
3. Edit bahan, simpan, lalu cek angkanya berubah di Cek Nutrisi.
4. Hapus bahan yang dipakai preset (misalnya Beras Putih): ditolak dengan pesan gagal. Hapus bahan baru yang tidak dipakai: berhasil.

## 6. Uji hak akses
- Login sebagai Admin lalu buka `/app/nutrisi` atau `/api/nutrisi/cari`: harus 403.
- Logout lalu buka `/app/nutrisi`: diarahkan ke login.
