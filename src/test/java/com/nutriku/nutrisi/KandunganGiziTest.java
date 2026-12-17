package com.nutriku.nutrisi;

import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.KandunganGizi;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class KandunganGiziTest {

    private static final double DELTA = 1e-9;
    private final KandunganGizi telur = new KandunganGizi(12.6, 0.7, 10.6, 160, 0, 54, 2.7);

    @Test
    void nolSemuaNilaiNol() {
        assertEquals(new KandunganGizi(0, 0, 0, 0, 0, 0, 0), KandunganGizi.nol());
    }

    @Test
    void tambahMenghasilkanObjekBaruTanpaMengubahAsli() {
        KandunganGizi ayam = new KandunganGizi(27.0, 0, 3.6, 24, 0, 14, 1.5);
        KandunganGizi total = telur.tambah(ayam);

        assertNotSame(telur, total);
        assertEquals(39.6, total.getProtein(), DELTA);
        assertEquals(184, total.getVitaminA(), DELTA);
        assertEquals(4.2, total.getZatBesi(), DELTA);
        assertEquals(12.6, telur.getProtein(), DELTA);
    }

    @Test
    void kaliMenghasilkanObjekBaruTanpaMengubahAsli() {
        KandunganGizi setengah = telur.kali(0.5);

        assertEquals(6.3, setengah.getProtein(), DELTA);
        assertEquals(27, setengah.getKalsium(), DELTA);
        assertEquals(160, telur.getVitaminA(), DELTA);
    }

    @Test
    void tambahDenganNolTidakMengubahNilai() {
        assertEquals(telur, KandunganGizi.nol().tambah(telur));
    }

    @Test
    void bahanMakananMenghitungGiziSesuaiGram() {
        BahanMakanan bahan = new BahanMakanan("Telur Ayam", telur);
        KandunganGizi gizi = bahan.hitungGizi(150);

        assertEquals(18.9, gizi.getProtein(), DELTA);
        assertEquals(4.05, gizi.getZatBesi(), DELTA);
    }
}
