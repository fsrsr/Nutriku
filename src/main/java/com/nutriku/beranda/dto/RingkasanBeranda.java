package com.nutriku.beranda.dto;

import com.nutriku.jadwal.dto.ItemPengingat;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.menu.entity.Menu;

import java.time.LocalDate;
import java.util.List;

/**
 * Isi beranda orang tua untuk anak aktif (F-04). Data ukur bernilai null jika anak belum pernah diukur.
 *
 * @param usiaTeks       usia anak saat ini
 * @param beratBadan     berat badan terakhir (kg)
 * @param tinggiBadan    tinggi badan terakhir (cm)
 * @param zTbU           Z-score TB/U terakhir
 * @param status         status gizi terakhir
 * @param saran          saran dari penilaian terakhir
 * @param tanggalUkur    tanggal pengukuran terakhir
 * @param grafikLabel    tanggal ukur untuk grafik tinggi
 * @param grafikTinggi   tinggi anak untuk grafik
 * @param grafikMinus2Sd garis -2 SD WHO untuk grafik
 * @param pengingat      3 pengingat terdekat
 * @param menuHariIni    satu menu balita yang cocok untuk hari ini, null jika tidak ada
 */
public record RingkasanBeranda(String usiaTeks, Double beratBadan, Double tinggiBadan, Double zTbU,
                               StatusGizi status, String saran, LocalDate tanggalUkur,
                               List<String> grafikLabel, List<Double> grafikTinggi, List<Double> grafikMinus2Sd,
                               List<ItemPengingat> pengingat, Menu menuHariIni) {

    /** @return true jika anak sudah punya pengukuran yang dinilai */
    public boolean isSudahDiukur() {
        return status != null;
    }
}
