package com.nutriku.jadwal;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.jadwal.entity.Jadwal;
import com.nutriku.jadwal.entity.JadwalImunisasi;
import com.nutriku.jadwal.entity.JadwalPosyandu;
import com.nutriku.jadwal.entity.KategoriReminder;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.entity.Reminder;
import com.nutriku.jadwal.entity.ReminderBerulang;
import com.nutriku.jadwal.entity.ReminderSekali;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test domain untuk hierarki {@link Jadwal} dan {@link Reminder}:
 * polymorphism {@code getJenis()}, {@code hitungWaktuBerikutnya()}, dan {@code isJatuhTempoPada()}.
 */
class JadwalDanReminderTest {

    private final OrangTua siti = new OrangTua("Siti Rahma", "siti@nutriku.id", "x", "08123",
            StatusPengguna.KEDUANYA, "RW 05", "05");
    private final Anak aisyah = new Anak("Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);

    @Test
    void jadwalPosyanduDanImunisasiPolimorfik() {
        Jadwal posyandu = new JadwalPosyandu(aisyah, "Kunjungan Posyandu RW 05",
                LocalDate.of(2026, 11, 30), LocalTime.of(8, 30), "Posyandu Melati", "Bawa buku KIA");
        Jadwal imunisasi = new JadwalImunisasi(aisyah, "Imunisasi Campak",
                LocalDate.of(2026, 12, 5), LocalTime.of(9, 0), "Puskesmas", null, "Campak", 2);

        assertEquals("Posyandu", posyandu.getJenis());
        assertEquals("calendar-check", posyandu.getIkon());
        assertEquals("Imunisasi", imunisasi.getJenis());
        assertEquals("syringe", imunisasi.getIkon());
        assertEquals(LocalDateTime.of(2026, 11, 30, 8, 30), posyandu.getWaktu());
        assertFalse(posyandu.isSudahLewat(LocalDateTime.of(2026, 11, 30, 8, 30)));
        assertTrue(posyandu.isSudahLewat(LocalDateTime.of(2026, 11, 30, 8, 31)));

        JadwalImunisasi detailImun = (JadwalImunisasi) imunisasi;
        assertEquals("Campak", detailImun.getJenisImunisasi());
        assertEquals(2, detailImun.getDosisKe());
    }

    @Test
    void reminderSekaliKosongJikaSudahLewatAtauNonaktif() {
        Reminder r = new ReminderSekali(siti, aisyah, "Timbang Rutin",
                KategoriReminder.PENGUKURAN, LocalDate.of(2026, 12, 10), LocalTime.of(9, 0));

        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 10, 9, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 1, 8, 0)));
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 10, 9, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 10, 9, 0)));
        assertTrue(r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 10, 9, 1)).isEmpty());

        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 12, 10)));
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 12, 9)));
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 12, 11)));

        r.nonaktifkan();
        assertTrue(r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 1, 8, 0)).isEmpty());
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 12, 10)));
    }

    @Test
    void reminderBerulangHarianMenghitungKejadianBerikutnya() {
        Reminder r = new ReminderBerulang(siti, aisyah, "Makan Siang Protein",
                KategoriReminder.MAKAN, LocalDate.of(2026, 11, 29), LocalTime.of(12, 0),
                Pengulangan.HARIAN);

        // Sebelum tanggal mulai -> kembali ke tanggal mulai
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 29, 12, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 11, 20, 8, 0)));
        // Hari berjalan sebelum jam 12:00 -> hari yang sama jam 12:00
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 5, 12, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 5, 11, 30)));
        // Hari berjalan setelah jam 12:00 -> besok jam 12:00
        assertEquals(Optional.of(LocalDateTime.of(2026, 12, 6, 12, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 12, 5, 12, 1)));

        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 11, 28)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 11, 29)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 12, 15)));
    }

    @Test
    void reminderBerulangMingguanMenghitungKejadianBerikutnya() {
        Reminder r = new ReminderBerulang(siti, null, "Evaluasi Menu Mingguan",
                KategoriReminder.LAINNYA, LocalDate.of(2026, 11, 1), LocalTime.of(8, 0),
                Pengulangan.MINGGUAN);

        // 2026-11-01 adalah Minggu; 2026-11-04 (Rabu) -> Minggu berikutnya 2026-11-08
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 8, 8, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 11, 4, 10, 0)));
        // Tepat hari Minggu sebelum jam 08:00 -> hari itu juga
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 15, 8, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 11, 15, 7, 59)));
        // Tepat hari Minggu setelah jam 08:00 -> +7 hari
        assertEquals(Optional.of(LocalDateTime.of(2026, 11, 22, 8, 0)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 11, 15, 8, 1)));

        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 11, 8)));
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 11, 9)));
    }

    @Test
    void reminderBerulangBulananTanggal31MenyesuaikanAkhirBulan() {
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
        assertEquals(Optional.of(LocalDateTime.of(2028, 2, 1, 0, 0)
                .withDayOfMonth(29).withHour(10)),
                r.hitungWaktuBerikutnya(LocalDateTime.of(2028, 2, 1, 0, 0)));

        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 1, 31)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 2, 28)));
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 3, 28)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 3, 31)));
        assertTrue(r.isJatuhTempoPada(LocalDate.of(2026, 4, 30)));

        r.nonaktifkan();
        assertTrue(r.hitungWaktuBerikutnya(LocalDateTime.of(2026, 2, 1, 0, 0)).isEmpty());
        assertFalse(r.isJatuhTempoPada(LocalDate.of(2026, 2, 28)));
    }
}
