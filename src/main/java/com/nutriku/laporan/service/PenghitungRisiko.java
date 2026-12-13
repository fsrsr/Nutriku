package com.nutriku.laporan.service;

import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.pengukuran.entity.Pengukuran;

/**
 * Kontrak penghitung risiko stunting. Dipakai lewat tipe interface ini (polymorphism):
 * implementasi asli PenghitungZScoreWho (Tahap 4), sementara PenghitungRisikoDummy (profil stub).
 */
public interface PenghitungRisiko {

    /**
     * Menilai satu pengukuran.
     *
     * @param p pengukuran yang dinilai
     * @return penilaian risiko baru untuk pengukuran tersebut
     */
    PenilaianRisiko hitung(Pengukuran p);
}
