package com.nutriku.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Menyediakan bean {@link Clock} zona Asia/Jakarta.
 * Service memakai Clock ini untuk "hari ini" supaya mudah diganti saat test.
 */
@Configuration
public class WaktuConfig {

    /** Zona waktu aplikasi. */
    public static final ZoneId ZONA_JAKARTA = ZoneId.of("Asia/Jakarta");

    /**
     * Jam sistem dengan zona Asia/Jakarta.
     *
     * @return clock aplikasi
     */
    @Bean
    public Clock clock() {
        return Clock.system(ZONA_JAKARTA);
    }
}
