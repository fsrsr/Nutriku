package com.nutriku.menu.entity;

import com.nutriku.menu.dto.KriteriaMenu;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Menu untuk ibu menyusui. Cocok jika usia bayi dan berat badan ibu berada dalam rentang menu.
 */
@Entity
@DiscriminatorValue("IBU_MENYUSUI")
public class MenuIbuMenyusui extends Menu {

    /*
     * Memakai Integer dan Double (bukan tipe primitif) agar kolom di tabel menu
     * boleh kosong untuk menu jenis lain (SINGLE_TABLE).
     */
    @Column(name = "usia_bayi_min_bulan")
    private Integer usiaBayiMinBulan;

    @Column(name = "usia_bayi_maks_bulan")
    private Integer usiaBayiMaksBulan;

    @Column(name = "bb_ibu_min")
    private Double bbIbuMin;

    @Column(name = "bb_ibu_maks")
    private Double bbIbuMaks;

    /** Konstruktor kosong untuk JPA. */
    protected MenuIbuMenyusui() {
    }

    /**
     * @param nama              nama menu
     * @param deskripsi         deskripsi singkat
     * @param waktuMakan        waktu makan
     * @param kalori            jumlah kalori
     * @param labelGizi         label gizi dipisah koma
     * @param usiaBayiMinBulan  usia bayi minimal (bulan)
     * @param usiaBayiMaksBulan usia bayi maksimal (bulan)
     * @param bbIbuMin          berat badan ibu minimal (kg)
     * @param bbIbuMaks         berat badan ibu maksimal (kg)
     */
    public MenuIbuMenyusui(String nama, String deskripsi, WaktuMakan waktuMakan, double kalori,
                           String labelGizi, int usiaBayiMinBulan, int usiaBayiMaksBulan,
                           double bbIbuMin, double bbIbuMaks) {
        super(nama, deskripsi, waktuMakan, kalori, labelGizi);
        this.usiaBayiMinBulan = usiaBayiMinBulan;
        this.usiaBayiMaksBulan = usiaBayiMaksBulan;
        this.bbIbuMin = bbIbuMin;
        this.bbIbuMaks = bbIbuMaks;
    }

    /**
     * @param k kriteria pengguna
     * @return true jika kriteria untuk ibu menyusui, serta usia bayi dan berat badan ibu dalam rentang
     */
    @Override
    public boolean cocokUntuk(KriteriaMenu k) {
        if (k == null || !k.untukIbu() || k.bbIbu() == null) {
            return false;
        }
        boolean usiaCocok = k.usiaBulan() >= usiaBayiMinBulan && k.usiaBulan() <= usiaBayiMaksBulan;
        boolean beratCocok = k.bbIbu() >= bbIbuMin && k.bbIbu() <= bbIbuMaks;
        return usiaCocok && beratCocok;
    }

    /** @return "Ibu Menyusui" */
    @Override
    public String getSasaran() {
        return "Ibu Menyusui";
    }

    /** @return usia bayi minimal (bulan) */
    public int getUsiaBayiMinBulan() {
        return usiaBayiMinBulan;
    }

    /** @param usiaBayiMinBulan usia bayi minimal baru (bulan) */
    public void setUsiaBayiMinBulan(int usiaBayiMinBulan) {
        this.usiaBayiMinBulan = usiaBayiMinBulan;
    }

    /** @return usia bayi maksimal (bulan) */
    public int getUsiaBayiMaksBulan() {
        return usiaBayiMaksBulan;
    }

    /** @param usiaBayiMaksBulan usia bayi maksimal baru (bulan) */
    public void setUsiaBayiMaksBulan(int usiaBayiMaksBulan) {
        this.usiaBayiMaksBulan = usiaBayiMaksBulan;
    }

    /** @return berat badan ibu minimal (kg) */
    public double getBbIbuMin() {
        return bbIbuMin;
    }

    /** @param bbIbuMin berat badan ibu minimal baru (kg) */
    public void setBbIbuMin(double bbIbuMin) {
        this.bbIbuMin = bbIbuMin;
    }

    /** @return berat badan ibu maksimal (kg) */
    public double getBbIbuMaks() {
        return bbIbuMaks;
    }

    /** @param bbIbuMaks berat badan ibu maksimal baru (kg) */
    public void setBbIbuMaks(double bbIbuMaks) {
        this.bbIbuMaks = bbIbuMaks;
    }
}