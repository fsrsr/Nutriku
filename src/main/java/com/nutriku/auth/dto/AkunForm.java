package com.nutriku.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form registrasi langkah 1: data akun.
 */
public class AkunForm {

    @NotBlank(message = "Nama lengkap wajib diisi.")
    @Size(max = 100, message = "Nama maksimal 100 karakter.")
    private String nama;

    @NotBlank(message = "Email wajib diisi.")
    @Email(message = "Format email tidak valid.")
    @Size(max = 120, message = "Email maksimal 120 karakter.")
    private String email;

    @NotBlank(message = "Kata sandi wajib diisi.")
    @Size(min = 6, max = 72, message = "Kata sandi minimal 6 karakter.")
    private String kataSandi;

    @NotBlank(message = "Konfirmasi kata sandi wajib diisi.")
    private String konfirmasiKataSandi;

    /** @return nama lengkap */
    public String getNama() {
        return nama;
    }

    /** @param nama nama lengkap */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return email */
    public String getEmail() {
        return email;
    }

    /** @param email email */
    public void setEmail(String email) {
        this.email = email;
    }

    /** @return kata sandi */
    public String getKataSandi() {
        return kataSandi;
    }

    /** @param kataSandi kata sandi */
    public void setKataSandi(String kataSandi) {
        this.kataSandi = kataSandi;
    }

    /** @return konfirmasi kata sandi */
    public String getKonfirmasiKataSandi() {
        return konfirmasiKataSandi;
    }

    /** @param konfirmasiKataSandi konfirmasi kata sandi */
    public void setKonfirmasiKataSandi(String konfirmasiKataSandi) {
        this.konfirmasiKataSandi = konfirmasiKataSandi;
    }
}
