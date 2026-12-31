package com.nutriku.admin.dto;

import com.nutriku.laporan.entity.StatusGizi;

import java.time.LocalDate;
import java.util.List;

/**
 * Angka dan aktivitas di dashboard kader (F-13). Status dihitung dari pengukuran terakhir tiap anak.
 *
 * @param jumlahOrangTua    akun orang tua
 * @param totalAnak         anak terdaftar
 * @param normal            anak berstatus Normal
 * @param waspada           anak berstatus Waspada
 * @param berisiko          anak berstatus Berisiko
 * @param belumDiukur       anak yang belum punya pengukuran
 * @param pengukuranTerbaru 5 pengukuran terbaru
 */
public record RingkasanDashboard(long jumlahOrangTua, long totalAnak, long normal, long waspada, long berisiko,
                                 long belumDiukur, List<Aktivitas> pengukuranTerbaru) {

    /** @return jumlah anak Waspada dan Berisiko */
    public long getPerluDipantau() {
        return waspada + berisiko;
    }

    /**
     * Satu baris aktivitas pengukuran terbaru.
     *
     * @param namaAnak nama anak
     * @param rw       RW orang tua
     * @param tanggal  tanggal ukur
     * @param zTbU     Z-score TB/U, null jika belum dinilai
     * @param status   status gizi, null jika belum dinilai
     */
    public record Aktivitas(String namaAnak, String rw, LocalDate tanggal, Double zTbU, StatusGizi status) {
    }
}
