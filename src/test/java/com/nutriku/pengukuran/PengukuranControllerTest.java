package com.nutriku.pengukuran;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC PengukuranController, termasuk pembatasan akses data anak.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PengukuranControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String DEWI = "ibu.dewi@nutriku.id";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager em;

    private Anak anakMilikDewi;

    @BeforeEach
    void siapkanData() {
        OrangTua siti = new OrangTua(
                "Siti Rahma", SITI, "x", "081234567801",
                StatusPengguna.KEDUANYA, "RW 05", "05");
        OrangTua dewi = new OrangTua(
                "Ibu Dewi", DEWI, "x", "081234567803",
                StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07");

        Anak aisyah = new Anak(
                "Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);
        anakMilikDewi = new Anak(
                "Fajar Pratama", LocalDate.of(2025, 1, 8), JenisKelamin.LAKI_LAKI);

        siti.tambahAnak(aisyah);
        dewi.tambahAnak(anakMilikDewi);

        userRepository.saveAll(List.of(siti, dewi));
        em.flush();
    }

    @Test
    void orangTuaTidakDapatMengaksesRiwayatAnakMilikOrangLain() throws Exception {
        mvc.perform(get("/app/pengukuran")
                        .param("anakId", anakMilikDewi.getId().toString())
                        .session(new MockHttpSession())
                        .with(user(SITI).roles("ORANG_TUA")))
                .andExpect(status().isForbidden());
    }
}
