package com.nutriku.jadwal.dto;

/**
 * Satu sel pada grid kalender bulanan (Minggu sampai Sabtu).
 * Sel kosong sebelum tanggal 1 memiliki {@code tanggal == null}.
 *
 * @param tanggal   nomor tanggal 1..31, atau null untuk sel pengisi awal bulan
 * @param hariIni   true jika sel adalah tanggal hari ini
 * @param adaJadwal true jika ada jadwal atau pengingat pada tanggal ini
 */
public record HariKalender(Integer tanggal, boolean hariIni, boolean adaJadwal) {

    /** @return sel kosong sebelum tanggal 1 */
    public static HariKalender kosong() {
        return new HariKalender(null, false, false);
    }
}
