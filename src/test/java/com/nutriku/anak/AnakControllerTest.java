package com.nutriku.anak;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.anak.repository.AnakRepository;
import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.pengukuran.entity.Pengukuran;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * Test MVC Tahap 2: CRUD data anak, anak aktif, dan penolakan akses ke anak milik orang lain.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AnakControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String DEWI = "ibu.dewi@nutriku.id";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AnakRepository anakRepository;
    @Autowired
    private EntityManager em;

    private Anak aisyah;
    private Anak bima;
    private Anak fajar;

    @BeforeEach
    void isiData() {
        OrangTua siti = new OrangTua("Siti Rahma", SITI, "x", "081234567801", StatusPengguna.KEDUANYA, "RW 05", "05");
        OrangTua dewi = new OrangTua("Ibu Dewi", DEWI, "x", "081234567803", StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07");
        userRepository.save(new OrangTua("Ibu Kosong", "kosong@nutriku.id", "x", "081234567809",
                StatusPengguna.ORANG_TUA_BALITA, "RW 01", "01"));
        aisyah = new Anak("Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);
        bima = new Anak("Bima", LocalDate.of(2023, 5, 10), JenisKelamin.LAKI_LAKI);
        fajar = new Anak("Fajar Pratama", LocalDate.of(2025, 1, 8), JenisKelamin.LAKI_LAKI);
        siti.tambahAnak(aisyah);
        siti.tambahAnak(bima);
        dewi.tambahAnak(fajar);
        aisyah.tambahPengukuran(new Pengukuran(LocalDate.of(2026, 11, 1), 11.0, 88.0, null));
        userRepository.save(siti);
        userRepository.save(dewi);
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
    void daftarHanyaMenampilkanAnakSendiriDanAnakPertamaAktif() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/app/anak").with(sebagai(SITI)).session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aisyah")))
                .andExpect(content().string(containsString("Bima")))
                .andExpect(content().string(containsString("11,0 kg")))
                .andExpect(content().string(not(containsString("Fajar"))))
                .andExpect(model().attribute("anakAktif", aisyah));
        assertEquals(aisyah.getId(), session.getAttribute(AnakAktifResolver.KUNCI_SESSION));
    }

    @Test
    void editAnakOrangLainDitolak() throws Exception {
        mvc.perform(get("/app/anak").param("edit", fajar.getId().toString()).with(sebagai(SITI)))
                .andExpect(status().isForbidden());
    }

    @Test
    void ubahAnakOrangLainDitolakDanDataTidakBerubah() throws Exception {
        mvc.perform(post("/app/anak/{id}", fajar.getId()).with(sebagai(SITI)).with(csrf())
                        .param("nama", "Diretas").param("tanggalLahir", "2025-01-08").param("jenisKelamin", "LAKI_LAKI"))
                .andExpect(status().isForbidden());
        segarkan();
        assertEquals("Fajar Pratama", anakRepository.findById(fajar.getId()).orElseThrow().getNama());
    }

    @Test
    void hapusAnakOrangLainDitolak() throws Exception {
        mvc.perform(post("/app/anak/{id}/hapus", fajar.getId()).with(sebagai(SITI)).with(csrf()))
                .andExpect(status().isForbidden());
        segarkan();
        assertTrue(anakRepository.existsById(fajar.getId()));
    }

    @Test
    void pilihAnakOrangLainSebagaiAktifDitolak() throws Exception {
        mvc.perform(post("/app/anak/aktif").param("anakId", fajar.getId().toString())
                        .with(sebagai(SITI)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void anakTidakAdaMenghasilkan404() throws Exception {
        mvc.perform(get("/app/anak").param("edit", "99999").with(sebagai(SITI)))
                .andExpect(status().isNotFound());
    }

    @Test
    void tambahAnakValidMenjadiAnakAktif() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/app/anak").with(sebagai(SITI)).with(csrf()).session(session)
                        .param("nama", "  Citra  ").param("tanggalLahir", "2025-06-01").param("jenisKelamin", "PEREMPUAN"))
                .andExpect(redirectedUrl("/app/anak"))
                .andExpect(flash().attribute("pesanSukses", "Data anak berhasil ditambahkan."));
        segarkan();
        Anak citra = anakRepository.findByOrangTuaEmailOrderByIdAsc(SITI).get(2);
        assertEquals("Citra", citra.getNama());
        assertEquals(citra.getId(), session.getAttribute(AnakAktifResolver.KUNCI_SESSION));
    }

    @Test
    void tanggalLahirMasaDepanDanLebih60BulanDitolak() throws Exception {
        mvc.perform(post("/app/anak").with(sebagai(SITI)).with(csrf())
                        .param("nama", "Citra").param("tanggalLahir", LocalDate.now().plusDays(3).toString())
                        .param("jenisKelamin", "PEREMPUAN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tanggal lahir tidak boleh di masa depan.")))
                .andExpect(content().string(containsString("modal-overlay show")));
        mvc.perform(post("/app/anak").with(sebagai(SITI)).with(csrf())
                        .param("nama", "").param("tanggalLahir", "2019-01-01").param("jenisKelamin", "PEREMPUAN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Usia anak maksimal 60 bulan")))
                .andExpect(content().string(containsString("Nama anak wajib diisi.")));
        assertEquals(2, anakRepository.findByOrangTuaEmailOrderByIdAsc(SITI).size());
    }

    @Test
    void ubahAnakSendiri() throws Exception {
        mvc.perform(post("/app/anak/{id}", bima.getId()).with(sebagai(SITI)).with(csrf())
                        .param("nama", "Bima Sakti").param("tanggalLahir", "2023-05-10").param("jenisKelamin", "LAKI_LAKI"))
                .andExpect(redirectedUrl("/app/anak"));
        segarkan();
        assertEquals("Bima Sakti", anakRepository.findById(bima.getId()).orElseThrow().getNama());
    }

    @Test
    void hapusAnakSendiriIkutMenghapusPengukuran() throws Exception {
        mvc.perform(post("/app/anak/{id}/hapus", aisyah.getId()).with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/anak"))
                .andExpect(flash().attribute("pesanSukses", "Data anak dihapus."));
        segarkan();
        assertTrue(anakRepository.findById(aisyah.getId()).isEmpty());
        assertEquals(0L, em.createQuery("select count(p) from Pengukuran p", Long.class).getSingleResult());
    }

    @Test
    void gantiAnakAktifKembaliKeHalamanAsalLokal() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/app/anak/aktif").param("anakId", bima.getId().toString()).session(session)
                        .header("Referer", "http://localhost/app/beranda").with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/beranda"));
        assertEquals(bima.getId(), session.getAttribute(AnakAktifResolver.KUNCI_SESSION));

        mvc.perform(post("/app/anak/aktif").param("anakId", bima.getId().toString()).session(session)
                        .header("Referer", "https://situs-lain.example/app/beranda").with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/beranda"));
        mvc.perform(post("/app/anak/aktif").param("anakId", bima.getId().toString()).session(session)
                        .header("Referer", "https://situs-lain.example/jahat").with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/anak"));
    }

    @Test
    void topbarMenampilkanDropdownAnakAktif() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AnakAktifResolver.KUNCI_SESSION, bima.getId());
        mvc.perform(get("/app/beranda").with(sebagai(SITI)).session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("anakAktif", bima))
                .andExpect(content().string(containsString("name=\"anakId\"")))
                .andExpect(content().string(not(containsString("Belum ada data anak"))));
    }

    @Test
    void berandaTanpaAnakMenampilkanAjakanTambah() throws Exception {
        mvc.perform(get("/app/beranda").with(sebagai("kosong@nutriku.id")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tambah Data Anak")));
    }

    @Test
    void adminTidakBolehMembukaDataAnak() throws Exception {
        mvc.perform(get("/app/anak").with(user("kader@nutriku.id").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }
}
