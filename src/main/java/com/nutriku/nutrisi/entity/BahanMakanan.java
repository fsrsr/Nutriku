package com.nutriku.nutrisi.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Bahan makanan dengan kandungan gizi per 100 gram (acuan TKPI).
 * Dipakai fitur cek nutrisi (Tahap 7) dan rekomendasi menu (Tahap 6).
 */
@Entity
@Table(name = "bahan_makanan")
public class BahanMakanan extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String nama;

    @Embedded
    private KandunganGizi giziPer100g;

    /** Konstruktor kosong untuk JPA. */
    protected BahanMakanan() {
    }

    /**
     * @param nama        nama bahan, contoh "Telur Ayam"
     * @param giziPer100g kandungan gizi per 100 gram
     */
    public BahanMakanan(String nama, KandunganGizi giziPer100g) {
        this.nama = nama;
        this.giziPer100g = giziPer100g;
    }

    /**
     * @param gram berat bahan dalam gram
     * @return kandungan gizi untuk berat tersebut
     */
    public KandunganGizi hitungGizi(double gram) {
        return giziPer100g.kali(gram / 100.0);
    }

    /** @return nama bahan */
    public String getNama() {
        return nama;
    }

    /** @param nama nama bahan baru */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return kandungan gizi per 100 gram */
    public KandunganGizi getGiziPer100g() {
        return giziPer100g;
    }

    /** @param giziPer100g kandungan gizi per 100 gram yang baru */
    public void setGiziPer100g(KandunganGizi giziPer100g) {
        this.giziPer100g = giziPer100g;
    }
}
