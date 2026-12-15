package com.nutriku.jadwal;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.jadwal.dto.ItemPengingat;
import com.nutriku.jadwal.entity.Jadwal;
import com.nutriku.jadwal.entity.JadwalImunisasi;
import com.nutriku.jadwal.entity.JadwalPosyandu;
import com.nutriku.jadwal.entity.KategoriReminder;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.entity.Reminder;
import com.nutriku.jadwal.entity.ReminderBerulang;
import com.nutriku.jadwal.entity.ReminderSekali;
import com.nutriku.jadwal.repository.JadwalRepository;
import com.nutriku.jadwal.repository.ReminderRepository;
import com.nutriku.jadwal.service.JadwalService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC dan Service Tahap 5: tampilan kalender, simpan Jadwal/Reminder dari satu form,
 * gabungan polimorfik, lonceng hari ini, dan penolakan akses data milik orang lain.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class JadwalControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String DEWI = "ibu.dewi@nutriku.id";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JadwalRepository jadwalRepository;
    @Autowired
    private ReminderRepository reminderRepository;
    @Autowired
    private JadwalService jadwalService;
    @Autowired
    private Clock clock;
    @Autowired
    private EntityManager em;

    private OrangTua siti;
    private Anak aisyah;
    private Anak fajar;
    private Jadwal jadwalSiti;
    private Jadwal jadwalDewi;
    private Reminder reminderSiti;
    private Reminder reminderDewi;

    @BeforeEach
    void isiData() {
        siti = new OrangTua("Siti Rahma", SITI, "x", "081234567801", StatusPengguna.KEDUANYA, "RW 05", "05");
        OrangTua dewi = new OrangTua("Ibu Dewi", DEWI, "x", "081234567803", StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07");
        aisyah = new Anak("Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);
        fajar = new Anak("Fajar Pratama", LocalDate.of(2025, 1, 8), JenisKelamin.LAKI_LAKI);
        siti.tambahAnak(aisyah);
        dewi.tambahAnak(fajar);
        userRepository.save(siti);
        userRepository.save(dewi);

        LocalDate hariIni = LocalDate.now(clock);
        jadwalSiti = jadwalRepository.save(new JadwalPosyandu(aisyah, "Kunjungan Posyandu RW 05",
                hariIni.plusDays(2), LocalTime.of(8, 30), "Posyandu Melati", null));
        jadwalDewi = jadwalRepository.save(new JadwalPosyandu(fajar, "Posyandu Rahasia Dewi",
                hariIni.plusDays(1), LocalTime.of(9, 0), "RW 07", null));
        reminderSiti = reminderRepository.save(new ReminderBerulang(siti, aisyah, "Makan Siang Protein",
                KategoriReminder.MAKAN, hariIni, LocalTime.of(12, 0), Pengulangan.HARIAN));
        reminderDewi = reminderRepository.save(new ReminderSekali(dewi, fajar, "Reminder Rahasia Dewi",
                KategoriReminder.LAINNYA, hariIni, LocalTime.of(14, 0)));
        em.flush();
    }

    private static RequestPostProcessor sebagai(String email) {
        return user(email).roles("ORANG_TUA");
    }

    private void segarkan() {
        em.flush();
        em.clear();
    }

    @Test
    void halamanJadwalHanyaMenampilkanDataMilikSendiriDanMenandaiKalender() throws Exception {
        LocalDate hariIni = LocalDate.now(clock);
        String bulanIni = String.format("%d-%02d", hariIni.getYear(), hariIni.getMonthValue());

        mvc.perform(get("/app/jadwal").param("bulan", bulanIni).with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kunjungan Posyandu RW 05")))
                .andExpect(content().string(containsString("Makan Siang Protein")))
                .andExpect(content().string(not(containsString("Posyandu Rahasia Dewi"))))
                .andExpect(content().string(not(containsString("Reminder Rahasia Dewi"))))
                .andExpect(content().string(containsString("cal-dot")))
                .andExpect(model().attribute("jumlahPengingatHariIni", 1));
    }

    @Test
    void simpanKategoriPosyanduDanImunisasiMasukTabelJadwal() throws Exception {
        mvc.perform(post("/app/jadwal").with(sebagai(SITI)).with(csrf())
                        .param("judul", "Posyandu Bulan Depan")
                        .param("kategori", "POSYANDU")
                        .param("tanggal", "2027-01-10")
                        .param("jam", "08:30")
                        .param("anakId", aisyah.getId().toString())
                        .param("lokasi", "Balai RW 05")
                        .param("catatan", "Bawa KMS"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-01"))
                .andExpect(flash().attribute("pesanSukses", "Jadwal berhasil ditambahkan."));

        mvc.perform(post("/app/jadwal").with(sebagai(SITI)).with(csrf())
                        .param("judul", "Imunisasi Campak Lanjutan")
                        .param("kategori", "IMUNISASI")
                        .param("tanggal", "2027-02-05")
                        .param("jam", "09:00")
                        .param("anakId", aisyah.getId().toString())
                        .param("lokasi", "Puskesmas Margasari")
                        .param("jenisImunisasi", "Campak")
                        .param("dosisKe", "2"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-02"));

        segarkan();
        List<Jadwal> milikSiti = jadwalRepository.findByOrangTuaIdOrderByWaktuAsc(siti.getId());
        assertEquals(3, milikSiti.size());
        assertInstanceOf(JadwalPosyandu.class, milikSiti.get(1));
        JadwalImunisasi imun = assertInstanceOf(JadwalImunisasi.class, milikSiti.get(2));
        assertEquals("Campak", imun.getJenisImunisasi());
        assertEquals(2, imun.getDosisKe());
    }

    @Test
    void simpanKategoriMakanDanPengukuranMasukTabelReminderSekaliDanBerulang() throws Exception {
        mvc.perform(post("/app/jadwal").with(sebagai(SITI)).with(csrf())
                        .param("judul", "Beli Vitamin Anak")
                        .param("kategori", "LAINNYA")
                        .param("tanggal", "2027-03-01")
                        .param("jam", "15:00")
                        .param("pengulangan", "SEKALI"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-03"));

        mvc.perform(post("/app/jadwal").with(sebagai(SITI)).with(csrf())
                        .param("judul", "Pengukuran Rutin")
                        .param("kategori", "PENGUKURAN")
                        .param("tanggal", "2027-03-15")
                        .param("jam", "10:00")
                        .param("anakId", aisyah.getId().toString())
                        .param("pengulangan", "BULANAN"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-03"));

        segarkan();
        List<Reminder> milikSiti = reminderRepository.findAktifByPemilikId(siti.getId());
        assertEquals(3, milikSiti.size());
        Reminder sekali = milikSiti.stream().filter(r -> "Beli Vitamin Anak".equals(r.getJudul())).findFirst().orElseThrow();
        assertInstanceOf(ReminderSekali.class, sekali);
        assertNull(sekali.getAnak());

        Reminder berulang = milikSiti.stream().filter(r -> "Pengukuran Rutin".equals(r.getJudul())).findFirst().orElseThrow();
        ReminderBerulang rb = assertInstanceOf(ReminderBerulang.class, berulang);
        assertEquals(Pengulangan.BULANAN, rb.getPengulangan());
    }

    @Test
    void validasiGagalMembukaModalKembaliDenganPesanError() throws Exception {
        mvc.perform(post("/app/jadwal").with(sebagai(SITI)).with(csrf())
                        .param("judul", "")
                        .param("kategori", "POSYANDU")
                        .param("tanggal", "2027-01-10")
                        .param("jam", "08:30"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("modal-overlay show")))
                .andExpect(content().string(containsString("Nama kegiatan wajib diisi.")))
                .andExpect(content().string(containsString("Pilih anak untuk jadwal Posyandu atau Imunisasi.")));
    }

    @Test
    void aksesDataMilikOrangLainDitolakDengan403DanTidakTerhapus() throws Exception {
        mvc.perform(post("/app/jadwal").with(sebagai(SITI)).with(csrf())
                        .param("judul", "Jadwal Ilegal")
                        .param("kategori", "POSYANDU")
                        .param("tanggal", "2027-01-10")
                        .param("jam", "08:30")
                        .param("anakId", fajar.getId().toString()))
                .andExpect(status().isForbidden());

        mvc.perform(post("/app/jadwal/jadwal/{id}/hapus", jadwalDewi.getId())
                        .with(sebagai(SITI)).with(csrf()))
                .andExpect(status().isForbidden());

        mvc.perform(post("/app/jadwal/reminder/{id}/hapus", reminderDewi.getId())
                        .with(sebagai(SITI)).with(csrf()))
                .andExpect(status().isForbidden());

        segarkan();
        assertTrue(jadwalRepository.existsById(jadwalDewi.getId()));
        assertTrue(reminderRepository.existsById(reminderDewi.getId()));
    }

    @Test
    void hapusDataSendiriBerhasilDanDataTidakAdaMenghasilkan404() throws Exception {
        mvc.perform(post("/app/jadwal/jadwal/{id}/hapus", jadwalSiti.getId())
                        .param("bulan", "2026-12").with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2026-12"))
                .andExpect(flash().attribute("pesanSukses", "Jadwal dihapus."));

        mvc.perform(post("/app/jadwal/reminder/{id}/hapus", reminderSiti.getId())
                        .param("bulan", "2026-12").with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2026-12"))
                .andExpect(flash().attribute("pesanSukses", "Pengingat dihapus."));

        mvc.perform(post("/app/jadwal/jadwal/99999/hapus").with(sebagai(SITI)).with(csrf()))
                .andExpect(status().isNotFound());
        mvc.perform(post("/app/jadwal/reminder/99999/hapus").with(sebagai(SITI)).with(csrf()))
                .andExpect(status().isNotFound());

        segarkan();
        assertTrue(jadwalRepository.findById(jadwalSiti.getId()).isEmpty());
        assertTrue(reminderRepository.findById(reminderSiti.getId()).isEmpty());
    }

    @Test
    void semuaPengingatMenggabungkanJadwalDanReminderUrutWaktu() {
        LocalDateTime acuan = LocalDate.now(clock).atTime(7, 0);
        List<ItemPengingat> gabungan = jadwalService.semuaPengingat(siti, acuan);

        assertEquals(2, gabungan.size());
        // Reminder makan hari ini jam 12:00 lebih dekat dari jadwal posyandu 2 hari lagi
        assertEquals("Makan Siang Protein", gabungan.get(0).judul());
        assertEquals(ItemPengingat.SUMBER_REMINDER, gabungan.get(0).sumber());
        assertEquals("Kunjungan Posyandu RW 05", gabungan.get(1).judul());
        assertEquals(ItemPengingat.SUMBER_JADWAL, gabungan.get(1).sumber());
    }

    @Test
    void adminTidakBolehMembukaHalamanJadwal() throws Exception {
        mvc.perform(get("/app/jadwal").with(user("kader@nutriku.id").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }
}
