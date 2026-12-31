package com.nutriku.laporan;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.laporan.entity.IndikatorWho;
import com.nutriku.laporan.entity.StandarWho;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Rumus LMS dengan data sintetis (bukan nilai WHO). */
class StandarWhoTest {

    @Test
    void zScoreTepatPadaMedianAdalahNol() {
        StandarWho s = new StandarWho(IndikatorWho.TB_U, JenisKelamin.PEREMPUAN, 24, 1.0, 86.4, 0.035);
        assertEquals(0.0, s.zScore(86.4), 1e-9);
    }

    @Test
    void rumusLmsDenganLTidakNol() {
        StandarWho s = new StandarWho(IndikatorWho.TB_U, JenisKelamin.LAKI_LAKI, 12, 0.5, 100, 0.1);
        // ((110/100)^0.5 - 1) / (0.5 * 0.1)
        assertEquals((Math.sqrt(1.1) - 1) / 0.05, s.zScore(110), 1e-9);
    }

    @Test
    void rumusLmsDenganLNolMemakaiLogaritma() {
        StandarWho s = new StandarWho(IndikatorWho.TB_U, JenisKelamin.LAKI_LAKI, 12, 0, 100, 0.1);
        assertEquals(Math.log(1.1) / 0.1, s.zScore(110), 1e-9);
    }

    @Test
    void nilaiPadaSdKebalikanZScore() {
        StandarWho l1 = new StandarWho(IndikatorWho.TB_U, JenisKelamin.LAKI_LAKI, 12, 1, 80, 0.04);
        assertEquals(80 * (1 - 2 * 0.04), l1.nilaiPadaSd(-2), 1e-9);
        assertEquals(-2.0, l1.zScore(l1.nilaiPadaSd(-2)), 1e-9);
        StandarWho l0 = new StandarWho(IndikatorWho.TB_U, JenisKelamin.LAKI_LAKI, 12, 0, 80, 0.04);
        assertEquals(1.5, l0.zScore(l0.nilaiPadaSd(1.5)), 1e-9);
    }

    @Test
    void indikatorBeratDiLuarTigaSdMemakaiKoreksiWho() {
        StandarWho s = new StandarWho(IndikatorWho.BB_U, JenisKelamin.LAKI_LAKI, 12, -0.5, 10, 0.12);
        double sd3 = s.nilaiPadaSd(3);
        double jarak = sd3 - s.nilaiPadaSd(2);
        assertEquals(4.0, s.zScore(sd3 + jarak), 1e-9);
        double sd3neg = s.nilaiPadaSd(-3);
        double jarakNeg = s.nilaiPadaSd(-2) - sd3neg;
        assertEquals(-3.5, s.zScore(sd3neg - jarakNeg / 2), 1e-9);
    }

    @Test
    void indikatorTinggiTidakDikoreksi() {
        StandarWho s = new StandarWho(IndikatorWho.TB_U, JenisKelamin.LAKI_LAKI, 12, 1, 80, 0.04);
        assertEquals(-5.0, s.zScore(80 * (1 - 5 * 0.04)), 1e-9);
    }
}
