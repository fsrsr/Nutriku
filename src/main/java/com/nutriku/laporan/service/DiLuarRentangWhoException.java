package com.nutriku.laporan.service;

/**
 * Dilempar jika ukuran anak di luar rentang tabel WHO (usia 0 sampai 60 bulan).
 * Turunan IllegalArgumentException agar tampil sebagai pesan validasi di form pengukuran.
 */
public class DiLuarRentangWhoException extends IllegalArgumentException {

    /** Pesan bawaan untuk usia di luar rentang. */
    public static final String PESAN_USIA = "Nutriku hanya untuk anak usia 0 sampai 5 tahun.";

    /**
     * @param pesan pesan untuk pengguna
     */
    public DiLuarRentangWhoException(String pesan) {
        super(pesan);
    }
}
