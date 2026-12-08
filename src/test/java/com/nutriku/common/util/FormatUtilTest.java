package com.nutriku.common.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit test format tanggal dan angka Indonesia.
 */
class FormatUtilTest {

    private final FormatUtil format = new FormatUtil();

    @Test
    void tanggalPendekIndonesia() {
        assertEquals("15 Jan 2024", format.tanggal(LocalDate.of(2024, 1, 15)));
        assertEquals("05 Mei 2023", format.tanggal(LocalDate.of(2023, 5, 5)));
        assertEquals("17 Agu 2026", format.tanggal(LocalDate.of(2026, 8, 17)));
        assertEquals("01 Des 2026", format.tanggal(LocalDate.of(2026, 12, 1)));
    }

    @Test
    void tanggalPanjangIndonesia() {
        assertEquals("10 Mei 2023", format.tanggalPanjang(LocalDate.of(2023, 5, 10)));
        assertEquals("15 Januari 2024", format.tanggalPanjang(LocalDate.of(2024, 1, 15)));
    }

    @Test
    void tanggalWaktuDanJam() {
        LocalDateTime w = LocalDateTime.of(2026, 11, 3, 8, 5);
        assertEquals("03 Nov 2026, 08.05", format.tanggalWaktu(w));
        assertEquals("08.05", format.jam(w));
    }

    @Test
    void nilaiNullMenjadiStrip() {
        assertEquals("-", format.tanggal(null));
        assertEquals("-", format.tanggalWaktu(null));
        assertEquals("-", format.angka(null));
    }

    @Test
    void angkaMemakaiKomaDesimalDanTitikRibuan() {
        assertEquals("86,5", format.angka(86.5));
        assertEquals("10,3", format.angka(10.25));
        assertEquals("-0,40", format.angka(-0.4, 2));
        assertEquals("1.250", format.angka(1250.0, 0));
        assertEquals("1.250,0", format.angka(1250.0));
    }
}
