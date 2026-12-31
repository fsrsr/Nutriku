package com.nutriku.jadwal.dto;

import java.time.LocalDate;

/**
 * Satu sel pada grid kalender bulanan (Minggu sampai Sabtu).
 * Sel kosong sebelum tanggal 1 memiliki {@code tanggal == null}.
 *
 * @param tanggal      nomor tanggal 1..31, atau null untuk sel pengisi awal bulan
 * @param hariIni      true jika sel adalah tanggal hari ini
 * @param adaJadwal    true jika ada jadwal atau pengingat pada tanggal ini
 * @param tanggalPenuh tanggal lengkap untuk tautan filter harian, null jika sel kosong
 * @param dipilih      true jika sel sedang aktif sebagai filter tanggal
 */
public record HariKalender(Integer tanggal, boolean hariIni, boolean adaJadwal,
                           LocalDate tanggalPenuh, boolean dipilih) {

    /**
     * Konstruktor 3 argumen tanpa info filter tanggal.
     *
     * @param tanggal   nomor tanggal 1..31
     * @param hariIni   true jika hari ini
     * @param adaJadwal true jika ada jadwal/pengingat
     */
    public HariKalender(Integer tanggal, boolean hariIni, boolean adaJadwal) {
        this(tanggal, hariIni, adaJadwal, null, false);
    }

    /** @return sel kosong sebelum tanggal 1 */
    public static HariKalender kosong() {
        return new HariKalender(null, false, false, null, false);
    }
}
