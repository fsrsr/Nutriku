package com.nutriku.menu.entity;

import com.nutriku.menu.dto.KriteriaMenu;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("BALITA")
public class MenuBalita extends Menu {

    public static final int USIA_MIN_BULAN = 12;
    public static final int USIA_MAKS_BULAN = 59;

    @Column(name = "usia_min_bulan")
    private Integer usiaMinBulan;

    @Column(name = "usia_maks_bulan")
    private Integer usiaMaksBulan;

    @Column(name = "foto_path")
    private String fotoPath;

    protected MenuBalita() {
    }

    public MenuBalita(String nama, String deskripsi, WaktuMakan waktuMakan,
                      double kalori, String labelGizi,
                      int usiaMinBulan, int usiaMaksBulan) {
        super(nama, deskripsi, waktuMakan, kalori, labelGizi);

        if (usiaMinBulan < USIA_MIN_BULAN
                || usiaMaksBulan > USIA_MAKS_BULAN
                || usiaMinBulan > usiaMaksBulan) {
            throw new IllegalArgumentException("Rentang usia menu balita tidak valid.");
        }

        this.usiaMinBulan = usiaMinBulan;
        this.usiaMaksBulan = usiaMaksBulan;
    }

    @Override
    public boolean cocokUntuk(KriteriaMenu k) {
        if (k == null || k.untukIbu()) {
            return false;
        }

        return k.usiaBulan() >= usiaMinBulan
                && k.usiaBulan() <= usiaMaksBulan;
    }

    @Override
    public String getSasaran() {
        return "Balita";
    }

    public int getUsiaMinBulan() {
        return usiaMinBulan;
    }

    public void setUsiaMinBulan(int usiaMinBulan) {
        this.usiaMinBulan = usiaMinBulan;
    }

    public int getUsiaMaksBulan() {
        return usiaMaksBulan;
    }

    public void setUsiaMaksBulan(int usiaMaksBulan) {
        this.usiaMaksBulan = usiaMaksBulan;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }
}
