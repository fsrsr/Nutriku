package com.nutriku.laporan.dto;

/**
 * Pilihan jenis grafik di halaman laporan pertumbuhan.
 */
public enum JenisGrafik {

    /** Tinggi badan dengan garis median dan -2 SD WHO. */
    TINGGI("Tinggi Badan"),

    /** Berat badan. */
    BERAT("Berat Badan"),

    /** Tinggi dan berat badan. */
    KEDUANYA("Keduanya");

    private final String label;

    JenisGrafik(String label) {
        this.label = label;
    }

    /** @return label chip */
    public String getLabel() {
        return label;
    }

    /** @return true jika grafik memuat tinggi badan */
    public boolean isTinggi() {
        return this != BERAT;
    }

    /** @return true jika grafik memuat berat badan */
    public boolean isBerat() {
        return this != TINGGI;
    }
}
