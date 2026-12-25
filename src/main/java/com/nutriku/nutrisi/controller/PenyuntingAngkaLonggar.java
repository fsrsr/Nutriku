package com.nutriku.nutrisi.controller;

import java.beans.PropertyEditorSupport;

/**
 * Pengubah teks menjadi angka untuk form kalkulator Cek Nutrisi yang tidak pernah menolak input.
 * Kolom angka yang dikosongkan, berisi teks bukan angka, atau memakai koma desimal ("12,5")
 * tidak menyebabkan error 400. Nilai dikonversi apa adanya jika bisa dibaca, selain itu menjadi 0.
 * Batas nilai (gram 0 sampai 5000, porsi 1 sampai 50) tetap dikoreksi oleh setter di DTO.
 */
public class PenyuntingAngkaLonggar extends PropertyEditorSupport {

    private final boolean bulat;

    private PenyuntingAngkaLonggar(boolean bulat) {
        this.bulat = bulat;
    }

    /**
     * @return pengubah untuk atribut bertipe double (gramasi)
     */
    public static PenyuntingAngkaLonggar untukDesimal() {
        return new PenyuntingAngkaLonggar(false);
    }

    /**
     * @return pengubah untuk atribut bertipe int (jumlah porsi), pecahan dibulatkan ke bawah
     */
    public static PenyuntingAngkaLonggar untukBulat() {
        return new PenyuntingAngkaLonggar(true);
    }

    /**
     * @param teks isi kolom form, boleh null atau kosong
     */
    @Override
    public void setAsText(String teks) {
        double nilai = urai(teks);
        setValue(bulat ? (Object) (int) nilai : (Object) nilai);
    }

    /** @return teks angka dari nilai saat ini, kosong jika belum ada nilai */
    @Override
    public String getAsText() {
        Object nilai = getValue();
        return nilai == null ? "" : nilai.toString();
    }

    private static double urai(String teks) {
        if (teks == null || teks.isBlank()) {
            return 0;
        }
        try {
            double nilai = Double.parseDouble(teks.trim().replace(',', '.'));
            return Double.isNaN(nilai) ? 0 : nilai;
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
