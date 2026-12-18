package com.nutriku.nutrisi.service;

/**
 * Dilempar saat admin menyimpan bahan dengan nama yang sudah dipakai bahan lain.
 */
public class NamaBahanDuplikatException extends RuntimeException {

    /**
     * @param nama nama bahan yang sudah ada
     */
    public NamaBahanDuplikatException(String nama) {
        super("Bahan dengan nama \"" + nama + "\" sudah ada.");
    }
}
