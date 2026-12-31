package com.nutriku.laporan.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Form "Jadwalkan Kunjungan" di modal detail pantau.
 */
public class KunjunganForm {

    @NotNull(message = "Tanggal kunjungan wajib diisi.")
    @FutureOrPresent(message = "Tanggal kunjungan tidak boleh di masa lalu.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tanggalRencana;

    @Size(max = 200, message = "Catatan maksimal 200 karakter.")
    private String catatan;

    /** @return tanggal rencana kunjungan */
    public LocalDate getTanggalRencana() {
        return tanggalRencana;
    }

    /** @param tanggalRencana tanggal rencana kunjungan */
    public void setTanggalRencana(LocalDate tanggalRencana) {
        this.tanggalRencana = tanggalRencana;
    }

    /** @return catatan kunjungan */
    public String getCatatan() {
        return catatan;
    }

    /** @param catatan catatan kunjungan */
    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}
