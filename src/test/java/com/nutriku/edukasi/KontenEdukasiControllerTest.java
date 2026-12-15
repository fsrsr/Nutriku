package com.nutriku.edukasi;

import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.edukasi.entity.Modul;
import com.nutriku.edukasi.entity.ProgresBelajar;
import com.nutriku.edukasi.entity.Soal;
import com.nutriku.edukasi.repository.ModulRepository;
import com.nutriku.edukasi.repository.ProgresBelajarRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC Tahap 8 bagian admin: tambah, edit, hapus modul dan soal.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KontenEdukasiControllerTest {

    private static final String KADER = "kader.margasari@nutriku.id";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ModulRepository modulRepository;
    @Autowired
    private ProgresBelajarRepository progresRepository;
    @Autowired
    private EntityManager em;

    private Modul modul;
    private OrangTua siti;

    @BeforeEach
    void isiData() {
        userRepository.save(new Admin("Kader Margasari", KADER, "x", "0812", "Margasari"));
        siti = userRepository.save(new OrangTua("Siti Rahma", "siti.rahma@nutriku.id", "x", "0812",
                StatusPengguna.KEDUANYA, "RW 05", "05"));
        modul = new Modul("Mengenal Stunting", "Stunting", "Ringkasan", 4);
        modul.perbaruiMateri(null, "Poin satu");
        modul.getQuiz().tambahSoal(new Soal("Pertanyaan lama?", "A1", "B1", "C1", 'A', "Pembahasan lama."));
        modulRepository.save(modul);
        em.flush();
    }

    private static RequestPostProcessor admin() {
        return user(KADER).roles("ADMIN");
    }

    private void segarkan() {
        em.flush();
        em.clear();
    }

    @Test
    void menuKelolaKontenMembukaTabModul() throws Exception {
        mvc.perform(get("/admin/konten").with(admin())).andExpect(redirectedUrl("/admin/konten/modul"));
        mvc.perform(get("/admin/konten/modul").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mengenal Stunting")))
                .andExpect(content().string(containsString("1 poin")));
    }

    @Test
    void tambahModulDenganGambar() throws Exception {
        MockMultipartFile gambar = new MockMultipartFile("gambar", "mpasi.png", "image/png", new byte[]{1, 2, 3});
        mvc.perform(multipart("/admin/konten/modul").file(gambar).with(admin()).with(csrf())
                        .param("judul", "MPASI yang Bergizi").param("kategori", "MPASI")
                        .param("ringkasan", "Panduan MPASI.").param("durasiMenit", "5")
                        .param("urlYoutube", "https://youtu.be/dQw4w9WgXcQ").param("poin", "Mulai 6 bulan\nTekstur bertahap"))
                .andExpect(redirectedUrl("/admin/konten/modul"));
        segarkan();
        Modul baru = modulRepository.findAllByOrderByIdAsc().get(1);
        assertEquals("MPASI yang Bergizi", baru.getJudul());
        assertEquals(2, baru.getJumlahMateri());
        assertTrue(baru.getGambarPath().startsWith("modul/"));
    }

    @Test
    void tambahModulTidakValidTetapDiModal() throws Exception {
        mvc.perform(multipart("/admin/konten/modul").with(admin()).with(csrf())
                        .param("judul", "").param("kategori", "MPASI").param("ringkasan", "R")
                        .param("durasiMenit", "5").param("urlYoutube", "https://google.com").param("poin", "P"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("modulForm", "judul", "urlYoutubeValid"));
        assertEquals(1, modulRepository.count());
    }

    @Test
    void ubahModul() throws Exception {
        mvc.perform(multipart("/admin/konten/modul/{id}", modul.getId()).with(admin()).with(csrf())
                        .param("judul", "Stunting Itu Apa").param("kategori", "Stunting").param("ringkasan", "Baru")
                        .param("durasiMenit", "6").param("urlYoutube", "").param("poin", "Satu\nDua"))
                .andExpect(redirectedUrl("/admin/konten/modul"));
        segarkan();
        Modul diubah = modulRepository.findById(modul.getId()).orElseThrow();
        assertEquals("Stunting Itu Apa", diubah.getJudul());
        assertEquals(2, diubah.getTeks().orElseThrow().getPoin().size());
    }

    @Test
    void hapusModulIkutMenghapusProgres() throws Exception {
        ProgresBelajar progres = new ProgresBelajar(siti, modul);
        progres.tandaiSelesai(LocalDate.of(2026, 12, 1));
        progresRepository.save(progres);
        em.flush();

        mvc.perform(post("/admin/konten/modul/{id}/hapus", modul.getId()).with(admin()).with(csrf()))
                .andExpect(redirectedUrl("/admin/konten/modul"));
        segarkan();
        assertEquals(0, modulRepository.count());
        assertEquals(0, progresRepository.count());
    }

    @Test
    void tambahDanUbahSoal() throws Exception {
        mvc.perform(post("/admin/konten/soal").with(admin()).with(csrf())
                        .param("modulId", modul.getId().toString()).param("pertanyaan", "Soal baru?")
                        .param("pilihanA", "A1").param("pilihanB", "B1").param("pilihanC", "C1").param("pilihanD", "D1")
                        .param("kunci", "D").param("pembahasan", "Karena D."))
                .andExpect(redirectedUrl("/admin/konten/soal"));
        segarkan();
        Modul dimuat = modulRepository.findById(modul.getId()).orElseThrow();
        assertEquals(2, dimuat.getQuiz().getJumlahSoal());

        Long idSoalLama = dimuat.getQuiz().getSoalList().get(0).getId();
        mvc.perform(post("/admin/konten/soal/{id}", idSoalLama).with(admin()).with(csrf())
                        .param("modulId", modul.getId().toString()).param("pertanyaan", "Pertanyaan diubah?")
                        .param("pilihanA", "A1").param("pilihanB", "B1").param("pilihanC", "C1")
                        .param("kunci", "C").param("pembahasan", "Karena C."))
                .andExpect(redirectedUrl("/admin/konten/soal"));
        segarkan();
        mvc.perform(get("/admin/konten/soal").with(admin()))
                .andExpect(content().string(containsString("Pertanyaan diubah?")))
                .andExpect(content().string(containsString("C. C1")));
    }

    @Test
    void kunciDTanpaPilihanDDitolak() throws Exception {
        mvc.perform(post("/admin/konten/soal").with(admin()).with(csrf())
                        .param("modulId", modul.getId().toString()).param("pertanyaan", "Soal?")
                        .param("pilihanA", "A1").param("pilihanB", "B1").param("pilihanC", "C1")
                        .param("kunci", "D").param("pembahasan", "P"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("soalForm", "kunciSesuaiPilihan"));
    }

    @Test
    void hapusSoal() throws Exception {
        Long idSoal = modul.getQuiz().getSoalList().get(0).getId();
        mvc.perform(post("/admin/konten/soal/{id}/hapus", idSoal).with(admin()).with(csrf()))
                .andExpect(redirectedUrl("/admin/konten/soal"));
        segarkan();
        assertEquals(0, modulRepository.findById(modul.getId()).orElseThrow().getQuiz().getJumlahSoal());
    }
}
