package com.nutriku.common;

import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Test MVC Tahap 0: landing publik, aset statis, proteksi URL, layout aplikasi, dan halaman error.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(HalamanPublikTest.ControllerUji.class)
class HalamanPublikTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void landingBisaDiaksesTanpaLogin() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/landing"))
                .andExpect(content().string(containsString("Cegah stunting, penuhi nutrisimu")))
                .andExpect(content().string(containsString("/css/nutriku.css")))
                .andExpect(content().string(containsString("href=\"/register\"")));
    }

    @Test
    void landingProfilTestTidakMenampilkanTombolDemo() throws Exception {
        mvc.perform(get("/"))
                .andExpect(content().string(not(containsString("Coba Demo Kader"))))
                .andExpect(content().string(containsString("Masuk sebagai Kader")));
    }

    @Test
    void asetStatisPublik() throws Exception {
        mvc.perform(get("/css/nutriku.css")).andExpect(status().isOk());
        mvc.perform(get("/js/app.js")).andExpect(status().isOk());
        mvc.perform(get("/img/logo.svg")).andExpect(status().isOk());
    }

    @Test
    void halamanAppWajibLogin() throws Exception {
        mvc.perform(get("/app/beranda"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "siti.rahma@nutriku.id", roles = "ORANG_TUA")
    void layoutAppOrangTuaMenampilkanSidebarDanChatbot() throws Exception {
        mvc.perform(get("/uji/layout-app"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Catatan Pengukuran")))
                .andExpect(content().string(containsString("nav-item active")))
                .andExpect(content().string(containsString("chatbot-wrapper")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(not(containsString("Kelola Konten"))))
                .andExpect(content().string(containsString("Isi uji layout")));
    }

    @Test
    @WithMockUser(username = "kader.margasari@nutriku.id", roles = "ADMIN")
    void layoutAppAdminTanpaChatbot() throws Exception {
        mvc.perform(get("/uji/layout-app"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kelola Konten")))
                .andExpect(content().string(containsString("Pantau Anak Berisiko")))
                .andExpect(content().string(not(containsString("chatbot-wrapper"))))
                .andExpect(content().string(not(containsString("href=\"/app/pengukuran\""))));
    }

    @Test
    @WithMockUser
    void dataTidakDitemukanMenampilkanHalaman404() throws Exception {
        mvc.perform(get("/uji/tidak-ada"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"))
                .andExpect(content().string(containsString("Anak dengan id 99 tidak ditemukan")));
    }

    @Test
    @WithMockUser
    void aksesDitolakMenampilkanHalaman403() throws Exception {
        mvc.perform(get("/uji/ditolak"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
    }

    /** Controller khusus test untuk merender layout aplikasi dan memicu exception. */
    @Controller
    static class ControllerUji {

        @GetMapping("/uji/layout-app")
        String layoutApp(Model model) {
            model.addAttribute("activePage", "pengukuran");
            model.addAttribute("judulHalaman", "Catatan Pengukuran");
            return "uji/layout-app";
        }

        @GetMapping("/uji/tidak-ada")
        String tidakAda() {
            throw new DataTidakDitemukanException("Anak", 99);
        }

        @GetMapping("/uji/ditolak")
        String ditolak() {
            throw new AksesDitolakException();
        }
    }
}
