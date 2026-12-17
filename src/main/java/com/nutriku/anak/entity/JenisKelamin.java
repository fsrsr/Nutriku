package com.nutriku.anak.entity;

/**
 * Jenis kelamin anak. Dipakai juga untuk memilih tabel standar WHO.
 */
public enum JenisKelamin {

    /** Anak laki-laki. */
    LAKI_LAKI("Laki-laki"),

    /** Anak perempuan. */
    PEREMPUAN("Perempuan");

    private final String label;

    JenisKelamin(String label) {
        this.label = label;
    }

    /** @return label tampilan, contoh "Perempuan" */
    public String getLabel() {
        return label;
    }
}
