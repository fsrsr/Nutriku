package com.nutriku.auth.service;

import com.nutriku.auth.entity.User;
import com.nutriku.auth.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Memuat akun dari tabel users untuk Spring Security. Username = email.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * @param userRepository repository pengguna
     */
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * @param email email login
     * @return akun dengan authority ROLE_ORANG_TUA atau ROLE_ADMIN
     * @throws UsernameNotFoundException jika email tidak terdaftar
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        String emailBersih = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(emailBersih)
                .orElseThrow(() -> new UsernameNotFoundException("Email tidak terdaftar"));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(user.getRole().getAuthority())
                .disabled(!user.isAktif())
                .build();
    }
}
