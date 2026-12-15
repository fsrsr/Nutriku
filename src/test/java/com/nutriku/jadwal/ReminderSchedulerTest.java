package com.nutriku.jadwal;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.jadwal.entity.KategoriReminder;
import com.nutriku.jadwal.entity.LogPengingat;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.entity.Reminder;
import com.nutriku.jadwal.entity.ReminderBerulang;
import com.nutriku.jadwal.entity.ReminderSekali;
import com.nutriku.jadwal.repository.LogPengingatRepository;
import com.nutriku.jadwal.repository.ReminderRepository;
import com.nutriku.jadwal.service.JadwalService;
import com.nutriku.jadwal.service.ReminderScheduler;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test mekanisme pemrosesan pengingat otomatis ({@link ReminderScheduler},
 * {@link JadwalService#prosesReminderJatuhTempo(LocalDateTime)}, dan {@link LogPengingat}):
 * verifikasi idempotensi, penonaktifan {@link ReminderSekali}, keberlanjutan {@link ReminderBerulang},
 * pengabaian pengingat nonaktif, dan alur notifikasi in-app.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ReminderSchedulerTest {

    private static final String SITI = "siti.scheduler@nutriku.id";
    private static final String DEWI = "dewi.scheduler@nutriku.id";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ReminderRepository reminderRepository;
    @Autowired
    private LogPengingatRepository logPengingatRepository;
    @Autowired
    private JadwalService jadwalService;
    @Autowired
    private ReminderScheduler reminderScheduler;
    @Autowired
    private Clock clock;
    @Autowired
    private EntityManager em;

    private OrangTua siti;
    private OrangTua dewi;
    private Anak aisyah;

    @BeforeEach
    void siapkanPengguna() {
        siti = new OrangTua("Siti Rahma", SITI, "x", "081200001111", StatusPengguna.KEDUANYA, "RW 05", "05");
        dewi = new OrangTua("Ibu Dewi", DEWI, "x", "081200002222", StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07");
        aisyah = new Anak("Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);
        siti.tambahAnak(aisyah);
        userRepository.save(siti);
        userRepository.save(dewi);
        em.flush();
    }

    @Test
    void reminderSekaliDiprosesTepatSekaliLaluOtomatisNonaktif() {
        ReminderSekali sekali = reminderRepository.save(new ReminderSekali(siti, aisyah,
                "Beri Vitamin A", KategoriReminder.LAINNYA,
                LocalDate.of(2026, 12, 10), LocalTime.of(8, 30)));
        em.flush();

        // Sebelum waktu jatuh tempo -> belum diproses
        assertEquals(0, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 12, 10, 8, 29)));
        assertTrue(reminderRepository.findById(sekali.getId()).orElseThrow().isAktif());

        // Saat waktu jatuh tempo -> diproses 1x, lalu otomatis dinonaktifkan
        assertEquals(1, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 12, 10, 8, 30)));
        em.flush();
        em.clear();

        Reminder sesudah = reminderRepository.findById(sekali.getId()).orElseThrow();
        assertFalse(sesudah.isAktif());
        List<LogPengingat> logList = logPengingatRepository.findTerbaruByReminderId(sekali.getId());
        assertEquals(1, logList.size());
        assertEquals(LocalDateTime.of(2026, 12, 10, 8, 30), logList.get(0).getWaktuJatuhTempo());
        assertFalse(logList.get(0).isDibaca());

        // Eksekusi ulang tidak memproses ganda
        assertEquals(0, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 12, 10, 8, 35)));
        assertEquals(1, logPengingatRepository.findTerbaruByReminderId(sekali.getId()).size());
    }

    @Test
    void reminderBerulangDiprosesIdempotenTetapAktifDanMenghitungWaktuBerikutnya() {
        ReminderBerulang bulanan = reminderRepository.save(new ReminderBerulang(siti, aisyah,
                "Timbang Akhir Bulan", KategoriReminder.PENGUKURAN,
                LocalDate.of(2026, 1, 31), LocalTime.of(10, 0), Pengulangan.BULANAN));
        em.flush();

        // Siklus 1: 31 Jan 2026 pukul 10:00 -> diproses sekali
        assertEquals(1, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 1, 31, 10, 0)));
        // Pemeriksaan ulang di menit berikutnya -> tidak diproses ganda
        assertEquals(0, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 1, 31, 10, 15)));
        em.flush();
        em.clear();

        Reminder tetapAktif = reminderRepository.findById(bulanan.getId()).orElseThrow();
        assertTrue(tetapAktif.isAktif());
        assertEquals(Optional.of(LocalDateTime.of(2026, 2, 28, 10, 0)),
                tetapAktif.hitungWaktuBerikutnya(LocalDateTime.of(2026, 1, 31, 10, 1)));

        // Siklus 2: 28 Feb 2026 pukul 10:05 -> diproses untuk kejadian Februari
        assertEquals(1, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 2, 28, 10, 5)));
        assertEquals(0, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 2, 28, 11, 0)));

        // Siklus 3: 31 Mar 2026 pukul 10:00 -> tetap kembali ke tanggal 31 (tidak meleset ke 28)
        assertEquals(0, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 3, 28, 10, 0)));
        assertEquals(1, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 3, 31, 10, 0)));

        assertEquals(3, logPengingatRepository.findTerbaruByReminderId(bulanan.getId()).size());
    }

    @Test
    void reminderNonaktifTidakDiprosesOlehScheduler() {
        ReminderBerulang nonaktif = new ReminderBerulang(siti, aisyah, "Makan Pagi",
                KategoriReminder.MAKAN, LocalDate.of(2026, 12, 1), LocalTime.of(7, 0), Pengulangan.HARIAN);
        nonaktif.nonaktifkan();
        reminderRepository.save(nonaktif);
        em.flush();

        assertEquals(0, jadwalService.prosesReminderJatuhTempo(LocalDateTime.of(2026, 12, 1, 7, 10)));
        assertTrue(logPengingatRepository.findTerbaruByReminderId(nonaktif.getId()).isEmpty());
    }

    @Test
    void alurNotifikasiInAppKepemilikanDanHapusReminderDenganRiwayatLog() throws Exception {
        LocalDate hariIni = LocalDate.now(clock);
        ReminderSekali jatuhTempoSekarang = reminderRepository.save(new ReminderSekali(siti, aisyah,
                "Minum Susu Pagi", KategoriReminder.MAKAN, hariIni.minusDays(1), LocalTime.of(7, 0)));
        em.flush();

        // Trigger scheduler melalui komponen ReminderScheduler
        reminderScheduler.jalankanPemeriksaan();
        em.flush();

        List<LogPengingat> belumDibaca = jadwalService.notifikasiBelumDibaca(SITI);
        assertEquals(1, belumDibaca.size());
        Long logId = belumDibaca.get(0).getId();

        // Tampil di halaman Jadwal sebagai notifikasi in-app
        mvc.perform(get("/app/jadwal").with(user(SITI).roles("ORANG_TUA")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Notifikasi Pengingat Jatuh Tempo")))
                .andExpect(content().string(containsString("Minum Susu Pagi")));

        // Orang lain tidak boleh menandai notifikasi Siti
        mvc.perform(post("/app/jadwal/notifikasi/{id}/baca", logId)
                        .with(user(DEWI).roles("ORANG_TUA")).with(csrf()))
                .andExpect(status().isForbidden());

        // Pemilik menandai sudah dibaca
        mvc.perform(post("/app/jadwal/notifikasi/{id}/baca", logId)
                        .with(user(SITI).roles("ORANG_TUA")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("pesanSukses", "Notifikasi ditandai sudah dibaca."));

        assertTrue(jadwalService.notifikasiBelumDibaca(SITI).isEmpty());

        // Uji tandai semua notifikasi dibaca
        reminderRepository.save(new ReminderSekali(siti, aisyah, "Makan Buah Sore",
                KategoriReminder.MAKAN, hariIni.minusDays(2), LocalTime.of(15, 0)));
        reminderRepository.save(new ReminderSekali(siti, aisyah, "Cek Berat Badan",
                KategoriReminder.PENGUKURAN, hariIni.minusDays(1), LocalTime.of(9, 0)));
        em.flush();
        assertEquals(2, jadwalService.prosesReminderJatuhTempo());
        assertEquals(2, jadwalService.notifikasiBelumDibaca(SITI).size());

        mvc.perform(post("/app/jadwal/notifikasi/baca-semua")
                        .with(user(SITI).roles("ORANG_TUA")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("pesanSukses", "Semua notifikasi ditandai sudah dibaca."));
        assertTrue(jadwalService.notifikasiBelumDibaca(SITI).isEmpty());

        // Tombol periksa manual di halaman berfungsi
        mvc.perform(post("/app/jadwal/proses-sekarang")
                        .with(user(SITI).roles("ORANG_TUA")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("pesanSukses"));

        // Menghapus reminder yang sudah punya LogPengingat berjalan bersih tanpa error FK
        mvc.perform(post("/app/jadwal/reminder/{id}/hapus", jatuhTempoSekarang.getId())
                        .with(user(SITI).roles("ORANG_TUA")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("pesanSukses", "Pengingat dihapus."));

        em.flush();
        em.clear();
        assertTrue(reminderRepository.findById(jatuhTempoSekarang.getId()).isEmpty());
        assertTrue(logPengingatRepository.findTerbaruByReminderId(jatuhTempoSekarang.getId()).isEmpty());
    }
}
