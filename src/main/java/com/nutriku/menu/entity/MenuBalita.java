package com.nutriku.menu.entity;

import com.nutriku.menu.dto.KriteriaMenu;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Menu untuk balita. Cocok jika usia anak berada di antara usia minimal dan maksimal menu.
 */
@Entity
@DiscriminatorValue("BALITA")
public class MenuBalita extends Menu {

    /*
     * Memakai Integer (bukan int) agar kolom di tabel menu boleh kosong
     * untuk menu jenis lain (SINGLE_TABLE).
     */
    @Column(name = "usia_min_bulan")
    private Integer usiaMinBulan;

    @Column(name = "usia_maks_bulan")
    private Integer usiaMaksBulan;

    /** Konstruktor kosong untuk JPA. */
    protected MenuBalita() {
    }

    /**
     * @param nama          nama menu
     * @param deskripsi     deskripsi singkat
     * @param waktuMakan    waktu makan
     * @param kalori        jumlah kalori
     * @param labelGizi     label gizi dipisah koma
     * @param usiaMinBulan  usia anak minimal (bulan)
     * @param usiaMaksBulan usia anak maksimal (bulan)
     */
    public MenuBalita(String nama, String deskripsi, WaktuMakan waktuMakan, double kalori,
                      String labelGizi, int usiaMinBulan, int usiaMaksBulan) {
        super(nama, deskripsi, waktuMakan, kalori, labelGizi);
        this.usiaMinBulan = usiaMinBulan;
        this.usiaMaksBulan = usiaMaksBulan;
    }

    /**
     * @param k kriteria pengguna
     * @return true jika kriteria untuk balita dan usia anak dalam rentang menu ini
     */
    @Override
    public boolean cocokUntuk(KriteriaMenu k) {
        if (k == null || k.untukIbu()) {
            return false;
        }
        return k.usiaBulan() >= usiaMinBulan && k.usiaBulan() <= usiaMaksBulan;
    }

    /** @return "Balita" */
    @Override
    public String getSasaran() {
        return "Balita";
    }

    /** @return usia anak minimal (bulan) */
    public int getUsiaMinBulan() {
        return usiaMinBulan;
    }

    /** @param usiaMinBulan usia anak minimal baru (bulan) */
    public void setUsiaMinBulan(int usiaMinBulan) {
        this.usiaMinBulan = usiaMinBulan;
    }

    /** @return usia anak maksimal (bulan) */
    public int getUsiaMaksBulan() {
        return usiaMaksBulan;
    }

    /** @param usiaMaksBulan usia anak maksimal baru (bulan) */
    public void setUsiaMaksBulan(int usiaMaksBulan) {
        this.usiaMaksBulan = usiaMaksBulan;
    }
}