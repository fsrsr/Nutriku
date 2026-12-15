package com.nutriku.jadwal.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Mengaktifkan Spring Scheduler untuk pemrosesan pengingat jatuh tempo pada profil non-test.
 * Pada profil {@code test}, method pemrosesan dipanggil langsung secara deterministik agar test
 * tidak dipengaruhi eksekusi latar belakang.
 */
@Configuration
@EnableScheduling
@Profile("!test")
@ConditionalOnProperty(name = "nutriku.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class JadwalSchedulingConfig {
}
