package com.nutriku.nutrisi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Kandungan gizi (value object, immutable). Semua operasi menghasilkan objek baru.
 * Satuan: protein, karbohidrat, lemak (g); vitamin A (mcg); vitamin C, kalsium, zat besi (mg).
 */
@Embeddable
public class KandunganGizi {

    @Column(nullable = false)
    private double protein;

    @Column(nullable = false)
    private double karbohidrat;

    @Column(nullable = false)
    private double lemak;

    @Column(name = "vitamin_a", nullable = false)
    private double vitaminA;

    @Column(name = "vitamin_c", nullable = false)
    private double vitaminC;

    @Column(nullable = false)
    private double kalsium;

    @Column(name = "zat_besi", nullable = false)
    private double zatBesi;

    /** Konstruktor kosong untuk JPA. */
    protected KandunganGizi() {
    }

    /**
     * @param protein     protein (g)
     * @param karbohidrat karbohidrat (g)
     * @param lemak       lemak (g)
     * @param vitaminA    vitamin A (mcg)
     * @param vitaminC    vitamin C (mg)
     * @param kalsium     kalsium (mg)
     * @param zatBesi     zat besi (mg)
     */
    public KandunganGizi(double protein, double karbohidrat, double lemak, double vitaminA,
                         double vitaminC, double kalsium, double zatBesi) {
        this.protein = protein;
        this.karbohidrat = karbohidrat;
        this.lemak = lemak;
        this.vitaminA = vitaminA;
        this.vitaminC = vitaminC;
        this.kalsium = kalsium;
        this.zatBesi = zatBesi;
    }

    /**
     * @return kandungan gizi bernilai nol semua
     */
    public static KandunganGizi nol() {
        return new KandunganGizi(0, 0, 0, 0, 0, 0, 0);
    }

    /**
     * @param lain kandungan gizi yang ditambahkan
     * @return objek baru hasil penjumlahan, objek ini tidak berubah
     */
    public KandunganGizi tambah(KandunganGizi lain) {
        return new KandunganGizi(protein + lain.protein, karbohidrat + lain.karbohidrat, lemak + lain.lemak,
                vitaminA + lain.vitaminA, vitaminC + lain.vitaminC, kalsium + lain.kalsium, zatBesi + lain.zatBesi);
    }

    /**
     * @param faktor pengali, contoh 1.5 untuk 150 g dari gizi per 100 g
     * @return objek baru hasil perkalian, objek ini tidak berubah
     */
    public KandunganGizi kali(double faktor) {
        return new KandunganGizi(protein * faktor, karbohidrat * faktor, lemak * faktor,
                vitaminA * faktor, vitaminC * faktor, kalsium * faktor, zatBesi * faktor);
    }

    /** @return protein (g) */
    public double getProtein() {
        return protein;
    }

    /** @return karbohidrat (g) */
    public double getKarbohidrat() {
        return karbohidrat;
    }

    /** @return lemak (g) */
    public double getLemak() {
        return lemak;
    }

    /** @return vitamin A (mcg) */
    public double getVitaminA() {
        return vitaminA;
    }

    /** @return vitamin C (mg) */
    public double getVitaminC() {
        return vitaminC;
    }

    /** @return kalsium (mg) */
    public double getKalsium() {
        return kalsium;
    }

    /** @return zat besi (mg) */
    public double getZatBesi() {
        return zatBesi;
    }

    /** Dua kandungan sama jika semua nilainya sama. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KandunganGizi k)) {
            return false;
        }
        return Double.compare(protein, k.protein) == 0 && Double.compare(karbohidrat, k.karbohidrat) == 0
                && Double.compare(lemak, k.lemak) == 0 && Double.compare(vitaminA, k.vitaminA) == 0
                && Double.compare(vitaminC, k.vitaminC) == 0 && Double.compare(kalsium, k.kalsium) == 0
                && Double.compare(zatBesi, k.zatBesi) == 0;
    }

    /** @return hash dari semua nilai gizi */
    @Override
    public int hashCode() {
        return Objects.hash(protein, karbohidrat, lemak, vitaminA, vitaminC, kalsium, zatBesi);
    }
}
