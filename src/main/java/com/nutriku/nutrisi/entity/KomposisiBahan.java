package com.nutriku.nutrisi.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Satu baris bahan di dalam {@link Makanan}: menghubungkan sebuah {@link BahanMakanan}
 * dengan gramasi yang dipakai. Tidak bisa berdiri sendiri (komposisi dari Makanan).
 */
@Entity
@Table(name = "komposisi_bahan")
public class KomposisiBahan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "makanan_id", nullable = false)
    private Makanan makanan;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "bahan_id", nullable = false)
    private BahanMakanan bahan;

    @Column(nullable = false)
    private double gram;

    /** Konstruktor kosong untuk JPA. */
    protected KomposisiBahan() {
    }

    /**
     * @param makanan makanan pemilik komposisi
     * @param bahan   bahan yang dipakai
     * @param gram    berat bahan dalam gram, tidak boleh negatif
     */
    public KomposisiBahan(Makanan makanan, BahanMakanan bahan, double gram) {
        this.makanan = makanan;
        this.bahan = bahan;
        setGram(gram);
    }

    /**
     * @return kandungan gizi bahan ini untuk gramasi yang dipakai (satu porsi)
     */
    public KandunganGizi hitungGizi() {
        return bahan.hitungGizi(gram);
    }

    /** @return makanan pemilik komposisi */
    public Makanan getMakanan() {
        return makanan;
    }

    /** @return bahan makanan yang dipakai */
    public BahanMakanan getBahan() {
        return bahan;
    }

    /** @return berat bahan (gram) */
    public double getGram() {
        return gram;
    }

    /**
     * @param gram berat baru dalam gram
     * @throws IllegalArgumentException jika gram negatif atau bukan angka
     */
    public void setGram(double gram) {
        if (Double.isNaN(gram) || gram < 0) {
            throw new IllegalArgumentException("Gramasi tidak boleh negatif.");
        }
        this.gram = gram;
    }
}
