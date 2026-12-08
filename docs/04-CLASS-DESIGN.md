# 04. Desain Class (OOP)

Dokumen ini adalah sumber kebenaran untuk class domain. Class diagram visual ada di `design/class-diagram.drawio`. Jika ada perbedaan, ikuti dokumen ini (sudah disesuaikan dengan prototype UI).

Notasi: `-` private, `#` protected, `+` public, *miring/abstract* = method abstract.

## 0. Ringkasan syarat Tubes

| Syarat | Implementasi |
| --- | --- |
| Inheritance | 6 hierarki: User, Jadwal, Reminder, Menu, Materi, KontenForum |
| Abstract class | User, Jadwal, Reminder, Menu, Materi, KontenForum (+ BaseEntity sebagai `@MappedSuperclass`) |
| Interface | PenghitungRisiko, ChatbotEngine |
| Polymorphism | `getRole()`, `getJenis()`, `hitungWaktuBerikutnya()`, `cocokUntuk()`, `tampilkan()`, `getRingkasan()`, `jawab()` |
| Encapsulation | Atribut private/protected, getter/setter manual, logika lewat method |
| Komposisi | OrangTua◆Anak, Anak◆Pengukuran, Pengukuran◆PenilaianRisiko, Makanan◆KomposisiBahan, Modul◆Materi, Modul◆Quiz, Quiz◆Soal, Postingan◆Komentar, KontenForum◆Suka |
| Agregasi | PenghitungZScoreWho◇StandarWho, RekomendasiMenuService◇Menu, ChatbotService◇ChatbotEngine |
| Asosiasi | Jadwal→Anak, Reminder→Anak, KomposisiBahan→BahanMakanan, HasilQuiz→Quiz |

## 1. common

```
abstract class BaseEntity  (@MappedSuperclass)
  # id: Long
  # dibuatPada: LocalDateTime     (@PrePersist)
  # diubahPada: LocalDateTime     (@PreUpdate)
  + getId(): Long
```

## 2. auth

```
abstract class User extends BaseEntity   (tabel users, SINGLE_TABLE, diskriminator tipe)
  # nama: String
  # email: String
  # passwordHash: String
  # noHp: String
  # aktif: boolean
  + gantiPassword(lama, baru, encoder): void
  + getInisial(): String              // "Siti Rahma" -> "SR"
  + abstract getRole(): Role
  + abstract getHalamanAwal(): String // "/app/beranda" atau "/admin/dashboard"

class OrangTua extends User      (tipe = ORANG_TUA)
  - statusPengguna: StatusPengguna
  - alamat: String
  - rw: String
  - beratBadanIbu: Double
  - anakList: List<Anak>         (@OneToMany mappedBy orangTua, cascade ALL, orphanRemoval)
  + tambahAnak(a: Anak): void
  + hapusAnak(a: Anak): void
  + memiliki(a: Anak): boolean
  + isMenyusui(): boolean
  + getRole(): Role              // ORANG_TUA
  + getHalamanAwal(): String

class Admin extends User         (tipe = ADMIN)
  - wilayahKerja: String
  + getRole(): Role              // ADMIN
  + getHalamanAwal(): String

class OtpVerifikasi extends BaseEntity
  - email, kodeHash, kedaluwarsa: LocalDateTime, percobaan: int, terpakai: boolean
  + isKedaluwarsa(now): boolean
  + cocok(kode, encoder): boolean   // menambah percobaan
  + isTerkunci(): boolean           // percobaan >= 5
```

Service: `RegistrasiService` (simpanLangkah1, simpanLangkah2, kirimOtp, verifikasiOtp → buat OrangTua), `UserDetailsServiceImpl`.

## 3. anak

```
class Anak extends BaseEntity
  - nama: String
  - tanggalLahir: LocalDate
  - jenisKelamin: JenisKelamin
  - orangTua: OrangTua                  (@ManyToOne)
  - pengukuranList: List<Pengukuran>    (@OneToMany cascade ALL, orphanRemoval, urut tanggal)
  + hitungUsiaBulan(pada: LocalDate): int
  + getUsiaTeks(pada): String           // "2 thn 10 bln"
  + tambahPengukuran(p): void
  + getPengukuranTerakhir(): Optional<Pengukuran>
  + getStatusTerakhir(): Optional<StatusGizi>
```

## 4. pengukuran dan laporan

```
class Pengukuran extends BaseEntity
  - anak: Anak
  - tanggalUkur: LocalDate
  - beratBadan: double
  - tinggiBadan: double
  - catatan: String
  - penilaian: PenilaianRisiko          (@OneToOne cascade ALL)
  + getUsiaBulanSaatUkur(): int
  + nilai(penghitung: PenghitungRisiko): void   // membuat dan memasang PenilaianRisiko

class PenilaianRisiko extends BaseEntity
  - pengukuran: Pengukuran
  - usiaBulan: int
  - zTbU: double
  - zBbU: double
  - zBbTb: Double
  - status: StatusGizi
  - saran: String
  + getStatus(), getZTbU(), getSaran()

enum StatusGizi { NORMAL, WASPADA, BERISIKO }
  + label(): String, + cssClass(): String, + deskripsi(): String, + saranDefault(): String
  + static dariZScore(z: double): StatusGizi   // >= -1 NORMAL, >= -2 WASPADA, else BERISIKO

interface PenghitungRisiko
  + hitung(p: Pengukuran): PenilaianRisiko

class PenghitungZScoreWho implements PenghitungRisiko   (@Component)
  - standarList: List<StandarWho>       (dimuat dari CSV saat startup)
  + hitung(p): PenilaianRisiko
  + median(indikator, jk, usiaBulan): double
  + batasMinus2Sd(indikator, jk, usiaBulan): double
  - cariStandar(indikator, jk, kunci): StandarWho
  - hitungZ(x: double, s: StandarWho): double     // rumus LMS

class StandarWho                        (bukan entity, value object)
  - indikator: IndikatorWho  // TB_U, BB_U, BB_TB
  - jenisKelamin, kunci (usia bulan atau panjang cm), l, m, s: double
  + zScore(x: double): double
  + nilaiPadaSd(sd: double): double

class LaporanService
  - penghitung: PenghitungRisiko        // diinjeksi lewat interface
  + simpanPengukuran(...)
  + buatLaporan(anak, jenis, rentangBulan, tahun): LaporanPertumbuhan
  + daftarAnakDipantau(filter): List<RingkasanAnakDipantau>

record LaporanPertumbuhan(List<String> label, List<Double> dataAnak, List<Double> median, List<Double> minus2Sd, PenilaianRisiko terakhir)
```

## 5. jadwal

```
abstract class Jadwal extends BaseEntity      (tabel jadwal)
  # anak: Anak
  # judul: String
  # tanggal: LocalDate
  # jam: LocalTime
  # lokasi: String
  # catatan: String
  + isSudahLewat(now: LocalDateTime): boolean
  + getWaktu(): LocalDateTime
  + abstract getJenis(): String        // "Posyandu" / "Imunisasi"
  + abstract getIkon(): String         // nama ikon Lucide

class JadwalPosyandu extends Jadwal   (POSYANDU)
class JadwalImunisasi extends Jadwal  (IMUNISASI)
  - jenisImunisasi: String
  - dosisKe: Integer

abstract class Reminder extends BaseEntity    (tabel reminder)
  # pemilik: OrangTua
  # anak: Anak (opsional)
  # judul: String
  # kategori: KategoriReminder
  # tanggal: LocalDate
  # jam: LocalTime
  # aktif: boolean
  + isJatuhTempoPada(hari: LocalDate): boolean
  + nonaktifkan(): void
  + abstract hitungWaktuBerikutnya(dari: LocalDateTime): Optional<LocalDateTime>

class ReminderSekali extends Reminder    // kosong jika sudah lewat
class ReminderBerulang extends Reminder
  - pengulangan: Pengulangan             // HARIAN +1 hari, MINGGUAN +7, BULANAN +1 bulan

record ItemPengingat(String judul, String kategori, LocalDateTime waktu, String namaAnak, Long id, String sumber)
JadwalService.semuaPengingat(orangTua, dari): List<ItemPengingat>   // gabungan Jadwal + Reminder, urut waktu
```

## 6. menu

```
abstract class Menu extends BaseEntity        (tabel menu)
  # nama, deskripsi, fotoPath: String
  # waktuMakan: WaktuMakan
  # kalori: double
  # labelGizi: String                          (dipisah koma)
  # bahanList: List<BahanMenu>
  + getLabelList(): List<String>
  + abstract cocokUntuk(k: KriteriaMenu): boolean
  + abstract getSasaran(): String              // "Balita" / "Ibu Menyusui"

class MenuBalita extends Menu
  - usiaMinBulan, usiaMaksBulan: int
  + cocokUntuk(k): boolean   // !k.untukIbu && usia dalam rentang

class MenuIbuMenyusui extends Menu
  - usiaBayiMinBulan, usiaBayiMaksBulan: int
  - bbIbuMin, bbIbuMaks: double
  + cocokUntuk(k): boolean   // k.untukIbu && usia bayi dan BB ibu dalam rentang

class BahanMenu extends BaseEntity { - menu, - bahan: BahanMakanan, - gram }

record KriteriaMenu(boolean untukIbu, JenisKelamin jk, int usiaBulan, Double bbIbu)

class RekomendasiMenuService
  - menuRepository
  + rekomendasikan(k: KriteriaMenu): Map<WaktuMakan, List<Menu>>   // polymorphism cocokUntuk()
```

## 7. nutrisi

```
@Embeddable class KandunganGizi
  - protein, karbohidrat, lemak, vitaminA, vitaminC, kalsium, zatBesi: double
  + tambah(lain): KandunganGizi     // immutable, return objek baru
  + kali(faktor): KandunganGizi
  + static nol(): KandunganGizi

class BahanMakanan extends BaseEntity
  - nama: String
  - giziPer100g: KandunganGizi      (@Embedded)
  + hitungGizi(gram: double): KandunganGizi

class Makanan extends BaseEntity
  - nama: String
  - jumlahPorsi: int
  - komposisiList: List<KomposisiBahan>
  + tambahBahan(b, gram), ubahGramasi(index, gram), hapusBahan(index)
  + hitungTotalBerat(): double
  + hitungTotalGizi(): KandunganGizi   // jumlah per bahan × porsi

class KomposisiBahan extends BaseEntity
  - makanan, - bahan: BahanMakanan, - gram: double
  + hitungGizi(): KandunganGizi

NutrisiService.hitung(HitungNutrisiForm): HasilNutrisi   // membuat Makanan sementara (tidak disimpan) lalu memanggil hitungTotalGizi()
```

## 8. edukasi

```
class Modul extends BaseEntity
  - judul, kategori, ringkasan, gambarPath: String
  - durasiMenit: int
  - materiList: List<Materi>      (urut urutan)
  - quiz: Quiz                     (@OneToOne cascade ALL)

abstract class Materi extends BaseEntity       (tabel materi)
  # modul: Modul
  # judul: String
  # urutan: int
  + abstract getTipe(): String
  + abstract tampilkan(): String   // nama fragment Thymeleaf yang dipakai untuk merender

class MateriVideo extends Materi
  - urlYoutube: String
  + getEmbedUrl(): String          // ubah watch?v= / youtu.be menjadi /embed/
class MateriTeks extends Materi
  - isi: String                    // satu poin per baris
  + getPoin(): List<String>

class Quiz extends BaseEntity
  - modul: Modul
  - soalList: List<Soal>
  + periksa(jawaban: Map<Long, Character>, pengguna: OrangTua, now): HasilQuiz

class Soal extends BaseEntity
  - quiz, pertanyaan, pilihanA..D, kunci: char, pembahasan
  + getPilihan(): List<String>
  + isBenar(jawaban: char): boolean

class HasilQuiz extends BaseEntity { - pengguna, - quiz, - skor, - jumlahBenar, - jumlahSalah, - dikerjakanPada; + isLulus(): boolean (skor >= 70) }
class ProgresBelajar extends BaseEntity { - pengguna, - modul, - selesai, - tanggalSelesai; + tandaiSelesai(tgl) }
```

Jawaban quiz yang sedang berjalan disimpan di session (`QuizSesi`), baru dinilai lewat `Quiz.periksa()` di akhir.

## 9. forum

```
abstract class KontenForum extends BaseEntity   (tabel konten_forum)
  # penulis: User
  # isi: String
  # sukaList: List<Suka>
  + sukaiOleh(u: User): void          // toggle
  + isDisukaiOleh(u): boolean
  + getJumlahSuka(): int
  + bolehDihapusOleh(u: User): boolean   // penulis atau Admin
  + abstract getRingkasan(): String

class Postingan extends KontenForum
  - judul: String
  - kategori: KategoriForum
  - komentarList: List<Komentar>
  + tambahKomentar(k): void
  + getJumlahKomentar(): int
  + getRingkasan(): String            // 140 karakter pertama isi

class Komentar extends KontenForum
  - postingan: Postingan
  + getRingkasan(): String            // 60 karakter

class Suka extends BaseEntity { - konten: KontenForum, - pengguna: User }
```

## 10. chatbot

```
interface ChatbotEngine
  + jawab(pertanyaan: String, konteks: KonteksChat): String
  + isTersedia(): boolean
  + getNama(): String

class GeminiEngine implements ChatbotEngine     (@Component, boleh disebut LlmEngine)
  - restClient, apiKey, model, instruksiSistem
  + jawab(...): String                  // POST models/{model}:generateContent
  + isTersedia(): boolean               // apiKey tidak kosong
  - susunPrompt(pertanyaan, konteks): String

class RuleBasedEngine implements ChatbotEngine  (@Component)
  - daftarFaq: Map<String, String>      // kata kunci -> jawaban (stunting, mpasi, susah makan, asi, tinggi badan, demam)
  + jawab(...): String
  + isTersedia(): boolean               // selalu true

class PemeriksaDarurat                  (@Component)
  - kataBahaya: List<String>
  + adaTandaBahaya(teks): boolean
  + pesanDarurat(): String

record KonteksChat(Integer usiaBulanAnak, StatusGizi statusTerakhir)

class ChatbotService
  - engineUtama: ChatbotEngine          (@Qualifier geminiEngine)
  - engineCadangan: ChatbotEngine       (@Qualifier ruleBasedEngine)
  - pemeriksa: PemeriksaDarurat
  + kirimPesan(user, pertanyaan): PesanChat   // darurat -> cek engine utama -> fallback
  - pilihEngine(): ChatbotEngine

class PesanChat extends BaseEntity { - pengguna, - pertanyaan, - jawaban, - darurat, - engine }
```

## 11. admin

```
class KunjunganKader extends BaseEntity { - anak, - admin: Admin, - tanggalRencana, - catatan }
record RingkasanAnakDipantau(Long id, String nama, String rw, String usiaTeks, JenisKelamin jk, String namaOrangTua, String noHp, LocalDate tanggalUkur, double bb, double tb, double zTbU, StatusGizi status)
```

## 12. Unit test minimum

| Class | Yang dites |
| --- | --- |
| `StatusGizi.dariZScore` | batas -1 dan -2 tepat |
| `StandarWho.zScore` | rumus LMS dengan nilai contoh, termasuk L = 0 |
| `Anak.hitungUsiaBulan` | ulang tahun belum/sudah lewat di bulan berjalan |
| `ReminderBerulang.hitungWaktuBerikutnya` | harian, mingguan, bulanan (tanggal 31) |
| `MenuBalita/MenuIbuMenyusui.cocokUntuk` | dalam dan di luar rentang |
| `Makanan.hitungTotalGizi` | perkalian gram dan porsi |
| `Quiz.periksa` | skor, benar, salah |
| `MateriVideo.getEmbedUrl` | 3 format URL YouTube |
| `KontenForum.sukaiOleh` | toggle, tidak dobel |
| `PemeriksaDarurat` | kata bahaya terdeteksi, tidak salah deteksi kalimat biasa |
| `ChatbotService` | fallback saat engine utama tidak tersedia/melempar exception |
