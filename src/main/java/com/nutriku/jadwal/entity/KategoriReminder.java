package com.nutriku.jadwal.entity;

/**
 * Kategori pengingat untuk {@link Reminder}.
 * Kategori Posyandu dan Imunisasi disimpan pada hierarki {@link Jadwal},
 * sedangkan kategori di enum ini disimpan pada hierarki {@link Reminder}.
 */
public enum KategoriReminder {

    /** Pengingat jadwal makan anak. */
    MAKAN("Makan", "utensils"),

    /** Pengingat pengukuran tinggi dan berat badan rutin. */
    PENGUKURAN("Pengukuran", "ruler"),

    /** Pengingat kegiatan lainnya. */
    LAINNYA("Lainnya", "bell");

    private final String label;
    private final String ikon;

    KategoriReminder(String label, String ikon) {
        this.label = label;
        this.ikon = ikon;
    }

    /** @return label tampilan kategori, contoh "Makan" */
    public String getLabel() {
        return label;
    }

    /** @return nama ikon Lucide yang sesuai dengan kategori */
    public String getIkon() {
        return ikon;
    }
}
