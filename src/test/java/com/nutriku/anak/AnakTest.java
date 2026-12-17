package com.nutriku.anak;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.pengukuran.entity.Pengukuran;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnakTest {

    private static final LocalDate ACUAN = LocalDate.of(2026, 11, 29);
    private final Anak aisyah = new Anak("Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);

    @Test
    void hitungUsiaBulanMemakaiBulanPenuh() {
        assertEquals(34, aisyah.hitungUsiaBulan(ACUAN));
        assertEquals(33, aisyah.hitungUsiaBulan(LocalDate.of(2026, 11, 14)));
        assertEquals(34, aisyah.hitungUsiaBulan(LocalDate.of(2026, 11, 15)));
        assertEquals(0, aisyah.hitungUsiaBulan(LocalDate.of(2024, 2, 14)));
        assertEquals(0, aisyah.hitungUsiaBulan(LocalDate.of(2023, 12, 1)));
    }

    @Test
    void getUsiaTeksSesuaiFormatPrototype() {
        assertEquals("2 thn 10 bln", aisyah.getUsiaTeks(ACUAN));
        assertEquals("8 bln", aisyah.getUsiaTeks(LocalDate.of(2024, 9, 20)));
        assertEquals("1 thn 0 bln", aisyah.getUsiaTeks(LocalDate.of(2025, 1, 15)));
        assertEquals("0 bln", aisyah.getUsiaTeks(LocalDate.of(2024, 1, 15)));
    }

    @Test
    void tanggalLahirMasaDepanDitolak() {
        assertTrue(Anak.periksaTanggalLahir(ACUAN.plusDays(1), ACUAN).isPresent());
        assertTrue(Anak.periksaTanggalLahir(ACUAN, ACUAN).isEmpty());
    }

    @Test
    void usiaLebihDari60BulanDitolak() {
        assertTrue(Anak.periksaTanggalLahir(ACUAN.minusMonths(60), ACUAN).isEmpty());
        assertTrue(Anak.periksaTanggalLahir(ACUAN.minusMonths(61), ACUAN).isPresent());
    }

    @Test
    void pengukuranTerakhirMengikutiTanggalBukanUrutanTambah() {
        assertTrue(aisyah.getPengukuranTerakhir().isEmpty());
        assertTrue(aisyah.getStatusTerakhir().isEmpty());

        aisyah.tambahPengukuran(new Pengukuran(LocalDate.of(2026, 11, 1), 11.0, 88.0, null));
        aisyah.tambahPengukuran(new Pengukuran(LocalDate.of(2026, 9, 1), 10.5, 86.0, null));

        assertEquals(11.0, aisyah.getPengukuranTerakhir().orElseThrow().getBeratBadan());
        assertEquals(aisyah, aisyah.getPengukuranTerakhir().orElseThrow().getAnak());
        assertTrue(aisyah.getStatusTerakhir().isEmpty());
    }

    @Test
    void inisialDuaHurufPertama() {
        assertEquals("AI", aisyah.getInisial());
        assertEquals("B", new Anak("b", ACUAN, JenisKelamin.LAKI_LAKI).getInisial());
    }
}
