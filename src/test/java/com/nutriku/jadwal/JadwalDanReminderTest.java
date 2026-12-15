package com.nutriku.jadwal;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.jadwal.entity.Jadwal;
import com.nutriku.jadwal.entity.JadwalImunisasi;
import com.nutriku.jadwal.entity.JadwalPosyandu;
import com.nutriku.jadwal.entity.KategoriReminder;
import com.nutriku.jadwal.entity.LogPengingat;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.entity.Reminder;
import com.nutriku.jadwal.entity.ReminderBerulang;
import com.nutriku.jadwal.entity.ReminderSekali;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test domain untuk tujuh kelas Jadwal &amp; Reminder milik Ares:
 * {@link Jadwal}, {@link JadwalPosyandu}, {@link JadwalImunisasi},
 * {@link Reminder}, {@link ReminderSekali}, {@link ReminderBerulang}, dan {@link Pengulangan}.
 */
class JadwalDanReminderTest {

    private final OrangTua siti = new OrangTua("Siti Rahma", "siti@nutriku.id", "x", "08123",
            StatusPengguna.KEDUANYA, "RW 05", "05");
    private final Anak aisyah = new Anak("Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);

    @Test
    void strukturAbstractClassInheritanceDanEnumSesuaiClassDiagram() {
        assertTrue(Modifier.isAbstract(Jadwal.class.getModifiers()));
        assertTrue(Modifier.isAbstract(Reminder.class.getModifiers()));
        assertFalse(Modifier.isAbstract(JadwalPosyandu.class.getModifiers()));
        assertFalse(Modifier.isAbstract(JadwalImunisasi.class.getModifiers()));
        assertFalse(Modifier.isAbstract(ReminderSekali.class.getModifiers()));
        assertFalse(Modifier.isAbstract(ReminderBerulang.class.getModifiers()));

        assertTrue(Jadwal.class.isAssignableFrom(JadwalPosyandu.class));
        assertTrue(Jadwal.class.isAssignableFrom(JadwalImunisasi.class));
        assertTrue(Reminder.class.isAssignableFrom(ReminderSekali.class));
        assertTrue(Reminder.class.isAssignableFrom(ReminderBerulang.class));

        assertArrayEquals(
                new Pengulangan[]{Pengulangan.HARIAN, Pengulangan.MINGGUAN, Pengulangan.BULANAN},
                Pengulangan.values());
        assertEquals("Harian", Pengulangan.HARIAN.getLabel());
        assertEquals("Mingguan", Pengulangan.MINGGUAN.getLabel());
        assertEquals("Bulanan", Pengulangan.BULANAN.getLabel());
    }

    @Test
    void jadwalPosyanduDanImunisasiPolimorfik() {
        JadwalPosyandu posyandu = new JadwalPosyandu(aisyah, "Kunjungan Posyandu RW 05",
                LocalDate.of(2026, 11, 30), LocalTime.of(8, 30), "Posyandu Melati", "Bawa buku KIA");
        JadwalImunisasi imunisasi = new JadwalImunisasi(aisyah, "Imunisasi Campak",
                LocalDate.of(2026, 12, 5), LocalTime.of(9, 0), "Puskesmas", null, "Campak", 2);

        List<Jadwal> daftar = List.of(posyandu, imunisasi);
        assertEquals("Posyandu", daftar.get(0).getJenis());
        assertEquals("calendar-check", daftar.get(0).getIkon());
        assertEquals("Imunisasi", daftar.get(1).getJenis());
        assertEquals("syringe", daftar.get(1).getIkon());
        assertEquals(LocalDateTime.of(2026, 11, 30, 8, 30), posyandu.getWaktu());
        assertFalse(posyandu.isSudahLewat(LocalDateTime.of(2026, 11, 30, 8, 30)));
        assertTrue(posyandu.isSudahLewat(LocalDateTime.of(2026, 11, 30, 8, 31)));

        // Nama kegiatan Posyandu tersinkron dengan judul
        assertEquals("Kunjungan Posyandu RW 05", posyandu.getNamaKegiatan());
        posyandu.setNamaKegiatan("Penimbangan Balita RW 05");
        assertEquals("Penimbangan Balita RW 05", posyandu.getJudul());
        assertEquals("Penimbangan Balita RW 05", posyandu.getNamaKegiatan());
        posyandu.setJudul("Posyandu Melati Bulanan");
        assertEquals("Posyandu Melati Bulanan", posyandu.getNamaKegiatan());

        // Detail imunisasi
        assertEquals("Campak", imunisasi.getJenisImunisasi());
        assertEquals(2, imunisasi.getDosisKe());
        imunisasi.setJenisImunisasi("DPT-HB-Hib");
        imunisasi.setDosisKe(3);
        assertEquals("DPT-HB-Hib", imunisasi.getJenisImunisasi());
        assertEquals(3, imunisasi.getDosisKe());

        // Overload tanpa argumen isSudahLewat() untuk masa lalu dan masa depan jauh
        Jadwal masaLalu = new JadwalPosyandu(aisyah, "Posyandu Lalu",
                LocalDate.of(2020, 1, 1), LocalTime.of(8, 0), null, null);
        Jadwal masaDepan = new JadwalPosyandu(aisyah, "Posyandu Masa Depan",
                LocalDate.of(2099, 12, 31), LocalTime.of(8, 0), null, null);
        assertTrue(masaLalu.isSudahLewat());
        assertFalse(masaDepan.isSudahLewat());
    }

    @Test
    void validasiConstructorDanSetterJadwalMenolakDataTidakValid() {
        LocalDate tgl = LocalDate.of(2026, 12, 1);
        LocalTime jam = LocalTime.of(8, 30);

        assertThrows(IllegalArgumentException.class,
                () -> new JadwalPosyandu(null, "Posyandu", tgl, jam, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new JadwalPosyandu(aisyah, "   ", tgl, jam, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new JadwalPosyandu(aisyah, "Posyandu", null, jam, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new JadwalPosyandu(aisyah, "Posyandu", tgl, null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new JadwalImunisasi(aisyah, "Imunisasi", tgl, jam, null, null, "BCG", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new JadwalImunisasi(aisyah, "Imunisasi", tgl, jam, null, null, "BCG", -2));

        JadwalImunisasi valid = new JadwalImunisasi(aisyah, "Imunisasi BCG", tgl, jam, "   ", "   ", "   ", 1);
        assertNull(valid.getLokasi());
        assertNull(valid.getCatatan());
        assertNull(valid.getJenisImunisasi());
        assertThrows(IllegalArgumentException.class, () -> valid.setDosisKe(0));
        assertThrows(IllegalArgumentException.class, () -> valid.setAnak(null));
        assertThrows(IllegalArgumentException.class, () -> valid.setJudul(""));
    }

    @Test
    void validasiConstructorDanSetterReminderMenolakDataTidakValid() {
        LocalDate tgl = LocalDate.of(2026, 12, 1);
        LocalTime jam = LocalTime.of(9, 0);

        assertThrows(IllegalArgumentException.class,
                () -> new ReminderSekali(null, aisyah, "Makan", KategoriReminder.MAKAN, tgl, jam));
        assertThrows(IllegalArgumentException.class,
                () -> new ReminderSekali(siti, aisyah, " ", KategoriReminder.MAKAN, tgl, jam));
        assertThrows(IllegalArgumentException.class,
                () -> new ReminderSekali(siti, aisyah, "Makan", null, tgl, jam));
        assertThrows(IllegalArgumentException.class,
                () -> new ReminderSekali(siti, aisyah, "Makan", KategoriReminder.MAKAN, null, jam));
        assertThrows(IllegalArgumentException.class,
                () -> new ReminderSekali(siti, aisyah, "Makan", KategoriReminder.MAKAN, tgl, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ReminderBerulang(siti, aisyah, "Makan", KategoriReminder.MAKAN, tgl, jam, null));

        ReminderBerulang rb = new ReminderBerulang(siti, aisyah, "Makan",
                KategoriReminder.MAKAN, tgl, jam, Pengulangan.HARIAN);
        assertThrows(IllegalArgumentException.class, () -> rb.setPengulangan(null));
        assertThrows(IllegalArgumentException.class, () -> rb.setKategori(null));
        assertThrows(IllegalArgumentException.class, () -> rb.setTanggal(null));
        assertThrows(IllegalArgumentException.class, () -> rb.setJam(null));
    }

    @Test
    void reminderSekaliCekJatuhTempoWaktuBerikutnyaDanToggleAktif() {
        Reminder r = new ReminderSekali(siti, aisyah, "Timbang Rutin",
                KategoriReminder.PENGUKURAN, LocalDate.of(2026, 12, 10), LocalTime.of(9, 0));

        assertInstanceOf(ReminderSekali.class, r);
        assertTrue(r.isAktif());
        assertEquals("Sekali", r.getKeteranganPola());
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 10, 9, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 1, 8, 0)));
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 10, 9, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 10, 9, 0)));
        assertTrue(r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 10, 9, 1)).isEmpty());

        // Cek jatuh tempo per LocalDateTime dan per LocalDate
        assertFalse(r.isJatuhTempo(LocalDateTime.of(2026, 12, 10, 8, 59)));
        assertTrue(r.isJatuhTempo(LocalDateTime.of(2026, 12, 10, 9, 0)));
        assertTrue(r.isJatuhTempo(LocalDateTime.of(2026, 12, 10, 9, 30)));
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 10, 9, 0)),
                r.waktuJatuhTempoSaat(LocalDateTime.of(2026, 12, 10, 9, 30)));
        assertTrue(r.waktuJatuhTempoSaat(LocalDateTime.of(2026, 12, 10, 8, 59)).isEmpty());

        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 12, 10)));
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 12, 9)));
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 12, 11)));

        // Nonaktifkan lalu aktifkan kembali
        r.nonaktifkan();
        assertFalse(r.isAktif());
        assertFalse(r.isJatuhTempo(LocalDateTime.of(2026, 12, 10, 9, 30)));
        assertTrue(r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 1, 8, 0)).isEmpty());
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 12, 10)));

        r.aktifkan();
        assertTrue(r.isAktif());
        assertTrue(r.isJatuhTempo(LocalDateTime.of(2026, 12, 10, 9, 0)));

        // Overload tanpa argumen hitungWaktuBerikutnya()
        Reminder masaDepan = new ReminderSekali(siti, null, "Pengingat Jauh",
                KategoriReminder.LAINNYA, LocalDate.of(2099, 6, 1), LocalTime.of(10, 0));
        assertEquals(LocalDateTime.of(2099, 6, 1, 10, 0), masaDepan.hitungWaktuBerikutnya());
        masaDepan.nonaktifkan();
        assertNull(masaDepan.hitungWaktuBerikutnya());
    }

    @Test
    void reminderBerulangHarianMenghitungKejadianBerikutnyaDanJatuhTempo() {
        Reminder r = new ReminderBerulang(siti, aisyah, "Makan Siang Protein",
                KategoriReminder.MAKAN, LocalDate.of(2026, 11, 29), LocalTime.of(12, 0),
                Pengulangan.HARIAN);

        assertEquals("Berulang Harian", r.getKeteranganPola());
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 29, 12, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 11, 20, 8, 0)));
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 5, 12, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 5, 11, 30)));
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 6, 12, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 5, 12, 1)));

        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 11, 28)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 11, 29)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 12, 15)));

        assertFalse(r.isJatuhTempo(LocalDateTime.of(2026, 12, 5, 11, 59)));
        assertTrue(r.isJatuhTempo(LocalDateTime.of(2026, 12, 5, 12, 0)));
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 5, 12, 0)),
                r.waktuJatuhTempoSaat(LocalDateTime.of(2026, 12, 5, 12, 15)));
    }

    @Test
    void reminderBerulangMingguanMenghitungKejadianBerikutnyaDanJatuhTempo() {
        Reminder r = new ReminderBerulang(siti, null, "Evaluasi Menu Mingguan",
                KategoriReminder.LAINNYA, LocalDate.of(2026, 11, 1), LocalTime.of(8, 0),
                Pengulangan.MINGGUAN);

        // 2026-11-01 adalah Minggu; 2026-11-04 (Rabu) -> Minggu berikutnya 2026-11-08
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 8, 8, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 11, 4, 10, 0)));
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 15, 8, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 11, 15, 7, 59)));
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 22, 8, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 11, 15, 8, 1)));

        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 11, 8)));
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 11, 9)));
        assertTrue(r.isJatuhTempo(LocalDateTime.of(2026, 11, 8, 8, 0)));
        assertFalse(r.isJatuhTempo(LocalDateTime.of(2026, 11, 9, 8, 0)));
    }

    @Test
    void reminderBerulangBulananTanggal31MenyesuaikanAkhirBulanDanTahunKabisat() {
        Reminder r = new ReminderBerulang(siti, aisyah, "Pengukuran Akhir Bulan",
                KategoriReminder.PENGUKURAN, LocalDate.of(2026, 1, 31), LocalTime.of(10, 0),
                Pengulangan.BULANAN);

        // Setelah 31 Jan 2026 -> 28 Feb 2026 (bukan tahun kabisat)
        assertEquals(Optional.of(LocalDateTime.of(2026, 2, 28, 10, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 1, 31, 10, 1)));
        // Setelah 28 Feb 2026 -> kembali ke 31 Mar 2026
        assertEquals(Optional.of(LocalDateTime.of(2026, 3, 31, 10, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 2, 28, 10, 1)));
        // Setelah 31 Mar 2026 -> 30 Apr 2026
        assertEquals(Optional.of(LocalDateTime.of(2026, 4, 30, 10, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 3, 31, 10, 1)));
        // Tahun kabisat 2028 -> 29 Feb 2028
        assertEquals(Optional.of(LocalDateTime.of(2028, 2, 29, 10, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2028, 2, 1, 0, 0)));

        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 1, 31)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 2, 28)));
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 3, 28)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 3, 31)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 4, 30)));
        assertTrue(r.isJatuhTempo(LocalDateTime.of(2026, 2, 28, 10, 0)));
        assertFalse(r.isJatuhTempo(LocalDateTime.of(2026, 2, 28, 9, 59)));

        // Overload 0-arg hitungWaktuBerikutnya() mengembalikan waktu valid saat aktif
        assertNotNull(r.hitungWaktuBerikutnya());

        r.nonaktifkan();
        assertTrue(r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 2, 1, 0, 0)).isEmpty());
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 2, 28)));
        assertFalse(r.isJatuhTempo(LocalDateTime.of(2026, 2, 28, 10, 0)));
    }

    @Test
    void logPengingatMenyimpanDataDanMenandaiDibaca() {
        Reminder r = new ReminderSekali(siti, aisyah, "Beli Vitamin",
                KategoriReminder.LAINNYA, LocalDate.of(2026, 12, 10), LocalTime.of(9, 0));
        LocalDateTime waktuJatuhTempo = LocalDateTime.of(2026, 12, 10, 9, 0);
        LocalDateTime diprosesPada = LocalDateTime.of(2026, 12, 10, 9, 1);

        LogPengingat log = new LogPengingat(r, waktuJatuhTempo, diprosesPada, "Pengingat: Beli Vitamin");
        assertEquals(r, log.getReminder());
        assertEquals(waktuJatuhTempo, log.getWaktuJatuhTempo());
        assertEquals(diprosesPada, log.getDiprosesPada());
        assertEquals("Pengingat: Beli Vitamin", log.getPesan());
        assertFalse(log.isDibaca());

        log.tandaiDibaca();
        assertTrue(log.isDibaca());
    }
}
