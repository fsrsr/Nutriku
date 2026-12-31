package com.nutriku.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form permintaan ganti email. Kode OTP dikirim ke email baru setelah kata sandi dicek.
 */
public class GantiEmailForm {

    @NotBlank(message = "Email baru wajib diisi.")
    @Email(message = "Format email tidak valid.")
    @Size(max = 120, message = "Email maksimal 120 karakter.")
    private String emailBaru;

    @NotBlank(message = "Kata sandi saat ini wajib diisi.")
    private String sandiSaatIni;

    /** @return email baru */
    public String getEmailBaru() {
        return emailBaru;
    }

    /** @param emailBaru email baru */
    public void setEmailBaru(String emailBaru) {
        this.emailBaru = emailBaru;
    }

    /** @return kata sandi saat ini */
    public String getSandiSaatIni() {
        return sandiSaatIni;
    }

    /** @param sandiSaatIni kata sandi saat ini */
    public void setSandiSaatIni(String sandiSaatIni) {
        this.sandiSaatIni = sandiSaatIni;
    }
}
