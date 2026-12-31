package com.nutriku.nutrisi.service;

/**
 * Dilempar saat admin menghapus bahan yang masih dipakai makanan atau menu.
 */
public class BahanMasihDipakaiException extends RuntimeException {

    /**
     * @param nama nama bahan yang tidak bisa dihapus
     */
    public BahanMasihDipakaiException(String nama) {
        super("Bahan \"" + nama + "\" masih dipakai oleh makanan atau menu, jadi tidak bisa dihapus.");
    }
}
