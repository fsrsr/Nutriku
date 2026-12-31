package com.nutriku.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form ganti kata sandi di halaman profil.
 */
public class GantiSandiForm {

    @NotBlank(message = "Kata sandi saat ini wajib diisi.")
    private String sandiSaatIni;

    @NotBlank(message = "Kata sandi baru wajib diisi.")
    @Size(min = 6, max = 72, message = "Kata sandi baru minimal 6 karakter.")
    private String sandiBaru;

    @NotBlank(message = "Ulangi kata sandi baru.")
    private String ulangiSandiBaru;

    /** @return kata sandi saat ini */
    public String getSandiSaatIni() {
        return sandiSaatIni;
    }

    /** @param sandiSaatIni kata sandi saat ini */
    public void setSandiSaatIni(String sandiSaatIni) {
        this.sandiSaatIni = sandiSaatIni;
    }

    /** @return kata sandi baru */
    public String getSandiBaru() {
        return sandiBaru;
    }

    /** @param sandiBaru kata sandi baru */
    public void setSandiBaru(String sandiBaru) {
        this.sandiBaru = sandiBaru;
    }

    /** @return ulangan kata sandi baru */
    public String getUlangiSandiBaru() {
        return ulangiSandiBaru;
    }

    /** @param ulangiSandiBaru ulangan kata sandi baru */
    public void setUlangiSandiBaru(String ulangiSandiBaru) {
        this.ulangiSandiBaru = ulangiSandiBaru;
    }
}
