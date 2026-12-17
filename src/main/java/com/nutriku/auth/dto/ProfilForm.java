package com.nutriku.auth.dto;

import com.nutriku.auth.entity.StatusPengguna;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form registrasi langkah 2: profil orang tua.
 */
public class ProfilForm {

    @NotNull(message = "Status pengguna wajib dipilih.")
    private StatusPengguna statusPengguna = StatusPengguna.KEDUANYA;

    @NotBlank(message = "Nomor HP wajib diisi.")
    @Pattern(regexp = "^(\\+62|0)8[0-9]{7,12}$", message = "Nomor HP tidak valid, contoh 081234567890.")
    private String noHp;

    @NotBlank(message = "Alamat / RW wajib diisi.")
    @Size(max = 200, message = "Alamat maksimal 200 karakter.")
    private String alamat;

    /** @return status pengguna */
    public StatusPengguna getStatusPengguna() {
        return statusPengguna;
    }

    /** @param statusPengguna status pengguna */
    public void setStatusPengguna(StatusPengguna statusPengguna) {
        this.statusPengguna = statusPengguna;
    }

    /** @return nomor HP */
    public String getNoHp() {
        return noHp;
    }

    /** @param noHp nomor HP */
    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    /** @return alamat */
    public String getAlamat() {
        return alamat;
    }

    /** @param alamat alamat */
    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}
