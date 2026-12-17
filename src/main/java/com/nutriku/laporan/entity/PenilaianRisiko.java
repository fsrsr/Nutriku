package com.nutriku.laporan.entity;

import com.nutriku.common.entity.BaseEntity;
import com.nutriku.pengukuran.entity.Pengukuran;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Hasil penilaian risiko stunting untuk satu pengukuran (komposisi: dimiliki Pengukuran).
 * Dibuat oleh implementasi {@link com.nutriku.laporan.service.PenghitungRisiko}.
 */
@Entity
@Table(name = "penilaian_risiko")
public class PenilaianRisiko extends BaseEntity {

    @OneToOne(optional = false)
    @JoinColumn(name = "pengukuran_id", nullable = false, unique = true)
    private Pengukuran pengukuran;

    @Column(name = "usia_bulan", nullable = false)
    private int usiaBulan;

    @Column(name = "z_tb_u", nullable = false)
    private double zTbU;

    @Column(name = "z_bb_u", nullable = false)
    private double zBbU;

    @Column(name = "z_bb_tb")
    private Double zBbTb;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusGizi status;

    @Column(length = 500)
    private String saran;

    /** Konstruktor kosong untuk JPA. */
    protected PenilaianRisiko() {
    }

    /**
     * @param pengukuran pengukuran yang dinilai
     * @param usiaBulan  usia anak saat diukur (bulan)
     * @param zTbU       Z-score tinggi badan menurut umur
     * @param zBbU       Z-score berat badan menurut umur
     * @param zBbTb      Z-score berat badan menurut tinggi, boleh null
     * @param status     status gizi
     * @param saran      saran tindak lanjut
     */
    public PenilaianRisiko(Pengukuran pengukuran, int usiaBulan, double zTbU, double zBbU, Double zBbTb,
                           StatusGizi status, String saran) {
        this.pengukuran = pengukuran;
        this.usiaBulan = usiaBulan;
        this.zTbU = zTbU;
        this.zBbU = zBbU;
        this.zBbTb = zBbTb;
        this.status = status;
        this.saran = saran;
    }

    /** @return pengukuran yang dinilai */
    public Pengukuran getPengukuran() {
        return pengukuran;
    }

    /** @return usia anak saat diukur (bulan) */
    public int getUsiaBulan() {
        return usiaBulan;
    }

    /** @return Z-score TB/U */
    public double getZTbU() {
        return zTbU;
    }

    /** @return Z-score BB/U */
    public double getZBbU() {
        return zBbU;
    }

    /** @return Z-score BB/TB, null jika tidak dihitung */
    public Double getZBbTb() {
        return zBbTb;
    }

    /** @return status gizi */
    public StatusGizi getStatus() {
        return status;
    }

    /** @return saran tindak lanjut */
    public String getSaran() {
        return saran;
    }
}
