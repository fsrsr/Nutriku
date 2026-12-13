package com.nutriku.auth.security;

import com.nutriku.auth.entity.Role;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Provider login email dan kata sandi yang juga memastikan peran yang dipilih di form
 * sama dengan peran akun. Kata sandi dicek lebih dulu, jadi peran akun tidak bocor ke orang lain.
 */
public class PenyediaAutentikasiPeran extends DaoAuthenticationProvider {

    /**
     * @param userDetailsService pemuat akun dari database
     * @param passwordEncoder    encoder BCrypt
     */
    public PenyediaAutentikasiPeran(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        super(userDetailsService);
        setPasswordEncoder(passwordEncoder);
    }

    /**
     * Mengecek kata sandi, lalu peran yang dipilih.
     *
     * @throws PeranTidakCocokException jika peran dipilih tidak sama dengan peran akun
     */
    @Override
    protected void additionalAuthenticationChecks(UserDetails userDetails,
                                                  UsernamePasswordAuthenticationToken authentication) {
        super.additionalAuthenticationChecks(userDetails, authentication);
        if (authentication.getDetails() instanceof DetailLogin detail && detail.getPeran() != null) {
            Role dipilih = Role.dariTeks(detail.getPeran());
            boolean cocok = dipilih != null && userDetails.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals(dipilih.getAuthority()));
            if (!cocok) {
                throw new PeranTidakCocokException("Peran login tidak cocok untuk " + userDetails.getUsername());
            }
        }
    }
}
