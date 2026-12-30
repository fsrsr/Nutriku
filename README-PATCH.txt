PATCH FIX SEEDER CEK NUTRISI

Isi patch:
1. src/main/java/com/nutriku/nutrisi/service/SeederNutrisi.java
2. src/test/java/com/nutriku/nutrisi/SeederNutrisiTest.java

Cara pakai:
- Checkout branch fitur/cek_nutrisi.
- Salin folder src dari ZIP ini ke root repository lokal dan izinkan replace untuk dua file tersebut.
- Jalankan mvnw.cmd clean verify.
- Commit dan push hanya jika seluruh test berhasil.

PENTING UNTUK INTEGRASI:
MenuSeeder pada branch fitur/rekomendasi_menu juga harus diperbarui agar memakai nama bahan dan nilai gizi yang sama dengan SeederNutrisi untuk bahan yang sama. Nama wajib: Beras Putih, Daging Ayam, Ikan Kembung, Telur Ayam, Wortel, Bayam, dan Kacang Hijau. MenuSeeder boleh menambahkan Tempe sebagai bahan tambahan. Jangan membuat alias Beras Putih / Nasi atau Dada Ayam.
