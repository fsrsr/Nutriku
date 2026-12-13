package com.nutriku.auth.service;

import com.nutriku.auth.entity.User;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.common.exception.DataTidakDitemukanException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Layanan baca data pengguna yang sedang login.
 */
@Service
@Transactional(readOnly = true)
public class PenggunaService {

    private final UserRepository userRepository;

    /**
     * @param userRepository repository pengguna
     */
    public PenggunaService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * @param email email login (nama principal Spring Security)
     * @return pengguna dengan email tersebut
     * @throws DataTidakDitemukanException jika tidak ada
     */
    public User cariDenganEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new DataTidakDitemukanException("Pengguna tidak ditemukan."));
    }

    /**
     * @param email email login
     * @return halaman awal sesuai peran, atau "/" jika pengguna tidak ditemukan
     */
    public String halamanAwal(String email) {
        return userRepository.findByEmail(email).map(User::getHalamanAwal).orElse("/");
    }
}
