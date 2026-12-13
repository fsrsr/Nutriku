package com.nutriku.auth.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

/**
 * Kode OTP registrasi. Kode disimpan dalam bentuk hash BCrypt, berlaku sampai waktu kedaluwarsa,
 * dan terkunci setelah {@value #MAKS_PERCOBAAN} kali percobaan.
 */
@Entity
@Table(name = "otp_verifikasi", indexes = @Index(name = "idx_otp_email", columnList = "email"))
public class OtpVerifikasi extends BaseEntity {

    /** Batas percobaan memasukkan kode. */
    public static final int MAKS_PERCOBAAN = 5;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(name = "kode_hash", nullable = false, length = 100)
    private String kodeHash;

    @Column(nullable = false)
    private LocalDateTime kedaluwarsa;

    @Column(nullable = false)
    private int percobaan;

    @Column(nullable = false)
    private boolean terpakai;

    /** Konstruktor kosong untuk JPA. */
    protected OtpVerifikasi() {
    }

    /**
     * @param email       email tujuan OTP
     * @param kodeHash    hash BCrypt dari kode 6 digit
     * @param kedaluwarsa batas waktu kode berlaku
     */
    public OtpVerifikasi(String email, String kodeHash, LocalDateTime kedaluwarsa) {
        this.email = email;
        this.kodeHash = kodeHash;
        this.kedaluwarsa = kedaluwarsa;
    }

    /**
     * @param sekarang waktu saat ini
     * @return true jika waktu sekarang sudah mencapai atau melewati batas kedaluwarsa
     */
    public boolean isKedaluwarsa(LocalDateTime sekarang) {
        return !sekarang.isBefore(kedaluwarsa);
    }

    /**
     * Mencocokkan kode dan menambah jumlah percobaan. Kode yang terkunci selalu dianggap tidak cocok.
     *
     * @param kode    kode yang diketik pengguna
     * @param encoder encoder BCrypt
     * @return true jika kode cocok
     */
    public boolean cocok(String kode, PasswordEncoder encoder) {
        if (isTerkunci()) {
            return false;
        }
        percobaan++;
        return kode != null && encoder.matches(kode, kodeHash);
    }

    /**
     * @return true jika percobaan sudah mencapai batas
     */
    public boolean isTerkunci() {
        return percobaan >= MAKS_PERCOBAAN;
    }

    /**
     * @return sisa kesempatan memasukkan kode
     */
    public int getSisaPercobaan() {
        return Math.max(0, MAKS_PERCOBAAN - percobaan);
    }

    /** Menandai kode sudah dipakai sehingga tidak bisa dipakai lagi. */
    public void tandaiTerpakai() {
        this.terpakai = true;
    }

    /** @return true jika kode sudah dipakai */
    public boolean isTerpakai() {
        return terpakai;
    }

    /** @return email tujuan */
    public String getEmail() {
        return email;
    }

    /** @return batas waktu berlaku */
    public LocalDateTime getKedaluwarsa() {
        return kedaluwarsa;
    }

    /** @return jumlah percobaan yang sudah dilakukan */
    public int getPercobaan() {
        return percobaan;
    }
}
