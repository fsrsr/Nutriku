package com.nutriku.common.exception;

/**
 * Dilempar saat pengguna mencoba mengakses data milik pengguna lain. Ditampilkan sebagai halaman 403.
 */
public class AksesDitolakException extends RuntimeException {

    /** Membuat exception dengan pesan bawaan. */
    public AksesDitolakException() {
        super("Anda tidak memiliki akses ke data ini");
    }

    /**
     * Membuat exception dengan pesan.
     *
     * @param pesan penjelasan penolakan akses
     */
    public AksesDitolakException(String pesan) {
        super(pesan);
    }
}
