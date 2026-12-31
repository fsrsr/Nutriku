package com.nutriku.laporan.service;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.laporan.entity.IndikatorWho;
import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.pengukuran.entity.Pengukuran;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Penghitung risiko stunting memakai standar WHO (rumus LMS). Implementasi utama
 * {@link PenghitungRisiko}; tidak aktif pada profil "stub" (diganti PenghitungRisikoDummy).
 * Status utama dari Z-score TB/U; Z-score BB/U dan BB/TB disimpan sebagai informasi tambahan.
 */
@Component
@Profile("!stub")
public class PenghitungZScoreWho implements PenghitungRisiko {

    private final TabelWho tabelWho;

    /**
     * @param tabelWho tabel LMS WHO (agregasi)
     */
    public PenghitungZScoreWho(TabelWho tabelWho) {
        this.tabelWho = tabelWho;
    }

    /**
     * Menilai pengukuran: Z-score TB/U (status), BB/U, dan BB/PB atau BB/TB.
     *
     * @param p pengukuran yang dinilai
     * @return penilaian risiko
     * @throws DiLuarRentangWhoException jika usia di luar 0 sampai 60 bulan
     */
    @Override
    public PenilaianRisiko hitung(Pengukuran p) {
        int usia = p.getUsiaBulanSaatUkur();
        JenisKelamin jk = p.getAnak().getJenisKelamin();
        double zTbU = bulatkan(tabelWho.menurutUsia(IndikatorWho.TB_U, jk, usia).zScore(p.getTinggiBadan()));
        double zBbU = bulatkan(tabelWho.menurutUsia(IndikatorWho.BB_U, jk, usia).zScore(p.getBeratBadan()));
        double kunciTinggi = Math.round(p.getTinggiBadan() * 2) / 2.0;
        // BB/TB hanya informasi tambahan: tinggi di luar tabel tidak menolak pengukuran
        Double zBbTb = tabelWho.cari(IndikatorWho.beratMenurutTinggi(usia), jk, kunciTinggi)
                .map(s -> bulatkan(s.zScore(p.getBeratBadan())))
                .orElse(null);
        StatusGizi status = StatusGizi.dariZScore(zTbU);
        return new PenilaianRisiko(p, usia, zTbU, zBbU, zBbTb, status, status.saranDefault());
    }

    private static double bulatkan(double z) {
        return Math.round(z * 100) / 100.0;
    }
}
