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
import com.nutriku.laporan.service.PenghitungRisiko;
import com.nutriku.pengukuran.entity.Pengukuran;
import com.nutriku.pengukuran.repository.PengukuranRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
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
 * Mengisi data awal untuk profil dev: akun (jika tabel users kosong), anak (jika tabel anak kosong),
 * jadwal contoh (jika tabel jadwal dan reminder kosong), dan riwayat pengukuran contoh.
 * Semua akun memakai kata sandi "nutriku123".
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "nutriku.seed", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataSeeder.class);
    private static final String KATA_SANDI_DEMO = "nutriku123";
    private static final String SITI = "siti.rahma@nutriku.id";

    private final UserRepository userRepository;
    private final AnakRepository anakRepository;
    private final JadwalRepository jadwalRepository;
    private final ReminderRepository reminderRepository;
    private final PengukuranRepository pengukuranRepository;
    private final ObjectProvider<PenghitungRisiko> penghitungRisikoProvider;
    private final PasswordEncoder passwordEncoder;

    /**
     * @param userRepository           repository pengguna
     * @param anakRepository           repository anak
     * @param jadwalRepository         repository jadwal
     * @param reminderRepository       repository pengingat
     * @param pengukuranRepository     repository pengukuran
     * @param penghitungRisikoProvider penghitung risiko yang aktif
     * @param passwordEncoder          encoder BCrypt
     */
    public DataSeeder(UserRepository userRepository, AnakRepository anakRepository,
                      JadwalRepository jadwalRepository, ReminderRepository reminderRepository,
                      PengukuranRepository pengukuranRepository,
                      ObjectProvider<PenghitungRisiko> penghitungRisikoProvider,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.anakRepository = anakRepository;
        this.jadwalRepository = jadwalRepository;
        this.reminderRepository = reminderRepository;
        this.pengukuranRepository = pengukuranRepository;
        this.penghitungRisikoProvider = penghitungRisikoProvider;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Membuat akun demo, data anak contoh, dan 4 jadwal/pengingat contoh jika tabelnya masih kosong,
     * lalu melengkapi riwayat pengukuran contoh (dicek per anak dan tanggal agar tidak berulang).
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
        buatRiwayatPengukuran();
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

    /** Tanggal lahir dipilih agar Z-score WHO asli mendekati contoh di prototype (Aisyah Normal, Bima dan Zahra Waspada, dst). */
    private void buatAnak() {
        tambahAnak(SITI, "Aisyah", LocalDate.of(2024, 9, 10), JenisKelamin.PEREMPUAN);
        tambahAnak(SITI, "Bima", LocalDate.of(2024, 3, 10), JenisKelamin.LAKI_LAKI);
        tambahAnak("ibu.lilis@nutriku.id", "Nadia Putri", LocalDate.of(2025, 6, 5), JenisKelamin.PEREMPUAN);
        tambahAnak("ibu.dewi@nutriku.id", "Fajar Pratama", LocalDate.of(2025, 4, 5), JenisKelamin.LAKI_LAKI);
        tambahAnak("ibu.rina@nutriku.id", "Zahra Aulia", LocalDate.of(2025, 8, 5), JenisKelamin.PEREMPUAN);
        tambahAnak("ibu.maya@nutriku.id", "Rafa Alfarizi", LocalDate.of(2024, 9, 1), JenisKelamin.LAKI_LAKI);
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

    /**
     * Mengisi riwayat yang digunakan pada prototype: Aisyah enam data, Bima
     * empat data, serta satu data terakhir untuk masing-masing anak komunitas.
     */
    private void buatRiwayatPengukuran() {
        // Riwayat Aisyah: 6 data sesuai state.children pada prototype.
        tambahPengukuran(SITI, "Aisyah", "2026-06-12", 10.3, 82.0, "Posyandu RW 05");
        tambahPengukuran(SITI, "Aisyah", "2026-07-14", 10.5, 83.1, "Nafsu makan baik");
        tambahPengukuran(SITI, "Aisyah", "2026-08-12", 10.8, 84.0, "Rutin telur & ikan");
        tambahPengukuran(SITI, "Aisyah", "2026-09-15", 11.0, 84.9, "Sehat aktif");
        tambahPengukuran(SITI, "Aisyah", "2026-10-14", 11.2, 85.7, "Posyandu bulanan");
        tambahPengukuran(SITI, "Aisyah", "2026-11-15", 11.4, 86.5, "Pertumbuhan stabil");

        // Riwayat Bima: 4 data sesuai state.children pada prototype.
        tambahPengukuran(SITI, "Bima", "2026-06-12", 11.4, 85.0, "Sempat batuk pilek");
        tambahPengukuran(SITI, "Bima", "2026-08-12", 11.7, 86.2, "Tambah porsi protein");
        tambahPengukuran(SITI, "Bima", "2026-10-14", 11.9, 87.2, "Mulai membaik");
        tambahPengukuran(SITI, "Bima", "2026-11-15", 12.1, 88.0, "Perlu pantau rutin");

        // Anak komunitas dari state.communityChildren pada prototype.
        tambahPengukuran("ibu.lilis@nutriku.id", "Nadia Putri",
                "2026-11-12", 8.4, 73.2, "Data pantauan komunitas RW 03");
        tambahPengukuran("ibu.dewi@nutriku.id", "Fajar Pratama",
                "2026-11-10", 9.1, 77.5, "Data pantauan komunitas RW 07");
        tambahPengukuran("ibu.rina@nutriku.id", "Zahra Aulia",
                "2026-11-14", 8.8, 74.0, "Data pantauan komunitas RW 05");
        tambahPengukuran("ibu.maya@nutriku.id", "Rafa Alfarizi",
                "2026-11-08", 10.6, 83.4, "Data pantauan komunitas RW 02");

        LOG.info("DataSeeder: riwayat contoh Aisyah (6), Bima (4), dan 4 anak komunitas dilengkapi.");
    }

    /**
     * Menambahkan satu data contoh jika anak tersedia dan kombinasi anak-tanggal
     * belum ada. Penghitung risiko dipakai bila profil stub sedang aktif.
     */
    private void tambahPengukuran(
            String emailOrangTua,
            String namaAnak,
            String tanggal,
            double beratBadan,
            double tinggiBadan,
            String catatan) {

        Anak anak = anakRepository.findByOrangTuaEmailOrderByIdAsc(emailOrangTua).stream()
                .filter(a -> a.getNama().equals(namaAnak))
                .findFirst()
                .orElse(null);

        if (anak == null) {
            LOG.warn("DataSeeder: anak {} milik {} tidak ditemukan; riwayat dilewati.", namaAnak, emailOrangTua);
            return;
        }

        LocalDate tanggalUkur = LocalDate.parse(tanggal);
        if (pengukuranRepository.existsByAnak_IdAndTanggalUkur(anak.getId(), tanggalUkur)) {
            return;
        }

        Pengukuran pengukuran = new Pengukuran(tanggalUkur, beratBadan, tinggiBadan, catatan);
        anak.tambahPengukuran(pengukuran);

        PenghitungRisiko penghitungRisiko = penghitungRisikoProvider.getIfAvailable();
        if (penghitungRisiko != null) {
            pengukuran.nilai(penghitungRisiko);
        }

        pengukuranRepository.save(pengukuran);
    }
}
