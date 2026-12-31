package com.nutriku.config;

import com.nutriku.auth.security.DetailLogin;
import com.nutriku.auth.security.PenyediaAutentikasiPeran;
import com.nutriku.auth.security.PeranTidakCocokException;
import com.nutriku.auth.service.PenggunaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

/**
 * Konfigurasi keamanan: form login di /login dengan pilihan peran, remember-me,
 * akses per peran (/app/** orang tua, /admin/** admin), dan logout ke landing.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** URL yang boleh diakses tanpa login. */
    private static final String[] URL_PUBLIK = {
            "/", "/login", "/register", "/register/**",
            "/css/**", "/js/**", "/img/**", "/favicon.ico", "/error", "/error/**"
    };

    /** Lama cookie "Ingat saya": 14 hari. */
    private static final int DETIK_INGAT_SAYA = 14 * 24 * 60 * 60;

    /**
     * @return encoder BCrypt untuk kata sandi dan kode OTP
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Provider login yang memeriksa kata sandi dan peran yang dipilih.
     *
     * @param userDetailsService pemuat akun
     * @param passwordEncoder    encoder BCrypt
     * @return provider autentikasi
     */
    @Bean
    public PenyediaAutentikasiPeran penyediaAutentikasiPeran(UserDetailsService userDetailsService,
                                                             PasswordEncoder passwordEncoder) {
        return new PenyediaAutentikasiPeran(userDetailsService, passwordEncoder);
    }

    /**
     * Rantai filter keamanan aplikasi.
     *
     * @param http               builder keamanan HTTP
     * @param userDetailsService pemuat akun untuk remember-me
     * @param penggunaService    pencari halaman awal setelah login
     * @param kunciIngatSaya     kunci tanda tangan cookie remember-me (env NUTRIKU_REMEMBER_KEY)
     * @return filter chain
     * @throws Exception jika konfigurasi gagal
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   UserDetailsService userDetailsService,
                                                   PenggunaService penggunaService,
                                                   @Value("${nutriku.remember-me-key:}") String kunciIngatSaya)
            throws Exception {
        // Tanpa kunci dari env, kunci acak dipakai: cookie "Ingat saya" tidak berlaku lagi setelah restart.
        String kunci = kunciIngatSaya.isBlank() ? UUID.randomUUID().toString() : kunciIngatSaya;
        http
                
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(URL_PUBLIK).permitAll()
                    .requestMatchers("/app/forum/**").hasAnyRole("ORANG_TUA", "ADMIN")
                    .requestMatchers("/app/**").hasRole("ORANG_TUA")
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .requestMatchers("/api/nutrisi/**").hasRole("ORANG_TUA")
                    .anyRequest().authenticated())

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("kataSandi")
                        .authenticationDetailsSource(DetailLogin::new)
                        .successHandler(suksesLogin(penggunaService))
                        .failureHandler(gagalLogin())
                        .permitAll())
                .rememberMe(remember -> remember
                        .key(kunci)
                        .rememberMeParameter("ingatSaya")
                        .tokenValiditySeconds(DETIK_INGAT_SAYA)
                        .userDetailsService(userDetailsService))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?keluar")
                        .deleteCookies("JSESSIONID", "remember-me")
                        .permitAll());
        return http.build();
    }

    /** Setelah login berhasil, arahkan ke User.getHalamanAwal(). */
    private AuthenticationSuccessHandler suksesLogin(PenggunaService penggunaService) {
        return (request, response, authentication) -> response.sendRedirect(
                request.getContextPath() + penggunaService.halamanAwal(authentication.getName()));
    }

    /** Setelah login gagal, kembali ke /login dengan kode error yang sesuai. */
    private AuthenticationFailureHandler gagalLogin() {
        return (request, response, exception) -> {
            UriComponentsBuilder url = UriComponentsBuilder.fromPath(request.getContextPath() + "/login");
            if (exception instanceof PeranTidakCocokException) {
                url.queryParam("error", "peran").queryParam("peran", request.getParameter("peran"));
            } else if (exception instanceof DisabledException) {
                url.queryParam("error", "nonaktif");
            } else {
                url.queryParam("error", "");
            }
            response.sendRedirect(url.encode().build().toUriString());
        };
    }
}
