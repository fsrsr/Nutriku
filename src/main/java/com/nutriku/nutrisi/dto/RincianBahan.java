package com.nutriku.nutrisi.dto;

import java.math.BigDecimal;

/**
 * Satu baris rincian bahan pada hasil Cek Nutrisi.
 *
 * @param nama nama bahan
 * @param gram gramasi untuk satu porsi
 */
public record RincianBahan(String nama, double gram) {

    /**
     * @return gramasi sebagai teks gaya Indonesia tanpa nol di belakang, contoh "50" atau "12,5"
     */
    public String gramTampil() {
        return BigDecimal.valueOf(gram).stripTrailingZeros().toPlainString().replace('.', ',');
    }
}
