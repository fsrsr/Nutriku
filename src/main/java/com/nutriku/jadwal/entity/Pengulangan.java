package com.nutriku.jadwal.entity;

/**
 * Pola pengulangan untuk {@link ReminderBerulang}.
 */
public enum Pengulangan {

    /** Berulang setiap hari. */
    HARIAN("Harian"),

    /** Berulang setiap minggu (7 hari). */
    MINGGUAN("Mingguan"),

    /** Berulang setiap bulan pada tanggal yang sama (menyesuaikan akhir bulan). */
    BULANAN("Bulanan");

    private final String label;

    Pengulangan(String label) {
        this.label = label;
    }

    /** @return label tampilan dalam Bahasa Indonesia, contoh "Harian" */
    public String getLabel() {
        return label;
    }
}
