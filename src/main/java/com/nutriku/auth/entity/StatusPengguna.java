package com.nutriku.auth.entity;

/**
 * Status orang tua yang dipilih saat registrasi.
 */
public enum StatusPengguna {

    /** Ibu menyusui dan sekaligus orang tua balita. */
    KEDUANYA("Keduanya (Ibu menyusui & Orang tua balita)"),

    /** Ibu menyusui. */
    IBU_MENYUSUI("Ibu menyusui"),

    /** Orang tua balita. */
    ORANG_TUA_BALITA("Orang tua balita");

    private final String label;

    StatusPengguna(String label) {
        this.label = label;
    }

    /**
     * @return label status untuk tampilan
     */
    public String getLabel() {
        return label;
    }
}
