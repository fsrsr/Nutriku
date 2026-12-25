package com.nutriku.nutrisi.dto;

import java.math.BigDecimal;

/**
 * Satu baris bahan di kalkulator Cek Nutrisi: id bahan dan gramasinya (untuk satu porsi).
 * Kalkulator tidak menolak input. Gramasi yang kosong, negatif, atau terlalu besar dikoreksi
 * di setter, seperti perilaku prototype.
 */
public class BarisBahanForm {

    /** Batas gramasi satu bahan (gram). */
    public static final double GRAM_MAKS = 5000;

    private Long bahanId;
    private double gram;

    /** Konstruktor kosong untuk pengikatan data form. */
    public BarisBahanForm() {
    }

    /**
     * @param bahanId id bahan makanan
     * @param gram    gramasi, dikoreksi ke rentang 0 sampai {@link #GRAM_MAKS}
     */
    public BarisBahanForm(Long bahanId, double gram) {
        this.bahanId = bahanId;
        setGram(gram);
    }

    /** @return id bahan makanan, null jika belum dipilih */
    public Long getBahanId() {
        return bahanId;
    }

    /** @param bahanId id bahan makanan */
    public void setBahanId(Long bahanId) {
        this.bahanId = bahanId;
    }

    /** @return gramasi bahan */
    public double getGram() {
        return gram;
    }

    /**
     * @param gram gramasi baru, nilai tidak valid dikoreksi menjadi 0 atau {@link #GRAM_MAKS}
     */
    public void setGram(double gram) {
        if (Double.isNaN(gram) || gram < 0) {
            this.gram = 0;
        } else {
            this.gram = Math.min(gram, GRAM_MAKS);
        }
    }

    /**
     * @return gramasi sebagai teks tanpa nol di belakang, contoh 50 atau 12.5, untuk isi kolom input
     */
    public String getGramTampil() {
        return BigDecimal.valueOf(gram).stripTrailingZeros().toPlainString();
    }
}
