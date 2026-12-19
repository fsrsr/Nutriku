package com.nutriku.menu.entity;

import com.nutriku.common.entity.BaseEntity;
import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.KandunganGizi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Komposisi bahan pada sebuah menu: satu bahan makanan beserta jumlah gramnya.
 * Dipakai untuk menampilkan detail bahan menu.
 */
@Entity
@Table(name = "bahan_menu")
public class BahanMenu extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bahan_id", nullable = false)
    private BahanMakanan bahan;

    @Column(nullable = false)
    private double gram;

    /** Konstruktor kosong untuk JPA. */
    protected BahanMenu() {
    }

    /**
     * @param bahan bahan makanan yang dipakai
     * @param gram  berat bahan dalam gram
     */
    public BahanMenu(BahanMakanan bahan, double gram) {
        this.bahan = bahan;
        this.gram = gram;
    }

    /** @return kandungan gizi bahan ini sesuai gramnya */
    public KandunganGizi hitungGizi() {
        return bahan.hitungGizi(gram);
    }

    /** @return menu pemilik bahan ini */
    public Menu getMenu() {
        return menu;
    }

    /**
     * Dipanggil oleh {@link Menu#tambahBahan(BahanMakanan, double)}, jangan dipanggil langsung.
     *
     * @param menu menu pemilik bahan ini
     */
    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    /** @return bahan makanan */
    public BahanMakanan getBahan() {
        return bahan;
    }

    /** @param bahan bahan makanan baru */
    public void setBahan(BahanMakanan bahan) {
        this.bahan = bahan;
    }

    /** @return berat bahan dalam gram */
    public double getGram() {
        return gram;
    }

    /** @param gram berat bahan baru dalam gram */
    public void setGram(double gram) {
        this.gram = gram;
    }
}