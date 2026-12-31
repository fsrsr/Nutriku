package com.nutriku.auth;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.auth.service.PengirimOtp;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC halaman profil: data diri, ganti kata sandi, dan ganti email dengan OTP.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProfilControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String DEWI = "ibu.dewi@nutriku.id";
    private static final String SANDI = "rahasia1";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private EntityManager em;

    @MockitoBean
    private PengirimOtp pengirimOtp;

    @BeforeEach
    void isiData() {
        String hash = encoder.encode(SANDI);
        userRepository.save(new OrangTua("Siti Rahma", SITI, hash, "081234567801",
                StatusPengguna.KEDUANYA, "Jl. Saturnus, RW 05", "05"));
        userRepository.save(new OrangTua("Ibu Dewi", DEWI, hash, "081234567803",
                StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07"));
        em.flush();
    }

    private RequestPostProcessor siti() {
        return user(SITI).roles("ORANG_TUA");
    }

    private OrangTua muatUlang(String email) {
        em.flush();
        em.clear();
        return (OrangTua) userRepository.findByEmail(email).orElseThrow();
    }

    @Test
    void halamanProfilMenampilkanDataSendiri() throws Exception {
        mvc.perform(get("/app/profil").with(siti()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Siti Rahma")))
                .andExpect(content().string(containsString("Jl. Saturnus, RW 05")))
                .andExpect(content().string(containsString(SITI)));
    }

    @Test
    void simpanProfilMengubahDataDanBeratBadanIbu() throws Exception {
        mvc.perform(post("/app/profil").with(siti()).with(csrf())
                        .param("nama", "Siti Rahmawati")
                        .param("noHp", "081299998888")
                        .param("alamat", "Jl. Merkurius, RW 7")
                        .param("statusPengguna", "IBU_MENYUSUI")
                        .param("beratBadanIbu", "56.5"))
                .andExpect(redirectedUrl("/app/profil"))
                .andExpect(flash().attribute("pesanSukses", "Profil berhasil diperbarui."));

        OrangTua siti = muatUlang(SITI);
        assertEquals("Siti Rahmawati", siti.getNama());
        assertEquals("07", siti.getRw());
        assertEquals(StatusPengguna.IBU_MENYUSUI, siti.getStatusPengguna());
        assertEquals(56.5, siti.getBeratBadanIbu());
    }

    @Test
    void beratBadanIbuDiLuarBatasDitolak() throws Exception {
        mvc.perform(post("/app/profil").with(siti()).with(csrf())
                        .param("nama", "Siti Rahma")
                        .param("noHp", "081234567801")
                        .param("alamat", "RW 05")
                        .param("statusPengguna", "KEDUANYA")
                        .param("beratBadanIbu", "200"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("profilEditForm", "beratBadanIbu"))
                .andExpect(content().string(containsString("Berat badan ibu antara 30 sampai 150 kg.")));
        assertEquals(null, muatUlang(SITI).getBeratBadanIbu());
    }

    @Test
    void gantiSandiDenganSandiLamaSalahDitolak() throws Exception {
        mvc.perform(post("/app/profil/sandi").with(siti()).with(csrf())
                        .param("sandiSaatIni", "salah123")
                        .param("sandiBaru", "baru1234")
                        .param("ulangiSandiBaru", "baru1234"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kata sandi lama salah.")));
        assertTrue(encoder.matches(SANDI, muatUlang(SITI).getPasswordHash()));
    }

    @Test
    void gantiSandiBerhasil() throws Exception {
        mvc.perform(post("/app/profil/sandi").with(siti()).with(csrf())
                        .param("sandiSaatIni", SANDI)
                        .param("sandiBaru", "baru1234")
                        .param("ulangiSandiBaru", "baru1234"))
                .andExpect(redirectedUrl("/app/profil"))
                .andExpect(flash().attribute("pesanSukses", "Kata sandi berhasil diganti."));
        assertTrue(encoder.matches("baru1234", muatUlang(SITI).getPasswordHash()));
    }

    @Test
    void gantiEmailKeEmailYangSudahDipakaiDitolak() throws Exception {
        mvc.perform(post("/app/profil/email").with(siti()).with(csrf())
                        .param("emailBaru", DEWI)
                        .param("sandiSaatIni", SANDI))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Email sudah dipakai akun lain.")));
    }

    @Test
    void gantiEmailDenganOtpSalahTidakMengubahEmail() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/app/profil/email").with(siti()).with(csrf()).session(session)
                        .param("emailBaru", "siti.baru@nutriku.id")
                        .param("sandiSaatIni", SANDI))
                .andExpect(redirectedUrl("/app/profil"));

        mvc.perform(post("/app/profil/email/verifikasi").with(siti()).with(csrf()).session(session)
                        .param("kode", "000000"))
                .andExpect(redirectedUrl("/app/profil"))
                .andExpect(flash().attribute("errorOtp", containsString("Kode OTP salah")));
        assertEquals("Siti Rahma", muatUlang(SITI).getNama());
    }

    @Test
    void gantiEmailDenganOtpBenarMengubahEmailDanSesi() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/app/profil/email").with(siti()).with(csrf()).session(session)
                        .param("emailBaru", "Siti.Baru@Nutriku.id")
                        .param("sandiSaatIni", SANDI))
                .andExpect(redirectedUrl("/app/profil"));
        ArgumentCaptor<String> kode = ArgumentCaptor.forClass(String.class);
        verify(pengirimOtp).kirim(eq("siti.baru@nutriku.id"), kode.capture());

        mvc.perform(post("/app/profil/email/verifikasi").with(siti()).with(csrf()).session(session)
                        .param("kode", kode.getValue()))
                .andExpect(redirectedUrl("/app/profil"))
                .andExpect(flash().attribute("pesanSukses", containsString("siti.baru@nutriku.id")));

        assertEquals("Siti Rahma", muatUlang("siti.baru@nutriku.id").getNama());
        SecurityContext konteks = (SecurityContext) session.getAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertEquals("siti.baru@nutriku.id", konteks.getAuthentication().getName());
    }

    @Test
    void adminDitolak() throws Exception {
        mvc.perform(get("/app/profil").with(user("kader@nutriku.id").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void tanpaLoginDiarahkanKeLogin() throws Exception {
        mvc.perform(get("/app/profil"))
                .andExpect(redirectedUrlPattern("**/login"));
    }
}
