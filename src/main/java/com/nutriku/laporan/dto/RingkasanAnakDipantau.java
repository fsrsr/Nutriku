package com.nutriku.laporan.dto;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.laporan.entity.StatusGizi;

import java.time.LocalDate;

/**
 * Satu baris tabel Pantau Anak Berisiko (pengukuran terakhir tiap anak).
 *
 * @param id           id anak
 * @param nama         nama anak
 * @param rw           RW orang tua, boleh null
 * @param usiaTeks     usia saat ini, contoh "2 tahun 3 bulan"
 * @param jk           jenis kelamin
 * @param namaOrangTua nama orang tua
 * @param noHp         nomor HP orang tua
 * @param tanggalUkur  tanggal pengukuran terakhir
 * @param bb           berat badan (kg)
 * @param tb           tinggi badan (cm)
 * @param zTbU         Z-score TB/U
 * @param status       status gizi
 */
public record RingkasanAnakDipantau(Long id, String nama, String rw, String usiaTeks, JenisKelamin jk,
                                    String namaOrangTua, String noHp, LocalDate tanggalUkur,
                                    double bb, double tb, double zTbU, StatusGizi status) {
}
