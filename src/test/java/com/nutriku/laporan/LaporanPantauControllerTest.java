package com.nutriku.laporan;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.laporan.repository.KunjunganKaderRepository;
import com.nutriku.laporan.service.PenghitungRisiko;
import com.nutriku.pengukuran.entity.Pengukuran;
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

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC laporan pertumbuhan (orang tua) dan pantau anak berisiko (kader), memakai penghitung WHO asli.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LaporanPantauControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String LILIS = "ibu.lilis@nutriku.id";
    private static final String KADER = "kader@nutriku.id";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private KunjunganKaderRepository kunjunganRepository;
    @Autowired
    private PenghitungRisiko penghitung;
    @Autowired
    private EntityManager em;

    private Anak nadia;

    @BeforeEach
    void isiData() {
        OrangTua siti = new OrangTua("Siti Rahma", SITI, "x", "081234567801", StatusPengguna.KEDUANYA, "RW 05", "05");
        OrangTua lilis = new OrangTua("Ibu Lilis", LILIS, "x", "081234567804", StatusPengguna.KEDUANYA, "RW 03", "03");
        userRepository.save(new OrangTua("Ibu Kosong", "kosong@nutriku.id", "x", "081234567809",
                StatusPengguna.ORANG_TUA_BALITA, "RW 01", "01"));
        userRepository.save(new Admin("Kader Margasari", KADER, "x", "081200000000", "Margasari"));

        Anak bima = new Anak("Bima", LocalDate.of(2024, 1, 15), JenisKelamin.LAKI_LAKI);
        siti.tambahAnak(bima);
        ukur(bima, LocalDate.of(2025, 7, 15), 9.5, 74.5);   // 18 bulan
        ukur(bima, LocalDate.of(2026, 1, 15), 12.2, 87.1);  // 24 bulan, median WHO: Normal

        nadia = new Anak("Nadia", LocalDate.of(2024, 1, 15), JenisKelamin.LAKI_LAKI);
        lilis.tambahAnak(nadia);
        ukur(nadia, LocalDate.of(2026, 1, 15), 10.5, 80.0); // < -2 SD: Berisiko
        Anak fajar = new Anak("Fajar", LocalDate.of(2024, 1, 15), JenisKelamin.LAKI_LAKI);
        lilis.tambahAnak(fajar);
        ukur(fajar, LocalDate.of(2026, 1, 15), 11.5, 83.5); // Waspada

        userRepository.save(siti);
        userRepository.save(lilis);
        em.flush();
    }

    private void ukur(Anak anak, LocalDate tanggal, double bb, double tb) {
        Pengukuran p = new Pengukuran(tanggal, bb, tb, null);
        anak.tambahPengukuran(p);
        p.nilai(penghitung);
    }

    private static RequestPostProcessor ortu(String email) {
        return user(email).roles("ORANG_TUA");
    }

    private static RequestPostProcessor kader() {
        return user(KADER).roles("ADMIN");
    }

    @Test
    void laporanMenampilkanGrafikDanStatusAnakAktif() throws Exception {
        mvc.perform(get("/app/laporan").with(ortu(SITI)))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tahun", 2026))
                .andExpect(content().string(containsString("Status Stunting (Bima)")))
                .andExpect(content().string(containsString("15 Jan 2026")))
                .andExpect(content().string(containsString("Normal")))
                .andExpect(content().string(containsString("grafik-laporan")));
    }

    @Test
    void laporanTahunLaluRentangDuaBelasBulan() throws Exception {
        mvc.perform(get("/app/laporan").param("tahun", "2025").param("rentang", "12").param("jenis", "KEDUANYA")
                        .with(ortu(SITI)))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tahun", 2025))
                .andExpect(model().attribute("rentang", 12));
    }

    @Test
    void laporanTanpaAnakMenampilkanKeadaanKosong() throws Exception {
        mvc.perform(get("/app/laporan").with(ortu("kosong@nutriku.id")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Belum ada data anak")));
    }

    @Test
    void laporanHanyaUntukOrangTua() throws Exception {
        mvc.perform(get("/app/laporan").with(kader())).andExpect(status().isForbidden());
    }

    @Test
    void pantauMenampilkanWaspadaDanBerisikoSaja() throws Exception {
        mvc.perform(get("/admin/pantau").with(kader()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalDipantau", 2))
                .andExpect(model().attribute("jumlahBerisiko", 1L))
                .andExpect(content().string(containsString("Nadia")))
                .andExpect(content().string(containsString("Fajar")))
                .andExpect(content().string(not(containsString("Bima"))));
    }

    @Test
    void pantauFilterStatusDanCari() throws Exception {
        mvc.perform(get("/admin/pantau").param("status", StatusGizi.BERISIKO.name()).with(kader()))
                .andExpect(model().attribute("daftar", hasSize(1)));
        mvc.perform(get("/admin/pantau").param("cari", "faj").with(kader()))
                .andExpect(model().attribute("daftar", hasSize(1)));
    }

    @Test
    void detailMenampilkanNomorHpDanJadwalkanKunjungan() throws Exception {
        mvc.perform(get("/admin/pantau").param("detail", nadia.getId().toString()).with(kader()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("081234567804")));

        mvc.perform(post("/admin/pantau/{id}/kunjungan", nadia.getId()).with(kader()).with(csrf())
                        .param("tanggalRencana", LocalDate.now().plusDays(3).toString())
                        .param("catatan", "Kunjungan rumah bersama bidan"))
                .andExpect(redirectedUrl("/admin/pantau?detail=" + nadia.getId()));
        assertEquals(1, kunjunganRepository.findByAnak_IdOrderByTanggalRencanaDesc(nadia.getId()).size());
    }

    @Test
    void kunjunganTanggalLampauDitolak() throws Exception {
        mvc.perform(post("/admin/pantau/{id}/kunjungan", nadia.getId()).with(kader()).with(csrf())
                        .param("tanggalRencana", LocalDate.now().minusDays(1).toString()))
                .andExpect(redirectedUrl("/admin/pantau?detail=" + nadia.getId()));
        assertEquals(0, kunjunganRepository.count());
    }

    @Test
    void pantauHanyaUntukKader() throws Exception {
        mvc.perform(get("/admin/pantau").with(ortu(SITI))).andExpect(status().isForbidden());
    }
}
