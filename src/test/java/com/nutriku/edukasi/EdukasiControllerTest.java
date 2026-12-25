package com.nutriku.edukasi;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.edukasi.dto.QuizSesi;
import com.nutriku.edukasi.entity.HasilQuiz;
import com.nutriku.edukasi.entity.Modul;
import com.nutriku.edukasi.entity.Soal;
import com.nutriku.edukasi.repository.HasilQuizRepository;
import com.nutriku.edukasi.repository.ModulRepository;
import com.nutriku.edukasi.repository.ProgresBelajarRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC Tahap 8: daftar modul, alur quiz sampai hasil tersimpan, dan hak akses.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EdukasiControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String DEWI = "ibu.dewi@nutriku.id";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ModulRepository modulRepository;
    @Autowired
    private HasilQuizRepository hasilQuizRepository;
    @Autowired
    private ProgresBelajarRepository progresRepository;
    @Autowired
    private EntityManager em;

    private OrangTua siti;
    private OrangTua dewi;
    private Modul stunting;
    private Modul asi;

    @BeforeEach
    void isiData() {
        siti = userRepository.save(new OrangTua("Siti Rahma", SITI, "x", "0812", StatusPengguna.KEDUANYA, "RW 05", "05"));
        dewi = userRepository.save(new OrangTua("Ibu Dewi", DEWI, "x", "0813", StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07"));

        stunting = new Modul("Mengenal Stunting", "Stunting", "Penyebab dan pencegahan stunting.", 4);
        stunting.perbaruiMateri("https://www.youtube.com/watch?v=dQw4w9WgXcQ", "Kurang gizi kronis\nDi bawah -2 SD");
        stunting.getQuiz().tambahSoal(new Soal("Batas stunting TB/U?", "Di bawah -2 SD", "Di atas 0 SD", "0 sampai +1 SD", 'A', "Menurut WHO di bawah -2 SD."));
        stunting.getQuiz().tambahSoal(new Soal("Periode emas disebut?", "500 HPK", "1000 HPK", "2000 HPK", 'B', "1000 Hari Pertama Kehidupan."));
        modulRepository.save(stunting);

        asi = new Modul("Pentingnya ASI Eksklusif", "ASI", "Manfaat ASI 6 bulan pertama.", 3);
        asi.perbaruiMateri(null, "ASI memenuhi kebutuhan bayi");
        modulRepository.save(asi);
        em.flush();
    }

    private static RequestPostProcessor sebagai(String email) {
        return user(email).roles("ORANG_TUA");
    }

    @Test
    void daftarMenampilkanSemuaModulDanProgresNol() throws Exception {
        mvc.perform(get("/app/edukasi").with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mengenal Stunting")))
                .andExpect(content().string(containsString("Pentingnya ASI Eksklusif")))
                .andExpect(content().string(containsString("0/2")));
    }

    @Test
    void pencarianMenyaringModul() throws Exception {
        mvc.perform(get("/app/edukasi").param("cari", "asi").with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pentingnya ASI Eksklusif")))
                .andExpect(content().string(not(containsString("Mengenal Stunting"))));
    }

    @Test
    void detailModulMenampilkanVideoPoinDanTombolQuiz() throws Exception {
        mvc.perform(get("/app/edukasi/{id}", stunting.getId()).with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("https://www.youtube.com/embed/dQw4w9WgXcQ")))
                .andExpect(content().string(containsString("Kurang gizi kronis")))
                .andExpect(content().string(containsString("Mulai Quiz Singkat (2 Soal)")));
    }

    @Test
    void modulTanpaSoalTidakBisaMulaiQuiz() throws Exception {
        mvc.perform(post("/app/edukasi/{id}/quiz", asi.getId()).with(sebagai(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/edukasi/" + asi.getId()))
                .andExpect(flash().attributeExists("pesanGagal"));
    }

    @Test
    void alurQuizLengkapMenyimpanHasilDanMenandaiModulSelesai() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/app/edukasi/{id}/quiz", stunting.getId()).with(sebagai(SITI)).with(csrf()).session(session))
                .andExpect(redirectedUrl("/app/edukasi/quiz"));

        mvc.perform(get("/app/edukasi/quiz").with(sebagai(SITI)).session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Batas stunting TB/U?")))
                .andExpect(content().string(containsString("Soal 1 dari 2")));

        // Periksa tanpa memilih jawaban ditolak
        mvc.perform(post("/app/edukasi/quiz/periksa").with(sebagai(SITI)).with(csrf()).session(session))
                .andExpect(redirectedUrl("/app/edukasi/quiz"))
                .andExpect(flash().attribute("pesanGagal", "Pilih salah satu jawaban terlebih dahulu."));

        mvc.perform(post("/app/edukasi/quiz/periksa").param("jawaban", "A").with(sebagai(SITI)).with(csrf()).session(session))
                .andExpect(redirectedUrl("/app/edukasi/quiz"));
        mvc.perform(get("/app/edukasi/quiz").with(sebagai(SITI)).session(session))
                .andExpect(content().string(containsString("Menurut WHO di bawah -2 SD.")))
                .andExpect(content().string(containsString("Jawaban benar!")));

        mvc.perform(post("/app/edukasi/quiz/lanjut").with(sebagai(SITI)).with(csrf()).session(session))
                .andExpect(redirectedUrl("/app/edukasi/quiz"));
        mvc.perform(post("/app/edukasi/quiz/periksa").param("jawaban", "C").with(sebagai(SITI)).with(csrf()).session(session));
        MvcResult hasilAkhir = mvc.perform(post("/app/edukasi/quiz/lanjut").with(sebagai(SITI)).with(csrf()).session(session))
                .andExpect(redirectedUrlPattern("/app/edukasi/hasil/*"))
                .andReturn();
        assertNull(session.getAttribute(QuizSesi.KUNCI_SESSION));

        List<HasilQuiz> semuaHasil = hasilQuizRepository.findAll();
        assertEquals(1, semuaHasil.size());
        assertEquals(50, semuaHasil.get(0).getSkor());
        assertEquals(List.of(stunting.getId()), progresRepository.idModulSelesai(SITI));

        mvc.perform(get(hasilAkhir.getResponse().getRedirectedUrl()).with(sebagai(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Skor Anda: 50")));
        mvc.perform(get("/app/edukasi").param("tab", "selesai").with(sebagai(SITI)))
                .andExpect(content().string(containsString("Mengenal Stunting")))
                .andExpect(content().string(not(containsString("Pentingnya ASI Eksklusif"))))
                .andExpect(content().string(containsString("1/2")));
    }

    @Test
    void hasilQuizOrangLainDitolak() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/app/edukasi/{id}/quiz", stunting.getId()).with(sebagai(SITI)).with(csrf()).session(session));
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/app/edukasi/quiz/periksa").param("jawaban", "A").with(sebagai(SITI)).with(csrf()).session(session));
            mvc.perform(post("/app/edukasi/quiz/lanjut").with(sebagai(SITI)).with(csrf()).session(session));
        }
        Long idHasil = hasilQuizRepository.findAll().get(0).getId();
        mvc.perform(get("/app/edukasi/hasil/{id}", idHasil).with(sebagai(DEWI)))
                .andExpect(status().isForbidden());
    }

    @Test
    void halamanQuizTanpaQuizBerjalanKembaliKeDaftar() throws Exception {
        mvc.perform(get("/app/edukasi/quiz").with(sebagai(SITI)))
                .andExpect(redirectedUrl("/app/edukasi"));
    }

    @Test
    void adminTidakBisaMembukaHalamanOrangTua() throws Exception {
        mvc.perform(get("/app/edukasi").with(user("kader@nutriku.id").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void orangTuaTidakBisaMembukaKelolaKonten() throws Exception {
        mvc.perform(get("/admin/konten/modul").with(sebagai(SITI)))
                .andExpect(status().isForbidden());
    }

    @Test
    void modulTidakAdaMenghasilkan404() throws Exception {
        mvc.perform(get("/app/edukasi/{id}", 99999).with(sebagai(SITI)))
                .andExpect(status().isNotFound());
        assertTrue(dewi.getId() != null);
    }
}
