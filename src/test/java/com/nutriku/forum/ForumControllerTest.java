package com.nutriku.forum;

import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.forum.entity.KategoriForum;
import com.nutriku.forum.entity.Komentar;
import com.nutriku.forum.entity.Postingan;
import com.nutriku.forum.repository.KomentarRepository;
import com.nutriku.forum.repository.PostinganRepository;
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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC Tahap 9: daftar, filter, buat, komentar, suka, hapus, dan hak akses forum.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ForumControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String DEWI = "ibu.dewi@nutriku.id";
    private static final String KADER = "kader.margasari@nutriku.id";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PostinganRepository postinganRepository;
    @Autowired
    private KomentarRepository komentarRepository;
    @Autowired
    private EntityManager em;

    private Long idMpasi;
    private Long idResep;
    private Long idKomentarDewi;

    @BeforeEach
    void isiData() {
        OrangTua siti = userRepository.save(new OrangTua("Siti Rahma", SITI, "x", "0812",
                StatusPengguna.KEDUANYA, "RW 05", "05"));
        OrangTua dewi = userRepository.save(new OrangTua("Ibu Dewi", DEWI, "x", "0813",
                StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07"));
        userRepository.save(new Admin("Kader Margasari", KADER, "x", "0814", "Margasari"));

        Postingan mpasi = new Postingan(siti, "Tips ikan kembung", KategoriForum.MPASI, "Bagaimana agar tidak amis?");
        Komentar komentar = new Komentar(dewi, "Lumuri jeruk nipis.");
        mpasi.tambahKomentar(komentar);
        mpasi.sukaiOleh(dewi);
        idMpasi = postinganRepository.save(mpasi).getId();
        idResep = postinganRepository.save(new Postingan(dewi, "Resep telur kukus", KategoriForum.RESEP,
                "Kukus 12 menit.")).getId();
        em.flush();
        idKomentarDewi = komentar.getId();
        em.clear();
    }

    private static RequestPostProcessor ortu(String email) {
        return user(email).roles("ORANG_TUA");
    }

    private static RequestPostProcessor admin() {
        return user(KADER).roles("ADMIN");
    }

    /** Meniru batas transaksi antar request, karena test memakai satu transaksi. */
    private void sinkronkan() {
        em.flush();
        em.clear();
    }

    @Test
    void daftarUrutTerbaruDanPopulerUrutSuka() throws Exception {
        mvc.perform(get("/app/forum").with(ortu(SITI)))
                .andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("Resep telur kukus", "Tips ikan kembung")))
                .andExpect(content().string(containsString("1 Komentar")));
        mvc.perform(get("/app/forum").param("tab", "populer").with(ortu(SITI)))
                .andExpect(content().string(stringContainsInOrder("Tips ikan kembung", "Resep telur kukus")));
    }

    @Test
    void filterKategoriDanPencarianJudul() throws Exception {
        mvc.perform(get("/app/forum").param("kategori", "RESEP").with(ortu(SITI)))
                .andExpect(content().string(containsString("Resep telur kukus")))
                .andExpect(content().string(not(containsString("Tips ikan kembung"))));
        mvc.perform(get("/app/forum").param("q", "IKAN").with(ortu(SITI)))
                .andExpect(content().string(containsString("Tips ikan kembung")))
                .andExpect(content().string(not(containsString("Resep telur kukus"))));
    }

    @Test
    void buatDiskusiTersimpanDanIsinyaAmanDariHtml() throws Exception {
        String url = mvc.perform(post("/app/forum").param("judul", " Anak susah makan ").param("kategori", "NUTRISI")
                        .param("isi", "<script>alert(1)</script>").with(ortu(SITI)).with(csrf()))
                .andExpect(redirectedUrlPattern("/app/forum/*"))
                .andReturn().getResponse().getRedirectedUrl();
        sinkronkan();
        mvc.perform(get(url).with(ortu(DEWI)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Anak susah makan")))
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)")))
                .andExpect(content().string(not(containsString("<script>alert(1)"))));
    }

    @Test
    void buatDiskusiKosongDitolak() throws Exception {
        mvc.perform(post("/app/forum").param("judul", " ").param("kategori", "MPASI").param("isi", "")
                        .with(ortu(SITI)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Judul wajib diisi.")))
                .andExpect(content().string(containsString("Isi diskusi wajib diisi.")));
        assertEquals(2, postinganRepository.count());
    }

    @Test
    void komentarTersimpanDanKomentarKosongDitolak() throws Exception {
        mvc.perform(post("/app/forum/{id}/komentar", idResep).param("isi", "Terima kasih Bun")
                        .with(ortu(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/forum/" + idResep));
        sinkronkan();
        mvc.perform(get("/app/forum/{id}", idResep).with(ortu(SITI)))
                .andExpect(content().string(containsString("Terima kasih Bun")))
                .andExpect(content().string(containsString("Komentar (1)")));
        mvc.perform(post("/app/forum/{id}/komentar", idResep).param("isi", "  ").with(ortu(SITI)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Komentar wajib diisi.")));
    }

    @Test
    void sukaPostinganToggleDanKembaliKeDaftarDenganFilter() throws Exception {
        mvc.perform(post("/app/forum/{id}/suka", idResep).param("dariDaftar", "true").param("tab", "populer")
                        .param("q", "").with(ortu(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/forum?tab=populer#diskusi-" + idResep));
        sinkronkan();
        assertEquals(1, postinganRepository.findById(idResep).orElseThrow().getJumlahSuka());

        mvc.perform(post("/app/forum/{id}/suka", idResep).with(ortu(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/forum/" + idResep));
        sinkronkan();
        assertEquals(0, postinganRepository.findById(idResep).orElseThrow().getJumlahSuka());
    }

    @Test
    void penulisBisaMembalasDanMenyukaiDiskusinyaSendiri() throws Exception {
        mvc.perform(post("/app/forum/{id}/komentar", idMpasi).param("isi", "Makasih sarannya")
                        .with(ortu(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/forum/" + idMpasi));
        sinkronkan();
        mvc.perform(post("/app/forum/{id}/suka", idMpasi).with(ortu(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/forum/" + idMpasi));
        sinkronkan();
        Postingan mpasi = postinganRepository.findById(idMpasi).orElseThrow();
        assertEquals(2, mpasi.getJumlahKomentar());
        assertEquals(2, mpasi.getJumlahSuka());
    }

    @Test
    void sukaKomentar() throws Exception {
        mvc.perform(post("/app/forum/komentar/{id}/suka", idKomentarDewi).with(ortu(SITI)).with(csrf()))
                .andExpect(redirectedUrl("/app/forum/" + idMpasi + "#komentar-" + idKomentarDewi));
        sinkronkan();
        assertEquals(1, komentarRepository.findById(idKomentarDewi).orElseThrow().getJumlahSuka());
    }

    @Test
    void hapusTulisanOrangLainDitolak() throws Exception {
        mvc.perform(post("/app/forum/{id}/hapus", idMpasi).with(ortu(DEWI)).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/app/forum/komentar/{id}/hapus", idKomentarDewi).with(ortu(SITI)).with(csrf()))
                .andExpect(status().isForbidden());
        sinkronkan();
        assertTrue(postinganRepository.existsById(idMpasi));
        assertTrue(komentarRepository.existsById(idKomentarDewi));
    }

    @Test
    void penulisMenghapusKomentarnyaSendiri() throws Exception {
        mvc.perform(post("/app/forum/komentar/{id}/hapus", idKomentarDewi).with(ortu(DEWI)).with(csrf()))
                .andExpect(redirectedUrl("/app/forum/" + idMpasi));
        sinkronkan();
        assertFalse(komentarRepository.existsById(idKomentarDewi));
        assertTrue(postinganRepository.existsById(idMpasi));
    }

    @Test
    void adminMemoderasiTetapiTidakMenulis() throws Exception {
        mvc.perform(get("/app/forum").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Buat Diskusi"))));
        mvc.perform(post("/app/forum/{id}/komentar", idMpasi).param("isi", "Halo").with(admin()).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/app/forum/{id}/hapus", idMpasi).with(admin()).with(csrf()))
                .andExpect(redirectedUrl("/app/forum"));
        sinkronkan();
        assertFalse(postinganRepository.existsById(idMpasi));
        assertFalse(komentarRepository.existsById(idKomentarDewi));
    }

    @Test
    void diskusiTidakAdaMenjadi404DanPengunjungHarusLogin() throws Exception {
        mvc.perform(get("/app/forum/{id}", 999999L).with(ortu(SITI))).andExpect(status().isNotFound());
        mvc.perform(get("/app/forum")).andExpect(status().is3xxRedirection());
    }
}
