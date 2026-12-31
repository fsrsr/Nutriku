package com.nutriku.laporan;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.laporan.entity.IndikatorWho;
import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.laporan.service.DiLuarRentangWhoException;
import com.nutriku.laporan.service.PenghitungRisiko;
import com.nutriku.laporan.service.PenghitungZScoreWho;
import com.nutriku.laporan.service.TabelWho;
import com.nutriku.pengukuran.entity.Pengukuran;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Penghitung memakai tabel WHO asli di src/main/resources/who.
 * Nilai pembanding dari tabel WHO bulanan (laki-laki 24 bulan: median 87,1 cm, -2 SD 81,0 cm).
 */
class PenghitungZScoreWhoTest {

    private static final TabelWho TABEL = new TabelWho();
    private final PenghitungRisiko penghitung = new PenghitungZScoreWho(TABEL);
    private final LocalDate lahir = LocalDate.of(2024, 1, 15);

    private Pengukuran ukur(JenisKelamin jk, int usiaBulan, double berat, double tinggi) {
        Anak anak = new Anak("Uji", lahir, jk);
        Pengukuran p = new Pengukuran(lahir.plusMonths(usiaBulan), berat, tinggi, null);
        anak.tambahPengukuran(p);
        return p;
    }

    @Test
    void tabelWhoSesuaiNilaiResmi() {
        assertEquals(87.1, TABEL.median(IndikatorWho.TB_U, JenisKelamin.LAKI_LAKI, 24), 0.05);
        assertEquals(81.0, TABEL.batasMinus2Sd(IndikatorWho.TB_U, JenisKelamin.LAKI_LAKI, 24), 0.05);
        assertEquals(49.1, TABEL.median(IndikatorWho.TB_U, JenisKelamin.PEREMPUAN, 0), 0.05);
    }

    @Test
    void tinggiPadaMedianNormal() {
        PenilaianRisiko r = penghitung.hitung(ukur(JenisKelamin.LAKI_LAKI, 24, 12.2, 87.1));
        assertEquals(0.0, r.getZTbU(), 0.05);
        assertEquals(StatusGizi.NORMAL, r.getStatus());
        assertEquals(24, r.getUsiaBulan());
        assertNotNull(r.getZBbTb());
    }

    @Test
    void tinggiDiBawahMinusDuaBerisiko() {
        PenilaianRisiko r = penghitung.hitung(ukur(JenisKelamin.LAKI_LAKI, 24, 10.5, 80.0));
        assertEquals(StatusGizi.BERISIKO, r.getStatus());
        assertEquals(r.getStatus().saranDefault(), r.getSaran());
    }

    @Test
    void tinggiAntaraMinusSatuDanMinusDuaWaspada() {
        PenilaianRisiko r = penghitung.hitung(ukur(JenisKelamin.LAKI_LAKI, 24, 11.5, 83.5));
        assertEquals(StatusGizi.WASPADA, r.getStatus());
    }

    @Test
    void usiaLebihDariLimaTahunDitolak() {
        DiLuarRentangWhoException e = assertThrows(DiLuarRentangWhoException.class,
                () -> penghitung.hitung(ukur(JenisKelamin.PEREMPUAN, 61, 18, 110)));
        assertEquals("Nutriku hanya untuk anak usia 0 sampai 5 tahun.", e.getMessage());
    }
}
