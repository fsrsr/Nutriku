package com.nutriku.nutrisi.dto;

import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.KandunganGizi;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form tambah / edit bahan makanan di halaman admin (tab Bahan &amp; Gizi).
 * Semua nilai gizi untuk 100 gram bahan: protein, karbohidrat, lemak (g), vitamin A (mcg),
 * vitamin C, kalsium, zat besi (mg).
 */
public class BahanForm {

    private static final String WAJIB = "Wajib diisi.";
    private static final String NEGATIF = "Tidak boleh negatif.";

    @NotBlank(message = "Nama bahan wajib diisi.")
    @Size(max = 100, message = "Nama bahan maksimal 100 karakter.")
    private String nama;

    @NotNull(message = WAJIB)
    @DecimalMin(value = "0.0", message = NEGATIF)
    @DecimalMax(value = "100.0", message = "Maksimal 100 g per 100 g bahan.")
    private Double protein;

    @NotNull(message = WAJIB)
    @DecimalMin(value = "0.0", message = NEGATIF)
    @DecimalMax(value = "100.0", message = "Maksimal 100 g per 100 g bahan.")
    private Double karbohidrat;

    @NotNull(message = WAJIB)
    @DecimalMin(value = "0.0", message = NEGATIF)
    @DecimalMax(value = "100.0", message = "Maksimal 100 g per 100 g bahan.")
    private Double lemak;

    @NotNull(message = WAJIB)
    @DecimalMin(value = "0.0", message = NEGATIF)
    @DecimalMax(value = "100000.0", message = "Nilai terlalu besar.")
    private Double vitaminA;

    @NotNull(message = WAJIB)
    @DecimalMin(value = "0.0", message = NEGATIF)
    @DecimalMax(value = "10000.0", message = "Nilai terlalu besar.")
    private Double vitaminC;

    @NotNull(message = WAJIB)
    @DecimalMin(value = "0.0", message = NEGATIF)
    @DecimalMax(value = "10000.0", message = "Nilai terlalu besar.")
    private Double kalsium;

    @NotNull(message = WAJIB)
    @DecimalMin(value = "0.0", message = NEGATIF)
    @DecimalMax(value = "1000.0", message = "Nilai terlalu besar.")
    private Double zatBesi;

    /**
     * @param bahan bahan yang diedit
     * @return form berisi data bahan
     */
    public static BahanForm dari(BahanMakanan bahan) {
        BahanForm form = new BahanForm();
        KandunganGizi g = bahan.getGiziPer100g();
        form.setNama(bahan.getNama());
        form.setProtein(g.getProtein());
        form.setKarbohidrat(g.getKarbohidrat());
        form.setLemak(g.getLemak());
        form.setVitaminA(g.getVitaminA());
        form.setVitaminC(g.getVitaminC());
        form.setKalsium(g.getKalsium());
        form.setZatBesi(g.getZatBesi());
        return form;
    }

    /**
     * Protein, karbohidrat, dan lemak per 100 g bahan tidak mungkin lebih dari 100 g bila dijumlah.
     *
     * @return true jika jumlah ketiganya tidak lebih dari 100 g (atau belum diisi lengkap)
     */
    @AssertTrue(message = "Jumlah protein, karbohidrat, dan lemak tidak boleh lebih dari 100 g.")
    public boolean isMakroWajar() {
        if (protein == null || karbohidrat == null || lemak == null) {
            return true;
        }
        return protein + karbohidrat + lemak <= 100.0 + 1e-9;
    }

    /**
     * @return kandungan gizi per 100 g sesuai isi form (semua kolom harus sudah valid)
     */
    public KandunganGizi keKandunganGizi() {
        return new KandunganGizi(protein, karbohidrat, lemak, vitaminA, vitaminC, kalsium, zatBesi);
    }

    /** @return nama bahan */
    public String getNama() {
        return nama;
    }

    /** @param nama nama bahan */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return protein (g) */
    public Double getProtein() {
        return protein;
    }

    /** @param protein protein (g) */
    public void setProtein(Double protein) {
        this.protein = protein;
    }

    /** @return karbohidrat (g) */
    public Double getKarbohidrat() {
        return karbohidrat;
    }

    /** @param karbohidrat karbohidrat (g) */
    public void setKarbohidrat(Double karbohidrat) {
        this.karbohidrat = karbohidrat;
    }

    /** @return lemak (g) */
    public Double getLemak() {
        return lemak;
    }

    /** @param lemak lemak (g) */
    public void setLemak(Double lemak) {
        this.lemak = lemak;
    }

    /** @return vitamin A (mcg) */
    public Double getVitaminA() {
        return vitaminA;
    }

    /** @param vitaminA vitamin A (mcg) */
    public void setVitaminA(Double vitaminA) {
        this.vitaminA = vitaminA;
    }

    /** @return vitamin C (mg) */
    public Double getVitaminC() {
        return vitaminC;
    }

    /** @param vitaminC vitamin C (mg) */
    public void setVitaminC(Double vitaminC) {
        this.vitaminC = vitaminC;
    }

    /** @return kalsium (mg) */
    public Double getKalsium() {
        return kalsium;
    }

    /** @param kalsium kalsium (mg) */
    public void setKalsium(Double kalsium) {
        this.kalsium = kalsium;
    }

    /** @return zat besi (mg) */
    public Double getZatBesi() {
        return zatBesi;
    }

    /** @param zatBesi zat besi (mg) */
    public void setZatBesi(Double zatBesi) {
        this.zatBesi = zatBesi;
    }
}
