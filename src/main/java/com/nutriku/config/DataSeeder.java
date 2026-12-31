package com.nutriku.config;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.anak.repository.AnakRepository;
import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.jadwal.entity.JadwalImunisasi;
import com.nutriku.jadwal.entity.JadwalPosyandu;
import com.nutriku.jadwal.entity.KategoriReminder;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.entity.ReminderBerulang;
import com.nutriku.jadwal.repository.JadwalRepository;
import com.nutriku.jadwal.repository.ReminderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Mengisi data awal untuk profil dev: akun (jika tabel users kosong),
 * anak (jika tabel anak kosong), dan jadwal contoh (jika tabel jadwal dan reminder kosong).
 * Semua akun memakai kata sandi "nutriku123".
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "nutriku.seed", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataSeeder.class);
    private static final String KATA_SANDI_DEMO = "nutriku123";

    private final UserRepository userRepository;
    private final AnakRepository anakRepository;
    private final JadwalRepository jadwalRepository;
    private final ReminderRepository reminderRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * @param userRepository     repository pengguna
     * @param anakRepository     repository anak
     * @param jadwalRepository   repository jadwal
     * @param reminderRepository repository pengingat
     * @param passwordEncoder    encoder BCrypt
     */
    public DataSeeder(UserRepository userRepository, AnakRepository anakRepository,
                      JadwalRepository jadwalRepository, ReminderRepository reminderRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.anakRepository = anakRepository;
        this.jadwalRepository = jadwalRepository;
        this.reminderRepository = reminderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Membuat akun demo, data anak contoh, dan 4 jadwal/pengingat contoh jika tabelnya masih kosong.
     *
     * @param args argumen aplikasi (tidak dipakai)
     */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() == 0) {
            buatAkun();
        }
        if (anakRepository.count() == 0) {
            buatAnak();
        }
        if (jadwalRepository.count() == 0 && reminderRepository.count() == 0) {
            buatJadwalDanReminder();
        }
    }

    private void buatAkun() {
        String hash = passwordEncoder.encode(KATA_SANDI_DEMO);
        OrangTua siti = new OrangTua("Siti Rahma", "siti.rahma@nutriku.id", hash, "081234567801",
                StatusPengguna.KEDUANYA, "Jl. Saturnus, RW 05 Margasari", "05");
        siti.setBeratBadanIbu(55.0);
        OrangTua lilis = new OrangTua("Ibu Lilis", "ibu.lilis@nutriku.id", hash, "081234567804",
                StatusPengguna.KEDUANYA, "RW 03 Margasari", "03");
        lilis.setBeratBadanIbu(52.0);
        userRepository.saveAll(List.of(
                new Admin("Kader Margasari", "kader.margasari@nutriku.id", hash, "081200000001",
                        "Kelurahan Margasari"),
                siti,
                new OrangTua("Ibu Rina", "ibu.rina@nutriku.id", hash, "081234567802",
                        StatusPengguna.ORANG_TUA_BALITA, "RW 05 Margasari", "05"),
                new OrangTua("Ibu Dewi", "ibu.dewi@nutriku.id", hash, "081234567803",
                        StatusPengguna.ORANG_TUA_BALITA, "RW 07 Margasari", "07"),
                lilis,
                new OrangTua("Ibu Maya", "ibu.maya@nutriku.id", hash, "081234567805",
                        StatusPengguna.ORANG_TUA_BALITA, "RW 02 Margasari", "02")));
        LOG.info("DataSeeder: 1 admin dan 5 orang tua dibuat (kata sandi {}).", KATA_SANDI_DEMO);
    }

    /** Tanggal lahir mengikuti usia di prototype (acuan 29 Nov 2026). */
    private void buatAnak() {
        tambahAnak("siti.rahma@nutriku.id", "Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);
        tambahAnak("siti.rahma@nutriku.id", "Bima", LocalDate.of(2023, 5, 10), JenisKelamin.LAKI_LAKI);
        tambahAnak("ibu.lilis@nutriku.id", "Nadia Putri", LocalDate.of(2025, 5, 12), JenisKelamin.PEREMPUAN);
        tambahAnak("ibu.dewi@nutriku.id", "Fajar Pratama", LocalDate.of(2025, 1, 8), JenisKelamin.LAKI_LAKI);
        tambahAnak("ibu.rina@nutriku.id", "Zahra Aulia", LocalDate.of(2025, 8, 5), JenisKelamin.PEREMPUAN);
        tambahAnak("ibu.maya@nutriku.id", "Rafa Alfarizi", LocalDate.of(2024, 7, 20), JenisKelamin.LAKI_LAKI);
        LOG.info("DataSeeder: data anak contoh dibuat.");
    }

    private void tambahAnak(String email, String nama, LocalDate lahir, JenisKelamin jk) {
        userRepository.findByEmail(email)
                .filter(OrangTua.class::isInstance)
                .map(OrangTua.class::cast)
                .ifPresent(ortu -> {
                    Anak anak = new Anak(nama, lahir, jk);
                    ortu.tambahAnak(anak);
                    anakRepository.save(anak);
                });
    }

    /** 4 jadwal dan pengingat contoh mengikuti state.schedules di prototype. */
    private void buatJadwalDanReminder() {
        OrangTua siti = userRepository.findByEmail("siti.rahma@nutriku.id")
                .filter(OrangTua.class::isInstance)
                .map(OrangTua.class::cast)
                .orElse(null);
        if (siti == null) {
            return;
        }
        List<Anak> anakSiti = anakRepository.findByOrangTuaEmailOrderByIdAsc("siti.rahma@nutriku.id");
        if (anakSiti.isEmpty()) {
            return;
        }
        Anak aisyah = anakSiti.get(0);
        Anak bima = anakSiti.size() > 1 ? anakSiti.get(1) : aisyah;

        jadwalRepository.saveAll(List.of(
                new JadwalPosyandu(aisyah, "Kunjungan Posyandu RW 05",
                        LocalDate.of(2026, 11, 30), LocalTime.of(8, 30),
                        "Posyandu Melati RW 05", "Penimbangan rutin dan vitamin A"),
                new JadwalImunisasi(aisyah, "Imunisasi Campak Lanjutan",
                        LocalDate.of(2026, 12, 5), LocalTime.of(9, 0),
                        "Puskesmas Margasari", "Bawa buku KIA", "Campak", 2)));
        reminderRepository.saveAll(List.of(
                new ReminderBerulang(siti, bima, "Pengukuran Tinggi Bulanan",
                        KategoriReminder.PENGUKURAN, LocalDate.of(2026, 12, 15),
                        LocalTime.of(10, 0), Pengulangan.BULANAN),
                new ReminderBerulang(siti, aisyah, "Jadwal Makan Siang Tinggi Protein",
                        KategoriReminder.MAKAN, LocalDate.of(2026, 11, 29),
                        LocalTime.of(12, 0), Pengulangan.HARIAN)));
        LOG.info("DataSeeder: 4 jadwal dan pengingat contoh dibuat.");
    }
}
