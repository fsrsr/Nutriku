package com.nutriku.common.exception;

/**
 * Dilempar saat berkas unggahan tidak memenuhi syarat (tipe atau ukuran) atau gagal disimpan.
 */
public class BerkasTidakValidException extends RuntimeException {

    /**
     * Membuat exception dengan pesan.
     *
     * @param pesan penjelasan masalah berkas
     */
    public BerkasTidakValidException(String pesan) {
        super(pesan);
    }

    /**
     * Membuat exception dengan pesan dan penyebab.
     *
     * @param pesan    penjelasan masalah berkas
     * @param penyebab exception asal
     */
    public BerkasTidakValidException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
