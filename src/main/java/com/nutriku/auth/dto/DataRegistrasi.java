package com.nutriku.auth.dto;

import com.nutriku.auth.entity.StatusPengguna;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Data registrasi langkah 1 dan 2 yang disimpan sementara di session sampai OTP benar.
 * Kata sandi disimpan dalam bentuk hash, bukan teks biasa.
 */
public class DataRegistrasi implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String nama;
    private final String email;
    private final String passwordHash;
    private StatusPengguna statusPengguna;
    private String noHp;
    private String alamat;
    private LocalDateTime otpTerkirimPada;

    /**
     * @param nama         nama lengkap
     * @param email        email huruf kecil
     * @param passwordHash hash BCrypt kata sandi
     */
    public DataRegistrasi(String nama, String email, String passwordHash) {
        this.nama = nama;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    /**
     * Mengisi data langkah 2.
     *
     * @param statusPengguna status pengguna
     * @param noHp           nomor HP
     * @param alamat         alamat / RW
     */
    public void isiProfil(StatusPengguna statusPengguna, String noHp, String alamat) {
        this.statusPengguna = statusPengguna;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    /**
     * @return true jika langkah 2 sudah diisi
     */
    public boolean isProfilLengkap() {
        return statusPengguna != null && noHp != null && alamat != null;
    }

    /** @return nama lengkap */
    public String getNama() {
        return nama;
    }

    /** @return email */
    public String getEmail() {
        return email;
    }

    /** @return hash kata sandi */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** @return status pengguna */
    public StatusPengguna getStatusPengguna() {
        return statusPengguna;
    }

    /** @return nomor HP */
    public String getNoHp() {
        return noHp;
    }

    /** @return alamat */
    public String getAlamat() {
        return alamat;
    }

    /** @return waktu OTP terakhir dikirim, null jika belum */
    public LocalDateTime getOtpTerkirimPada() {
        return otpTerkirimPada;
    }

    /** @param otpTerkirimPada waktu OTP terakhir dikirim */
    public void setOtpTerkirimPada(LocalDateTime otpTerkirimPada) {
        this.otpTerkirimPada = otpTerkirimPada;
    }
}
