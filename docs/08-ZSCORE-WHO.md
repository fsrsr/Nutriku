# 08. Z-score Standar WHO

## 1. Rumus LMS

WHO Child Growth Standards memberi tiga parameter untuk setiap umur (atau panjang/tinggi) dan jenis kelamin: **L** (Box-Cox power), **M** (median), **S** (koefisien variasi).

```
jika L ≠ 0 :  z = ((X / M)^L - 1) / (L × S)
jika L = 0 :  z = ln(X / M) / S
```

Nilai pada SD tertentu (untuk menggambar garis acuan):

```
jika L ≠ 0 :  X = M × (1 + L × S × z)^(1/L)
jika L = 0 :  X = M × e^(S × z)
```

Untuk BB/U dan BB/TB, WHO memberi aturan penyesuaian jika |z| > 3 (lihat dokumen teknis WHO). Untuk Tubes, cukup batasi tampilan z antara -5 dan +5.

## 2. Indikator yang dipakai

| Indikator | Kunci | Usia | Dipakai untuk |
| --- | --- | --- | --- |
| TB/U (length/height-for-age) | usia bulan 0 sampai 60 | 0 sampai 5 tahun | **Status stunting (utama)** |
| BB/U (weight-for-age) | usia bulan 0 sampai 60 | 0 sampai 5 tahun | Informasi tambahan |
| BB/TB (weight-for-length/height) | panjang/tinggi cm | 0 sampai 5 tahun | Informasi tambahan |

Catatan pengukuran: di bawah 24 bulan anak diukur berbaring (panjang badan), 24 bulan ke atas berdiri (tinggi badan). Tabel WHO sudah memisahkan keduanya (file "0-2 years" dan "2-5 years").

## 3. Menyiapkan file

1. Buka situs WHO Child Growth Standards (who.int, bagian *Child growth standards*), unduh tabel **z-scores / LMS (expanded tables, monthly)** untuk:
   - Length/height-for-age: boys dan girls, 0 sampai 5 tahun
   - Weight-for-age: boys dan girls, 0 sampai 5 tahun
   - Weight-for-length (0 sampai 2 tahun) dan weight-for-height (2 sampai 5 tahun): boys dan girls
2. Simpan sebagai CSV di `src/main/resources/who/` dengan format seragam:

```
# who/tb_u_laki.csv
kunci,l,m,s
0,1,49.8842,0.03795
1,1,54.7244,0.03557
...
60,1,110.0,0.04
```

Nama file: `tb_u_laki.csv`, `tb_u_perempuan.csv`, `bb_u_laki.csv`, `bb_u_perempuan.csv`, `bb_tb_laki.csv`, `bb_tb_perempuan.csv`. Untuk BB/TB, `kunci` adalah panjang/tinggi dalam cm (kelipatan 0,5).

3. **Penting:** angka di contoh di atas hanya ilustrasi format. Agent tidak boleh mengarang nilai LMS. Kalau file belum tersedia, agent membuat loader + test dengan data sintetis di `src/test/resources`, lalu meminta tim mengisi file asli.

### Sumber file yang dipakai (Tahap 4)

File di `src/main/resources/who/` dibuat dari tabel resmi WHO di repository WorldHealthOrganization/anthro (`data-raw/growthstandards`: `lenanthro.txt`, `weianthro.txt`, `wflanthro.txt`, `wfhanthro.txt`, dasar paket R `anthro` dan WHO Anthro).

- TB/U dan BB/U: tabel harian WHO diinterpolasi linear pada usia bulan tepat (bulan x 30,4375 hari), cara yang sama dengan tabel bulanan WHO. Hasilnya cocok dengan tabel bulanan resmi (contoh laki-laki 1 bulan: L 1, M 54,7244, S 0,03557). Pada usia 24 bulan dipakai baris tinggi badan berdiri (beda dengan tabel resmi kurang dari 0,02 cm).
- BB/PB (`bb_pb_*.csv`, panjang 45 sampai 110 cm, untuk usia di bawah 24 bulan) dan BB/TB (`bb_tb_*.csv`, tinggi 65 sampai 120 cm, untuk usia 24 bulan ke atas): baris kelipatan 0,5 cm.
- Kode 1 = laki-laki, 2 = perempuan di file sumber.

## 4. Implementasi

- `TabelWho` memuat semua CSV saat startup, menyimpan `Map<IndikatorWho, Map<JenisKelamin, NavigableMap<Double, StandarWho>>>`. `PenghitungZScoreWho` memakai tabel ini (agregasi), begitu juga `LaporanService` untuk garis median dan -2 SD. Tabel dipisah agar grafik laporan tetap jalan saat profil `stub` aktif.
- Untuk indikator berat (BB/U, BB/PB, BB/TB), Z-score di luar +/-3 SD memakai koreksi WHO (jarak antar-SD tetap).
- Usia bulan dibulatkan ke bawah. Untuk BB/TB, tinggi dibulatkan ke 0,5 cm terdekat.
- Jika usia di luar 0 sampai 60 bulan, lempar `DiLuarRentangWhoException` dan tampilkan pesan "Nutriku hanya untuk anak usia 0 sampai 5 tahun".
- Status: `StatusGizi.dariZScore(zTbU)`, aturan Normal ≥ -1, Waspada -2 sampai < -1, Berisiko < -2 (sesuai prototype tim). Di laporan, jelaskan bahwa kategori "Waspada" adalah peringatan dini buatan tim, sedangkan definisi stunting WHO adalah z < -2.
- Persentase risiko (kalau ingin ditampilkan): jangan dikarang. Cukup tampilkan z-score dan status. Jika tim tetap mau persentase, gunakan persentil dari distribusi normal: `persentil = Φ(z) × 100`, tampilkan sebagai "berada di persentil ke-N".

## 5. Contoh test

```java
@Test
void zScoreTepatPadaMedianAdalahNol() {
    StandarWho s = new StandarWho(IndikatorWho.TB_U, JenisKelamin.PEREMPUAN, 24, 1.0, 86.4, 0.035);
    assertEquals(0.0, s.zScore(86.4), 1e-9);
}

@Test
void statusBerisikoDiBawahMinusDua() {
    assertEquals(StatusGizi.BERISIKO, StatusGizi.dariZScore(-2.01));
    assertEquals(StatusGizi.WASPADA, StatusGizi.dariZScore(-2.0));
    assertEquals(StatusGizi.NORMAL, StatusGizi.dariZScore(-1.0));
}
```
