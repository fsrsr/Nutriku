package com.nutriku.auth.repository;

import com.nutriku.auth.entity.OtpVerifikasi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Akses data kode OTP registrasi.
 */
public interface OtpVerifikasiRepository extends JpaRepository<OtpVerifikasi, Long> {

    /**
     * @param email email tujuan OTP
     * @return OTP terbaru untuk email tersebut
     */
    Optional<OtpVerifikasi> findFirstByEmailOrderByIdDesc(String email);

    /**
     * Menghapus semua OTP lama milik email.
     *
     * @param email email tujuan OTP
     */
    void deleteByEmail(String email);
}
