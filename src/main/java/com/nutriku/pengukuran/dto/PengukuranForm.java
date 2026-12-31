
package com.nutriku.pengukuran.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Menampung dan memvalidasi data formulir catatan pengukuran anak.
 */
public class PengukuranForm {

    @NotNull(message = "Silakan pilih anak terlebih dahulu.")
    private Long anakId;

    @NotNull(message = "Tanggal pengukuran wajib diisi.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tanggalUkur;

    @NotNull(message = "Berat badan wajib diisi.")
    @DecimalMin(value = "2.0", message = "Berat badan minimal 2 kg.")
    @DecimalMax(value = "40.0", message = "Berat badan maksimal 40 kg.")
    private BigDecimal beratBadan;

    @NotNull(message = "Tinggi badan wajib diisi.")
    @DecimalMin(value = "40.0", message = "Tinggi badan minimal 40 cm.")
    @DecimalMax(value = "130.0", message = "Tinggi badan maksimal 130 cm.")
    private BigDecimal tinggiBadan;

    private String catatan;

    /** Mengambil ID anak yang dipilih. */
    public Long getAnakId() {
        return anakId;
    }

    /** Mengatur ID anak yang dipilih. */
    public void setAnakId(Long anakId) {
        this.anakId = anakId;
    }

    /** Mengambil tanggal pengukuran. */
    public LocalDate getTanggalUkur() {
        return tanggalUkur;
    }

    /** Mengatur tanggal pengukuran. */
    public void setTanggalUkur(LocalDate tanggalUkur) {
        this.tanggalUkur = tanggalUkur;
    }

    /** Mengambil berat badan anak dalam kilogram. */
    public BigDecimal getBeratBadan() {
        return beratBadan;
    }

    /** Mengatur berat badan anak dalam kilogram. */
    public void setBeratBadan(BigDecimal beratBadan) {
        this.beratBadan = beratBadan;
    }

    /** Mengambil tinggi badan anak dalam sentimeter. */
    public BigDecimal getTinggiBadan() {
        return tinggiBadan;
    }

    /** Mengatur tinggi badan anak dalam sentimeter. */
    public void setTinggiBadan(BigDecimal tinggiBadan) {
        this.tinggiBadan = tinggiBadan;
    }

    /** Mengambil catatan tambahan pengukuran. */
    public String getCatatan() {
        return catatan;
    }

    /** Mengatur catatan tambahan pengukuran. */
    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}
