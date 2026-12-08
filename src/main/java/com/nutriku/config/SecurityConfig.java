package com.nutriku.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Konfigurasi keamanan SEMENTARA (Tahap 0).
 * Halaman publik dan aset statis bebas diakses, sisanya wajib login.
 * Form login, peran, dan remember-me dilengkapi di Tahap 1.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** URL yang boleh diakses tanpa login. */
    private static final String[] URL_PUBLIK = {
            "/", "/css/**", "/js/**", "/img/**", "/favicon.ico", "/error", "/error/**"
    };

    /**
     * Rantai filter keamanan aplikasi.
     *
     * @param http builder keamanan HTTP
     * @return filter chain
     * @throws Exception jika konfigurasi gagal
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(URL_PUBLIK).permitAll()
                        .anyRequest().authenticated())
                .formLogin(Customizer.withDefaults())
                .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }
}
