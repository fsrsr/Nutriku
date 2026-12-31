package com.nutriku.menu.dto;

import com.nutriku.anak.entity.JenisKelamin;

/**
 * Parameter pengguna untuk memilih menu rekomendasi. Bukan entity, tidak disimpan ke database.
 *
 * @param untukIbu  true jika rekomendasi untuk ibu menyusui, false jika untuk balita
 * @param jk        jenis kelamin anak (balita), boleh null untuk ibu menyusui
 * @param usiaBulan usia anak (balita) atau usia bayi (ibu menyusui) dalam bulan
 * @param bbIbu     berat badan ibu dalam kg, boleh null untuk balita
 */
public record KriteriaMenu(boolean untukIbu, JenisKelamin jk, int usiaBulan, Double bbIbu) {

    /**
     * Membuat kriteria untuk rekomendasi menu balita.
     *
     * @param jk            jenis kelamin anak
     * @param usiaAnakBulan usia anak dalam bulan
     * @return kriteria balita
     */
    public static KriteriaMenu untukBalita(JenisKelamin jk, int usiaAnakBulan) {
        return new KriteriaMenu(false, jk, usiaAnakBulan, null);
    }

    /**
     * Membuat kriteria untuk rekomendasi menu ibu menyusui.
     *
     * @param usiaBayiBulan  usia bayi dalam bulan
     * @param beratBadanIbu  berat badan ibu dalam kg
     * @return kriteria ibu menyusui
     */
    public static KriteriaMenu untukIbuMenyusui(int usiaBayiBulan, Double beratBadanIbu) {
        return new KriteriaMenu(true, null, usiaBayiBulan, beratBadanIbu);
    }
}