package com.nutriku.pengukuran.entity;

import com.nutriku.anak.entity.Anak;
import com.nutriku.common.entity.BaseEntity;
import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.laporan.service.PenghitungRisiko;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Catatan pengukuran berat dan tinggi badan anak.
 * KERANGKA MINIMAL dari kerangka bersama: getUsiaBulanSaatUkur() dan nilai(PenghitungRisiko)
 * dilengkapi di Tahap 3. Relasi ke Anak ditambahkan di Tahap 2.
 */
@Entity
@Table(name = "pengukuran")
public class Pengukuran extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "anak_id", nullable = false)
    private Anak anak;

    @Column(name = "tanggal_ukur", nullable = false)
    private LocalDate tanggalUkur;

    @Column(name = "berat_badan", nullable = false)
    private double beratBadan;

    @Column(name = "tinggi_badan", nullable = false)
    private double tinggiBadan;

    @Column(length = 200)
    private String catatan;

    @OneToOne(mappedBy = "pengukuran", cascade = CascadeType.ALL, orphanRemoval = true)
    private PenilaianRisiko penilaian;

    /** Konstruktor kosong untuk JPA. */
    protected Pengukuran() {
    }

    /**
     * @param tanggalUkur tanggal pengukuran
     * @param beratBadan  berat badan (kg)
     * @param tinggiBadan tinggi badan (cm)
     * @param catatan     catatan tambahan, boleh null
     */
    public Pengukuran(LocalDate tanggalUkur, double beratBadan, double tinggiBadan, String catatan) {
        this.tanggalUkur = tanggalUkur;
        this.beratBadan = beratBadan;
        this.tinggiBadan = tinggiBadan;
        this.catatan = catatan;
    }

    /** @return anak yang diukur */
    public Anak getAnak() {
        return anak;
    }

    /**
     * Dipanggil oleh {@link Anak#tambahPengukuran(Pengukuran)}, jangan dipanggil langsung.
     *
     * @param anak anak yang diukur
     */
    public void setAnak(Anak anak) {
        this.anak = anak;
    }

    /** @return tanggal pengukuran */
    public LocalDate getTanggalUkur() {
        return tanggalUkur;
    }

    /** @return berat badan (kg) */
    public double getBeratBadan() {
        return beratBadan;
    }

    /** @return tinggi badan (cm) */
    public double getTinggiBadan() {
        return tinggiBadan;
    }

    /** @return catatan tambahan */
    public String getCatatan() {
        return catatan;
    }

    /** @return penilaian risiko, null jika belum dinilai */
    public PenilaianRisiko getPenilaian() {
        return penilaian;
    }

    /** @param penilaian penilaian risiko untuk pengukuran ini */
    public void setPenilaian(PenilaianRisiko penilaian) {
        this.penilaian = penilaian;
    }
    
    /**
     * Menghitung usia anak dalam bulan saat pengukuran dilakukan.
     *
     * @return usia anak dalam bulan
     */
    
    public int getUsiaBulanSaatUkur() {
        return anak.hitungUsiaBulan(tanggalUkur);
    }
    
    /**
     * Melakukan penilaian risiko berdasarkan data pengukuran.
     *
     * @param penghitungRisiko layanan penghitung risiko
     */
    public void nilai(PenghitungRisiko penghitungRisiko) {
        this.penilaian = penghitungRisiko.hitung(this);
    }
}
