package com.nutriku.config;

import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Mengisi data awal untuk profil dev jika tabel users masih kosong.
 * Semua akun memakai kata sandi "nutriku123".
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "nutriku.seed", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataSeeder.class);
    private static final String KATA_SANDI_DEMO = "nutriku123";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * @param userRepository  repository pengguna
     * @param passwordEncoder encoder BCrypt
     */
    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Membuat 1 admin dan 5 orang tua jika tabel users kosong.
     *
     * @param args argumen aplikasi (tidak dipakai)
     */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }
        String hash = passwordEncoder.encode(KATA_SANDI_DEMO);
        userRepository.saveAll(List.of(
                new Admin("Kader Margasari", "kader.margasari@nutriku.id", hash, "081200000001",
                        "Kelurahan Margasari"),
                new OrangTua("Siti Rahma", "siti.rahma@nutriku.id", hash, "081234567801",
                        StatusPengguna.KEDUANYA, "Jl. Saturnus, RW 05 Margasari", "05"),
                new OrangTua("Ibu Rina", "ibu.rina@nutriku.id", hash, "081234567802",
                        StatusPengguna.ORANG_TUA_BALITA, "RW 05 Margasari", "05"),
                new OrangTua("Ibu Dewi", "ibu.dewi@nutriku.id", hash, "081234567803",
                        StatusPengguna.ORANG_TUA_BALITA, "RW 07 Margasari", "07"),
                new OrangTua("Ibu Lilis", "ibu.lilis@nutriku.id", hash, "081234567804",
                        StatusPengguna.KEDUANYA, "RW 03 Margasari", "03"),
                new OrangTua("Ibu Maya", "ibu.maya@nutriku.id", hash, "081234567805",
                        StatusPengguna.ORANG_TUA_BALITA, "RW 02 Margasari", "02")));
        LOG.info("DataSeeder: 1 admin dan 5 orang tua dibuat (kata sandi {}).", KATA_SANDI_DEMO);
    }
}
