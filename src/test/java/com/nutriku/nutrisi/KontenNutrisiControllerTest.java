package com.nutriku.nutrisi;

import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.KandunganGizi;
import com.nutriku.nutrisi.entity.Makanan;
import com.nutriku.nutrisi.repository.BahanMakananRepository;
import com.nutriku.nutrisi.repository.MakananRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC Kelola Konten admin, tab Bahan dan Gizi: tambah, edit, hapus, validasi, dan hak akses.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KontenNutrisiControllerTest {

    private static final String KADER = "kader.margasari@nutriku.id";
    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String KE_BAHAN = "/admin/konten/bahan";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BahanMakananRepository bahanRepository;
    @Autowired
    private MakananRepository makananRepository;
    @Autowired
    private EntityManager em;

    private BahanMakanan telur;
    private BahanMakanan beras;

    @BeforeEach
    void isiData() {
        userRepository.save(new Admin("Kader Margasari", KADER, "x", "0812", "Margasari"));
        userRepository.save(new OrangTua("Siti Rahma", SITI, "x", "0813", StatusPengguna.KEDUANYA, "RW 05", "05"));
        telur = bahanRepository.save(new BahanMakanan("Telur Ayam", new KandunganGizi(12.6, 0.7, 10.6, 160, 0, 54, 2.7)));
        beras = bahanRepository.save(new BahanMakanan("Beras Putih", new KandunganGizi(6.8, 78.9, 0.7, 0, 0, 6, 0.8)));

        Makanan nasi = new Makanan("Nasi Putih", 1);
        nasi.tambahBahan(beras, 100);
        makananRepository.save(nasi);
        em.flush();
        em.clear();
    }

    private static RequestPostProcessor admin() {
        return user(KADER).roles("ADMIN");
    }

    private void segarkan() {
        em.flush();
        em.clear();
    }

    private MockHttpServletRequestBuilder kirimBahan(String url, String nama, String protein, String karbo, String lemak) {
        return post(url).with(admin()).with(csrf())
                .param("nama", nama).param("protein", protein).param("karbohidrat", karbo).param("lemak", lemak)
                .param("vitaminA", "10").param("vitaminC", "2").param("kalsium", "30").param("zatBesi", "1.5");
    }

    @Test
    void tabBahanMenampilkanSemuaBahan() throws Exception {
        mvc.perform(get(KE_BAHAN).with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Telur Ayam")))
                .andExpect(content().string(containsString("Beras Putih")))
                .andExpect(content().string(containsString("12,6 g")));
    }

    @Test
    void tambahBahanBaruTersimpan() throws Exception {
        mvc.perform(kirimBahan(KE_BAHAN, "  Tempe  ", "20.8", "13.5", "8.8"))
                .andExpect(redirectedUrl(KE_BAHAN))
                .andExpect(flash().attribute("pesanSukses", "Bahan berhasil ditambahkan."));
        segarkan();

        BahanMakanan tempe = bahanRepository.findByNamaIgnoreCase("Tempe").orElseThrow();
        assertEquals(20.8, tempe.getGiziPer100g().getProtein(), 1e-9);
        assertEquals(1.5, tempe.getGiziPer100g().getZatBesi(), 1e-9);
    }

    @Test
    void formTidakValidTetapDiModalDanTidakMenyimpan() throws Exception {
        long sebelum = bahanRepository.count();
        mvc.perform(kirimBahan(KE_BAHAN, "", "-1", "10", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nama bahan wajib diisi.")))
                .andExpect(content().string(containsString("Tidak boleh negatif.")))
                .andExpect(content().string(containsString("modal-overlay show")));
        assertEquals(sebelum, bahanRepository.count());
    }

    @Test
    void jumlahMakroLebihDari100Ditolak() throws Exception {
        mvc.perform(kirimBahan(KE_BAHAN, "Aneh", "60", "30", "20"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("tidak boleh lebih dari 100 g")));
        assertTrue(bahanRepository.findByNamaIgnoreCase("Aneh").isEmpty());
    }

    @Test
    void namaDuplikatDitolakTanpaMembedakanHurufBesarKecil() throws Exception {
        mvc.perform(kirimBahan(KE_BAHAN, "telur ayam", "10", "10", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sudah ada")));
    }

    @Test
    void editBahanMemperbaruiNamaDanGizi() throws Exception {
        mvc.perform(get(KE_BAHAN).param("edit", String.valueOf(telur.getId())).with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Edit Bahan")))
                .andExpect(content().string(containsString("modal-overlay show")));

        mvc.perform(kirimBahan(KE_BAHAN + "/" + telur.getId(), "Telur Ayam Kampung", "13", "1", "11"))
                .andExpect(redirectedUrl(KE_BAHAN))
                .andExpect(flash().attribute("pesanSukses", "Bahan diperbarui."));
        segarkan();

        BahanMakanan hasil = bahanRepository.findById(telur.getId()).orElseThrow();
        assertEquals("Telur Ayam Kampung", hasil.getNama());
        assertEquals(13, hasil.getGiziPer100g().getProtein(), 1e-9);
    }

    @Test
    void editDenganNamaSendiriTidakDianggapDuplikat() throws Exception {
        mvc.perform(kirimBahan(KE_BAHAN + "/" + telur.getId(), "Telur Ayam", "13", "1", "11"))
                .andExpect(redirectedUrl(KE_BAHAN));
    }

    @Test
    void editDenganNamaBahanLainDitolak() throws Exception {
        mvc.perform(kirimBahan(KE_BAHAN + "/" + telur.getId(), "Beras Putih", "13", "1", "11"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sudah ada")));
    }

    @Test
    void hapusBahanYangTidakDipakaiBerhasil() throws Exception {
        mvc.perform(post(KE_BAHAN + "/{id}/hapus", telur.getId()).with(admin()).with(csrf()))
                .andExpect(redirectedUrl(KE_BAHAN))
                .andExpect(flash().attribute("pesanSukses", "Bahan dihapus."));
        segarkan();
        assertTrue(bahanRepository.findById(telur.getId()).isEmpty());
    }

    @Test
    void hapusBahanYangDipakaiPresetDitolak() throws Exception {
        mvc.perform(post(KE_BAHAN + "/{id}/hapus", beras.getId()).with(admin()).with(csrf()))
                .andExpect(redirectedUrl(KE_BAHAN))
                .andExpect(flash().attributeExists("pesanGagal"));
        segarkan();
        assertTrue(bahanRepository.findById(beras.getId()).isPresent());
    }

    @Test
    void bahanTidakAdaMenghasilkan404() throws Exception {
        mvc.perform(get(KE_BAHAN).param("edit", "999999").with(admin())).andExpect(status().isNotFound());
        mvc.perform(post(KE_BAHAN + "/999999/hapus").with(admin()).with(csrf())).andExpect(status().isNotFound());
    }

    @Test
    void orangTuaTidakBisaMembukaKelolaBahan() throws Exception {
        mvc.perform(get(KE_BAHAN).with(user(SITI).roles("ORANG_TUA"))).andExpect(status().isForbidden());
    }
}
