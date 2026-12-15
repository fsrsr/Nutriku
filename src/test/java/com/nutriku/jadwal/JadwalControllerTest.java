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
import static org.junit.jupiter.api.Assertions.assertFalse;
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
 * Integration &amp; functional test untuk Jadwal &amp; Reminder (F-07):
 * tampilan kalender, filter anak/tab/tanggal, CRUD penuh Jadwal &amp; Reminder,
 * detail, aktif/nonaktif, validasi, serta perlindungan hak akses antar pengguna.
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
    private Anak budi;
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
        budi = new Anak("Budi Kecil", LocalDate.of(2025, 4, 10), JenisKelamin.LAKI_LAKI);
        fajar = new Anak("Fajar Pratama", LocalDate.of(2025, 1, 8), JenisKelamin.LAKI_LAKI);
        siti.tambahAnak(aisyah);
        siti.tambahAnak(budi);
        dewi.tambahAnak(fajar);
        userRepository.save(siti);
        userRepository.save(dewi);

        LocalDate hariIni = LocalDate.now(clock);
        jadwalSiti = jadwalRepository.save(new JadwalPosyandu(aisyah, "Kunjungan Posyandu RW 05",
                hariIni.plusDays(2), LocalTime.of(8, 30), "Posyandu Melati", "Bawa buku KIA"));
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
        JadwalPosyandu pos = assertInstanceOf(JadwalPosyandu.class, milikSiti.get(1));
        assertEquals("Posyandu Bulan Depan", pos.getNamaKegiatan());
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
    void lihatDetailJadwalDanDetailReminderSertaTolakAksesMilikOrangLain() throws Exception {
        JadwalImunisasi imun = jadwalRepository.save(new JadwalImunisasi(budi, "Imunisasi Polio Budi",
                LocalDate.now(clock).minusDays(3), LocalTime.of(9, 0),
                "Puskesmas Margasari", "Cek suhu dulu", "Polio", 3));
        em.flush();

        // Detail Posyandu
        mvc.perform(get("/app/jadwal/jadwal/{id}", jadwalSiti.getId()).with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Detail Jadwal Anak")))
                .andExpect(content().string(containsString("Kunjungan Posyandu RW 05")))
                .andExpect(content().string(containsString("Posyandu Melati")))
                .andExpect(content().string(containsString("Bawa buku KIA")));

        // Detail Imunisasi yang sudah lewat
        mvc.perform(get("/app/jadwal").param("detailJadwal", imun.getId().toString()).with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Imunisasi Polio Budi")))
                .andExpect(content().string(containsString("Polio")))
                .andExpect(content().string(containsString("Dosis ke-3")))
                .andExpect(content().string(containsString("Sudah Lewat")));

        // Detail Reminder berulang
        mvc.perform(get("/app/jadwal/reminder/{id}", reminderSiti.getId()).with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Detail Pengingat")))
                .andExpect(content().string(containsString("Makan Siang Protein")))
                .andExpect(content().string(containsString("Berulang Harian")))
                .andExpect(content().string(containsString("Waktu Pengingat Berikutnya")));

        // Detail milik orang lain -> 403, tidak ada -> 404
        mvc.perform(get("/app/jadwal/jadwal/{id}", jadwalDewi.getId()).with(sebagai(SITI)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/app/jadwal/reminder/{id}", reminderDewi.getId()).with(sebagai(SITI)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/app/jadwal/jadwal/99999").with(sebagai(SITI)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/app/jadwal/reminder/99999").with(sebagai(SITI)))
                .andExpect(status().isNotFound());
    }

    @Test
    void editJadwalPosyanduDanImunisasiMemperbaruiDataDanMenjagaKepemilikan() throws Exception {
        JadwalImunisasi imun = jadwalRepository.save(new JadwalImunisasi(aisyah, "Imunisasi DPT",
                LocalDate.of(2027, 4, 1), LocalTime.of(8, 0), "Puskesmas", null, "DPT", 1));
        em.flush();

        // Buka form edit Posyandu
        mvc.perform(get("/app/jadwal").param("editJadwal", jadwalSiti.getId().toString()).with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Edit Jadwal Anak")))
                .andExpect(content().string(containsString("Kunjungan Posyandu RW 05")));

        // Simpan edit Posyandu (pindah ke Budi)
        mvc.perform(post("/app/jadwal/jadwal/{id}", jadwalSiti.getId()).with(sebagai(SITI)).with(csrf())
                        .param("judul", "Posyandu Melati Diubah")
                        .param("kategori", "POSYANDU")
                        .param("tanggal", "2027-05-12")
                        .param("jam", "09:15")
                        .param("anakId", budi.getId().toString())
                        .param("lokasi", "Balai RW 05 Baru")
                        .param("catatan", "Datang pagi"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-05"))
                .andExpect(flash().attribute("pesanSukses", "Jadwal berhasil diperbarui."));

        // Simpan edit Imunisasi
        mvc.perform(post("/app/jadwal/jadwal/{id}", imun.getId()).with(sebagai(SITI)).with(csrf())
                        .param("judul", "Imunisasi DPT Lanjutan")
                        .param("kategori", "IMUNISASI")
                        .param("tanggal", "2027-06-20")
                        .param("jam", "10:00")
                        .param("anakId", aisyah.getId().toString())
                        .param("lokasi", "Klinik Margasari")
                        .param("jenisImunisasi", "DPT-HB-Hib")
                        .param("dosisKe", "2"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-06"));

        // Edit jadwal milik Dewi -> 403
        mvc.perform(post("/app/jadwal/jadwal/{id}", jadwalDewi.getId()).with(sebagai(SITI)).with(csrf())
                        .param("judul", "Coba Bajak")
                        .param("kategori", "POSYANDU")
                        .param("tanggal", "2027-05-12")
                        .param("jam", "09:15")
                        .param("anakId", aisyah.getId().toString()))
                .andExpect(status().isForbidden());

        // Edit jadwal sendiri dengan anak milik Dewi -> 403
        mvc.perform(post("/app/jadwal/jadwal/{id}", jadwalSiti.getId()).with(sebagai(SITI)).with(csrf())
                        .param("judul", "Pindah ke Fajar")
                        .param("kategori", "POSYANDU")
                        .param("tanggal", "2027-05-12")
                        .param("jam", "09:15")
                        .param("anakId", fajar.getId().toString()))
                .andExpect(status().isForbidden());

        segarkan();
        JadwalPosyandu posBaru = assertInstanceOf(JadwalPosyandu.class,
                jadwalRepository.findDetailById(jadwalSiti.getId()).orElseThrow());
        assertEquals("Posyandu Melati Diubah", posBaru.getNamaKegiatan());
        assertEquals("Posyandu Melati Diubah", posBaru.getJudul());
        assertEquals(budi.getId(), posBaru.getAnak().getId());
        assertEquals("Balai RW 05 Baru", posBaru.getLokasi());

        JadwalImunisasi imunBaru = assertInstanceOf(JadwalImunisasi.class,
                jadwalRepository.findDetailById(imun.getId()).orElseThrow());
        assertEquals("DPT-HB-Hib", imunBaru.getJenisImunisasi());
        assertEquals(2, imunBaru.getDosisKe());
    }

    @Test
    void editReminderMengubahPeriodePengulanganDanPeralihanSekaliBerulang() throws Exception {
        // 1. Ubah ReminderBerulang HARIAN -> MINGGUAN
        mvc.perform(post("/app/jadwal/reminder/{id}", reminderSiti.getId()).with(sebagai(SITI)).with(csrf())
                        .param("judul", "Evaluasi Gizi Mingguan")
                        .param("kategori", "PENGUKURAN")
                        .param("tanggal", "2027-07-04")
                        .param("jam", "08:00")
                        .param("anakId", budi.getId().toString())
                        .param("pengulangan", "MINGGUAN"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-07"))
                .andExpect(flash().attribute("pesanSukses", "Pengingat berhasil diperbarui."));

        segarkan();
        ReminderBerulang mingguan = assertInstanceOf(ReminderBerulang.class,
                reminderRepository.findDetailById(reminderSiti.getId()).orElseThrow());
        assertEquals(Pengulangan.MINGGUAN, mingguan.getPengulangan());
        assertEquals(KategoriReminder.PENGUKURAN, mingguan.getKategori());
        assertEquals("Evaluasi Gizi Mingguan", mingguan.getJudul());

        // 2. Ubah ReminderBerulang -> ReminderSekali
        mvc.perform(post("/app/jadwal/reminder/{id}", mingguan.getId()).with(sebagai(SITI)).with(csrf())
                        .param("judul", "Pengingat Sekali Saja")
                        .param("kategori", "LAINNYA")
                        .param("tanggal", "2027-08-01")
                        .param("jam", "16:30")
                        .param("pengulangan", "SEKALI"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-08"));

        segarkan();
        List<Reminder> semua = reminderRepository.findAllByPemilikIdOrderByWaktuAsc(siti.getId());
        assertEquals(1, semua.size());
        ReminderSekali jadiSekali = assertInstanceOf(ReminderSekali.class, semua.get(0));
        assertEquals("Pengingat Sekali Saja", jadiSekali.getJudul());
        assertNull(jadiSekali.getAnak());

        // 3. Ubah kembali ReminderSekali -> ReminderBerulang BULANAN
        mvc.perform(post("/app/jadwal/reminder/{id}", jadiSekali.getId()).with(sebagai(SITI)).with(csrf())
                        .param("judul", "Timbang Bulanan")
                        .param("kategori", "PENGUKURAN")
                        .param("tanggal", "2027-08-31")
                        .param("jam", "09:00")
                        .param("anakId", aisyah.getId().toString())
                        .param("pengulangan", "BULANAN"))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2027-08"));

        segarkan();
        List<Reminder> akhir = reminderRepository.findAllByPemilikIdOrderByWaktuAsc(siti.getId());
        assertEquals(1, akhir.size());
        ReminderBerulang jadiBulanan = assertInstanceOf(ReminderBerulang.class, akhir.get(0));
        assertEquals(Pengulangan.BULANAN, jadiBulanan.getPengulangan());
        assertEquals(aisyah.getId(), jadiBulanan.getAnak().getId());

        // Edit reminder milik orang lain -> 403
        mvc.perform(post("/app/jadwal/reminder/{id}", reminderDewi.getId()).with(sebagai(SITI)).with(csrf())
                        .param("judul", "Bajak Reminder")
                        .param("kategori", "MAKAN")
                        .param("tanggal", "2027-08-01")
                        .param("jam", "10:00")
                        .param("pengulangan", "HARIAN"))
                .andExpect(status().isForbidden());
    }

    @Test
    void toggleAktifNonaktifReminderDanTolakAktifkanReminderSekaliYangSudahLewat() throws Exception {
        // Nonaktifkan reminder berulang milik Siti
        mvc.perform(post("/app/jadwal/reminder/{id}/toggle", reminderSiti.getId())
                        .param("bulan", "2026-12").with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2026-12"))
                .andExpect(flash().attribute("pesanSukses", "Pengingat dinonaktifkan."));

        segarkan();
        assertFalse(reminderRepository.findById(reminderSiti.getId()).orElseThrow().isAktif());

        // Aktifkan kembali reminder berulang
        mvc.perform(post("/app/jadwal/reminder/{id}/toggle", reminderSiti.getId())
                        .param("bulan", "2026-12").with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2026-12"))
                .andExpect(flash().attribute("pesanSukses", "Pengingat diaktifkan."));

        segarkan();
        assertTrue(reminderRepository.findById(reminderSiti.getId()).orElseThrow().isAktif());

        // ReminderSekali yang sudah lewat dan nonaktif tidak boleh diaktifkan kembali
        ReminderSekali selesai = new ReminderSekali(siti, aisyah, "Reminder Selesai",
                KategoriReminder.LAINNYA, LocalDate.now(clock).minusDays(2), LocalTime.of(8, 0));
        selesai.nonaktifkan();
        reminderRepository.save(selesai);
        em.flush();

        mvc.perform(post("/app/jadwal/reminder/{id}/toggle", selesai.getId())
                        .param("bulan", "2026-12").with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/jadwal?bulan=2026-12"))
                .andExpect(flash().attributeExists("pesanGagal"));

        segarkan();
        assertFalse(reminderRepository.findById(selesai.getId()).orElseThrow().isAktif());

        // Toggle reminder milik Dewi -> 403
        mvc.perform(post("/app/jadwal/reminder/{id}/toggle", reminderDewi.getId())
                        .with(sebagai(SITI)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void filterBerdasarkanTabAnakDanTanggalBekerjaDenganBenar() throws Exception {
        LocalDate hariIni = LocalDate.now(clock);
        jadwalRepository.save(new JadwalImunisasi(budi, "Imunisasi Khusus Budi",
                hariIni.plusDays(4), LocalTime.of(10, 0), "Puskesmas", null, "BCG", 1));
        em.flush();

        // Filter tab=jadwal -> hanya Jadwal, bukan Reminder
        mvc.perform(get("/app/jadwal").param("tab", "jadwal").with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kunjungan Posyandu RW 05")))
                .andExpect(content().string(containsString("Imunisasi Khusus Budi")))
                .andExpect(content().string(not(containsString("Makan Siang Protein"))));

        // Filter tab=reminder -> hanya Reminder, bukan Jadwal
        mvc.perform(get("/app/jadwal").param("tab", "reminder").with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Makan Siang Protein")))
                .andExpect(content().string(not(containsString("Kunjungan Posyandu RW 05"))));

        // Filter anakId=budi -> hanya kegiatan Budi
        mvc.perform(get("/app/jadwal").param("anakId", budi.getId().toString()).with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Imunisasi Khusus Budi")))
                .andExpect(content().string(not(containsString("Kunjungan Posyandu RW 05"))))
                .andExpect(content().string(not(containsString("Makan Siang Protein"))));

        // Filter tanggal spesifik jadwalSiti (hariIni + 2)
        mvc.perform(get("/app/jadwal")
                        .param("tanggal", hariIni.plusDays(2).toString())
                        .with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kunjungan Posyandu RW 05")))
                .andExpect(content().string(not(containsString("Imunisasi Khusus Budi"))));

        // Filter anakId milik orang lain -> 403
        mvc.perform(get("/app/jadwal").param("anakId", fajar.getId().toString()).with(sebagai(SITI)))
                .andExpect(status().isForbidden());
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

        // Enum pengulangan tidak valid ditolak dengan pesan error jelas
        mvc.perform(post("/app/jadwal").with(sebagai(SITI)).with(csrf())
                        .param("judul", "Pengingat Salah Pola")
                        .param("kategori", "MAKAN")
                        .param("tanggal", "2027-01-10")
                        .param("jam", "08:30")
                        .param("pengulangan", "TAHUNAN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("modal-overlay show")))
                .andExpect(content().string(containsString("Pola pengulangan tidak valid.")));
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
