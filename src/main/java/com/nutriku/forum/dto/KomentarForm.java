package com.nutriku.forum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form tulis komentar.
 */
public class KomentarForm {

    @NotBlank(message = "Komentar wajib diisi.")
    @Size(max = 1000, message = "Komentar maksimal 1000 karakter.")
    private String isi;

    /** @return isi komentar */
    public String getIsi() {
        return isi;
    }

    /** @param isi isi komentar; baris baru disamakan agar hitungan karakter sama dengan di browser */
    public void setIsi(String isi) {
        this.isi = isi == null ? null : isi.replace("\r\n", "\n");
    }
}
