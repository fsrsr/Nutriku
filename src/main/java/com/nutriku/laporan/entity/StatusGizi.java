package com.nutriku.laporan.entity;

/**
 * Status gizi anak berdasarkan Z-score TB/U WHO.
 * Batas: z >= -1 Normal, -2 <= z < -1 Waspada, z < -2 Berisiko (stunting).
 */
public enum StatusGizi {

    /** Pertumbuhan sesuai standar. */
    NORMAL("Normal", "badge-normal",
            "Pertumbuhan sesuai standar.",
            "Pertahankan asupan protein hewani harian dan lakukan penimbangan rutin setiap bulan."),

    /** Mendekati batas stunting (peringatan dini). */
    WASPADA("Waspada", "badge-waspada",
            "Belum stunting, tetapi mendekati batas (peringatan dini -1 SD).",
            "Tingkatkan frekuensi makan padat gizi, tambahkan protein hewani, dan pantau ketat bulan depan."),

    /** Stunting menurut standar WHO. */
    BERISIKO("Berisiko", "badge-berisiko",
            "Stunting menurut standar WHO (< -2 SD).",
            "Segera konsultasikan dengan Kader Posyandu, Bidan, atau Puskesmas terdekat untuk tindak lanjut.");

    /** Batas bawah Normal. */
    public static final double BATAS_NORMAL = -1.0;

    /** Batas bawah Waspada. */
    public static final double BATAS_WASPADA = -2.0;

    private final String label;
    private final String cssClass;
    private final String deskripsi;
    private final String saranDefault;

    StatusGizi(String label, String cssClass, String deskripsi, String saranDefault) {
        this.label = label;
        this.cssClass = cssClass;
        this.deskripsi = deskripsi;
        this.saranDefault = saranDefault;
    }

    /**
     * Menentukan status dari Z-score.
     *
     * @param z nilai Z-score TB/U
     * @return NORMAL jika z >= -1, WASPADA jika z >= -2, selain itu BERISIKO
     */
    public static StatusGizi dariZScore(double z) {
        if (z >= BATAS_NORMAL) {
            return NORMAL;
        }
        if (z >= BATAS_WASPADA) {
            return WASPADA;
        }
        return BERISIKO;
    }

    /** @return label tampilan, contoh "Waspada" */
    public String label() {
        return label;
    }

    /** @return class badge di nutriku.css, contoh "badge-waspada" */
    public String cssClass() {
        return cssClass;
    }

    /** @return penjelasan singkat status */
    public String deskripsi() {
        return deskripsi;
    }

    /** @return saran tindak lanjut bawaan */
    public String saranDefault() {
        return saranDefault;
    }
}
