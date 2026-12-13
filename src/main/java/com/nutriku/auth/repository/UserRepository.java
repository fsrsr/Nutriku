package com.nutriku.auth.repository;

import com.nutriku.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Akses data tabel users (orang tua dan admin).
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * @param email email huruf kecil
     * @return pengguna dengan email tersebut
     */
    Optional<User> findByEmail(String email);

    /**
     * @param email email huruf kecil
     * @return true jika email sudah terdaftar
     */
    boolean existsByEmail(String email);
}
