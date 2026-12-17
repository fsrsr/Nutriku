package com.nutriku.auth;

import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.entity.User;
import com.nutriku.auth.repository.OtpVerifikasiRepository;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.auth.service.PengirimOtp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Test MVC Tahap 1: registrasi 3 langkah, login dengan peran, dan pembatasan akses per peran.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    private static final String SANDI = "nutriku123";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OtpVerifikasiRepository otpRepository;

    @Autowired
    private PasswordEncoder encoder;

    @MockitoBean
    private PengirimOtp pengirimOtp;

    @BeforeEach
    void isiPengguna() {
        String hash = encoder.encode(SANDI);
        userRepository.save(new OrangTua("Siti Rahma", "siti.rahma@nutriku.id", hash, "081234567801",
                StatusPengguna.KEDUANYA, "RW 05", "05"));
        userRepository.save(new Admin("Kader Margasari", "kader.margasari@nutriku.id", hash, "081200000001",
                "Kelurahan Margasari"));
    }

    /** Menjalankan langkah 1 dan 2, lalu mengembalikan kode OTP yang "dikirim". */
    private String daftarSampaiOtp(MockHttpSession session, String email) throws Exception {
        mvc.perform(post("/register").session(session).with(csrf())
                        .param("nama", "Ani Lestari")
                        .param("email", email)
                        .param("kataSandi", "rahasia1")
                        .param("konfirmasiKataSandi", "rahasia1"))
                .andExpect(redirectedUrl("/register/profil"));
        mvc.perform(post("/register/profil").session(session).with(csrf())
                        .param("statusPengguna", "IBU_MENYUSUI")
                        .param("noHp", "081298765432")
                        .param("alamat", "Jl. Merkurius, RW 7 Margasari"))
                .andExpect(redirectedUrl("/register/otp"));
        ArgumentCaptor<String> kode = ArgumentCaptor.forClass(String.class);
        verify(pengirimOtp).kirim(eq(email.toLowerCase()), kode.capture());
        return kode.getValue();
    }

    @Test
    void registrasiSuksesMembuatAkunOrangTua() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String kode = daftarSampaiOtp(session, "Ani.Lestari@Contoh.id");
        assertEquals(6, kode.length());

        mvc.perform(get("/register/otp").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ani.lestari@contoh.id")));

        mvc.perform(post("/register/otp").session(session).with(csrf()).param("kode", kode))
                .andExpect(redirectedUrl("/register/berhasil"))
                .andExpect(flash().attribute("namaTerdaftar", "Ani Lestari"));

        User baru = userRepository.findByEmail("ani.lestari@contoh.id").orElseThrow();
        OrangTua ot = assertInstanceOf(OrangTua.class, baru);
        assertEquals(StatusPengguna.IBU_MENYUSUI, ot.getStatusPengguna());
        assertEquals("07", ot.getRw());
        assertTrue(encoder.matches("rahasia1", ot.getPasswordHash()));
        assertTrue(otpRepository.findFirstByEmailOrderByIdDesc("ani.lestari@contoh.id").orElseThrow().isTerpakai());
        assertEquals(null, session.getAttribute("dataRegistrasi"));
    }

    @Test
    void emailDuplikatDitolakDiLangkahSatu() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("nama", "Siti Lain")
                        .param("email", "SITI.RAHMA@nutriku.id")
                        .param("kataSandi", "rahasia1")
                        .param("konfirmasiKataSandi", "rahasia1"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("akunForm", "email"))
                .andExpect(content().string(containsString("Email sudah terdaftar")));
    }

    @Test
    void konfirmasiKataSandiBerbedaDitolak() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("nama", "Ani")
                        .param("email", "ani@contoh.id")
                        .param("kataSandi", "rahasia1")
                        .param("konfirmasiKataSandi", "rahasia2"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("akunForm", "konfirmasiKataSandi"));
    }

    @Test
    void otpSalahMenampilkanPesanDanAkunBelumDibuat() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String kode = daftarSampaiOtp(session, "budi@contoh.id");
        String salah = kode.equals("000000") ? "111111" : "000000";

        mvc.perform(post("/register/otp").session(session).with(csrf()).param("kode", salah))
                .andExpect(redirectedUrl("/register/otp"))
                .andExpect(flash().attribute("errorOtp", "Kode OTP salah. Sisa percobaan: 4."));

        assertTrue(userRepository.findByEmail("budi@contoh.id").isEmpty());
        assertEquals(1, otpRepository.findFirstByEmailOrderByIdDesc("budi@contoh.id").orElseThrow().getPercobaan());
    }

    @Test
    void kirimUlangSebelum45DetikDitolak() throws Exception {
        MockHttpSession session = new MockHttpSession();
        daftarSampaiOtp(session, "cici@contoh.id");

        mvc.perform(post("/register/otp/kirim-ulang").session(session).with(csrf()))
                .andExpect(redirectedUrl("/register/otp"))
                .andExpect(flash().attributeExists("pesanGagal"));
    }

    @Test
    void langkahOtpTanpaDataSessionKembaliKeLangkahSatu() throws Exception {
        mvc.perform(get("/register/otp")).andExpect(redirectedUrl("/register"));
        verify(pengirimOtp, never()).kirim(anyString(), anyString());
    }

    @Test
    void loginOrangTuaKeBeranda() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("email", "siti.rahma@nutriku.id")
                        .param("kataSandi", SANDI)
                        .param("peran", "ORANG_TUA"))
                .andExpect(redirectedUrl("/app/beranda"))
                .andExpect(authenticated().withRoles("ORANG_TUA"));
    }

    @Test
    void loginAdminKeDashboard() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("email", "kader.margasari@nutriku.id")
                        .param("kataSandi", SANDI)
                        .param("peran", "ADMIN"))
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    void loginDenganPeranTidakCocokDitolak() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("email", "siti.rahma@nutriku.id")
                        .param("kataSandi", SANDI)
                        .param("peran", "ADMIN"))
                .andExpect(redirectedUrl("/login?error=peran&peran=ADMIN"))
                .andExpect(unauthenticated());

        mvc.perform(get("/login").param("error", "peran").param("peran", "ADMIN"))
                .andExpect(content().string(containsString("Akun ini bukan akun Admin / Kader")));
    }

    @Test
    void loginKataSandiSalahDitolak() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("email", "siti.rahma@nutriku.id")
                        .param("kataSandi", "salah")
                        .param("peran", "ORANG_TUA"))
                .andExpect(redirectedUrl("/login?error="))
                .andExpect(unauthenticated());
    }

    @Test
    void halamanLoginTanpaTombolDemoDiProfilTest() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Masuk sebagai")))
                .andExpect(content().string(not(containsString("Demo Orang Tua"))));
    }

    @Test
    @WithMockUser(username = "siti.rahma@nutriku.id", roles = "ORANG_TUA")
    void orangTuaTidakBolehMembukaHalamanAdmin() throws Exception {
        mvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "kader.margasari@nutriku.id", roles = "ADMIN")
    void adminTidakBolehMembukaHalamanOrangTua() throws Exception {
        mvc.perform(get("/app/beranda")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "siti.rahma@nutriku.id", roles = "ORANG_TUA")
    void berandaMenyapaOrangTuaDenganSidebarOrangTua() throws Exception {
        mvc.perform(get("/app/beranda"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Halo, <span>Siti Rahma</span>")))
                .andExpect(content().string(containsString("Catatan Pengukuran")))
                .andExpect(content().string(not(containsString("Kelola Konten"))));
    }

    @Test
    @WithMockUser(username = "kader.margasari@nutriku.id", roles = "ADMIN")
    void dashboardAdminMenyapaKader() throws Exception {
        mvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kader Margasari")))
                .andExpect(content().string(containsString("Kelola Konten")));
    }

    @Test
    @WithMockUser(username = "siti.rahma@nutriku.id", roles = "ORANG_TUA")
    void landingMengarahkanPenggunaYangSudahLogin() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/app/beranda"));
    }
}
