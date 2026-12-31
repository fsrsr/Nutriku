package com.nutriku.laporan.dto;

import com.nutriku.laporan.entity.PenilaianRisiko;

import java.time.LocalDate;
import java.util.List;

/**
 * Data halaman laporan pertumbuhan: deret grafik dan penilaian terakhir anak.
 * Median dan minus2Sd hanya terisi untuk grafik tinggi badan (TB/U WHO).
 *
 * @param label           tanggal ukur (format Indonesia)
 * @param dataTinggi      tinggi badan anak (cm), kosong jika tidak diminta
 * @param dataBerat       berat badan anak (kg), kosong jika tidak diminta
 * @param median          median TB/U WHO pada usia saat ukur
 * @param minus2Sd        garis -2 SD TB/U WHO pada usia saat ukur
 * @param terakhir        penilaian pengukuran terakhir, null jika belum ada pengukuran
 * @param tanggalTerakhir tanggal pengukuran terakhir, null jika belum ada
 */
public record LaporanPertumbuhan(List<String> label, List<Double> dataTinggi, List<Double> dataBerat,
                                 List<Double> median, List<Double> minus2Sd,
                                 PenilaianRisiko terakhir, LocalDate tanggalTerakhir) {

    /** @return true jika periode terpilih tidak punya data pengukuran */
    public boolean isKosong() {
        return label.isEmpty();
    }
}
