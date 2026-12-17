package com.nutriku.laporan.service;

import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.pengukuran.entity.Pengukuran;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Penghitung risiko SEMENTARA untuk profil "stub", agar fitur pengukuran bisa dicoba
 * sebelum PenghitungZScoreWho selesai. Selalu memberi Z-score 0 (Normal). Bukan hasil medis.
 */
@Component
@Profile("stub")
public class PenghitungRisikoDummy implements PenghitungRisiko {

    /**
     * @param p pengukuran yang dinilai
     * @return penilaian dengan semua Z-score 0 dan status Normal
     */
    @Override
    public PenilaianRisiko hitung(Pengukuran p) {
        StatusGizi status = StatusGizi.dariZScore(0.0);
        return new PenilaianRisiko(p, 0, 0.0, 0.0, null, status, status.saranDefault());
    }
}
