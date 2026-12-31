package com.nutriku.beranda;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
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

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC beranda orang tua dan dashboard kader dengan data asli.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BerandaDashboardControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String DEWI = "ibu.dewi@nutriku.id";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PenghitungRisiko penghitung;
    @Autowired
    private EntityManager em;

    @BeforeEach
    void isiData() {
        OrangTua siti = new OrangTua("Siti Rahma", SITI, "x", "081234567801", StatusPengguna.KEDUANYA, "RW 05", "05");
        Anak bima = new Anak("Bima", LocalDate.of(2024, 1, 15), JenisKelamin.LAKI_LAKI);
        siti.tambahAnak(bima);
        ukur(bima, LocalDate.of(2026, 1, 15), 12.2, 87.1);   // Normal
        Anak nadia = new Anak("Nadia", LocalDate.of(2024, 1, 15), JenisKelamin.LAKI_LAKI);
        siti.tambahAnak(nadia);
        ukur(nadia, LocalDate.of(2026, 1, 15), 10.5, 80.0);  // Berisiko

        OrangTua dewi = new OrangTua("Ibu Dewi", DEWI, "x", "081234567803", StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07");
        dewi.tambahAnak(new Anak("Fajar", LocalDate.of(2025, 3, 1), JenisKelamin.LAKI_LAKI)); // belum diukur
        userRepository.save(new OrangTua("Ibu Kosong", "kosong@nutriku.id", "x", "081234567809",
                StatusPengguna.ORANG_TUA_BALITA, "RW 01", "01"));
        userRepository.save(new Admin("Kader Margasari", "kader@nutriku.id", "x", "081200000000", "Margasari"));
        userRepository.save(siti);
        userRepository.save(dewi);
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

    @Test
    void berandaDenganAnakMenampilkanKpiDanGrafik() throws Exception {
        mvc.perform(get("/app/beranda").with(ortu(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Halo, Siti Rahma")))
                .andExpect(content().string(containsString("12,2 kg")))
                .andExpect(content().string(containsString("87,1 cm")))
                .andExpect(content().string(containsString("Normal")))
                .andExpect(content().string(containsString("grafik-beranda")))
                .andExpect(content().string(containsString("Pengingat Hari Ini")));
    }

    @Test
    void isiLoncengDimuatTerpisah() throws Exception {
        mvc.perform(get("/app/pengingat-hari-ini").with(ortu(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tidak ada pengingat hari ini.")))
                .andExpect(content().string(not(containsString("<html"))));
    }

    @Test
    void berandaAnakBelumDiukurMenampilkanAjakan() throws Exception {
        mvc.perform(get("/app/beranda").with(ortu(DEWI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Belum ada pengukuran.")))
                .andExpect(content().string(not(containsString("grafik-beranda"))));
    }

    @Test
    void berandaTanpaAnakMenampilkanKeadaanKosong() throws Exception {
        mvc.perform(get("/app/beranda").with(ortu("kosong@nutriku.id")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tambah Data Anak")));
    }

    @Test
    void dashboardMenghitungKpiDariDataAsli() throws Exception {
        mvc.perform(get("/admin/dashboard").with(user("kader@nutriku.id").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("ringkasan", allOf(
                        hasProperty("perluDipantau", org.hamcrest.Matchers.is(1L)))))
                .andExpect(content().string(containsString("1 belum diukur")))
                .andExpect(content().string(containsString("data-normal=\"1\"")))
                .andExpect(content().string(containsString("data-berisiko=\"1\"")))
                .andExpect(content().string(containsString("Kader Margasari")));
    }

    @Test
    void dashboardHanyaUntukKader() throws Exception {
        mvc.perform(get("/admin/dashboard").with(ortu(SITI))).andExpect(status().isForbidden());
    }
}
