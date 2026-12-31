package com.nutriku.nutrisi;

import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.nutrisi.dto.HasilNutrisi;
import com.nutriku.nutrisi.dto.HitungNutrisiForm;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test MVC Cek Nutrisi: halaman kalkulator, aksi tambah/hapus/muat, koreksi input,
 * endpoint JSON pencarian, dan hak akses.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class NutrisiControllerTest {

    private static final String SITI = "siti.rahma@nutriku.id";
    private static final String KADER = "kader.margasari@nutriku.id";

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

    private BahanMakanan beras;
    private BahanMakanan ayam;
    private BahanMakanan wortel;
    private BahanMakanan kacangHijau;

    @BeforeEach
    void isiData() {
        userRepository.save(new OrangTua("Siti Rahma", SITI, "x", "0812", StatusPengguna.KEDUANYA, "RW 05", "05"));
        userRepository.save(new Admin("Kader Margasari", KADER, "x", "0813", "Margasari"));

        beras = bahanRepository.save(new BahanMakanan("Beras Putih", new KandunganGizi(6.8, 78.9, 0.7, 0, 0, 6, 0.8)));
        ayam = bahanRepository.save(new BahanMakanan("Daging Ayam", new KandunganGizi(27.0, 0, 3.6, 24, 0, 14, 1.5)));
        wortel = bahanRepository.save(new BahanMakanan("Wortel", new KandunganGizi(0.9, 9.6, 0.2, 835, 5.9, 33, 0.3)));
        kacangHijau = bahanRepository.save(new BahanMakanan("Kacang Hijau", new KandunganGizi(22.2, 62.9, 1.2, 15, 4.8, 125, 6.7)));

        Makanan nasiTim = new Makanan("Nasi Tim Ayam", 1);
        nasiTim.tambahBahan(beras, 50);
        nasiTim.tambahBahan(ayam, 40);
        makananRepository.save(nasiTim);

        Makanan bubur = new Makanan("Bubur Kacang Hijau", 1);
        bubur.tambahBahan(kacangHijau, 60);
        bubur.tambahBahan(beras, 20);
        makananRepository.save(bubur);
        em.flush();
        em.clear();
    }

    private static RequestPostProcessor orangTua() {
        return user(SITI).roles("ORANG_TUA");
    }

    private static HitungNutrisiForm formDari(MvcResult hasil) {
        return (HitungNutrisiForm) hasil.getModelAndView().getModel().get("form");
    }

    private static HasilNutrisi hasilDari(MvcResult hasil) {
        return (HasilNutrisi) hasil.getModelAndView().getModel().get("hasil");
    }

    // ==================== Halaman kalkulator ====================

    @Test
    void halamanMemuatPresetPertamaBesertaHasilGizi() throws Exception {
        mvc.perform(get("/app/nutrisi").with(orangTua()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cek Nutrisi Makanan")))
                .andExpect(content().string(containsString("Nasi Tim Ayam")))
                .andExpect(content().string(containsString("Total berat 90 g")))
                // protein: 6,8 x 0,5 + 27 x 0,4 = 14,2
                .andExpect(content().string(containsString("14,2 g")));
    }

    @Test
    void ubahGramDanPorsiMemperbaruiHasil() throws Exception {
        MvcResult hasil = mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("namaMakanan", "Nasi Saya").param("porsi", "2")
                        .param("bahan[0].bahanId", String.valueOf(beras.getId())).param("bahan[0].gram", "100"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nasi Saya")))
                .andExpect(content().string(containsString("Total berat 200 g")))
                // protein 6,8 x 1 x 2 porsi; karbohidrat 78,9 x 1 x 2 porsi
                .andExpect(content().string(containsString("13,6 g")))
                .andExpect(content().string(containsString("157,8 g")))
                .andReturn();

        assertEquals(200, hasilDari(hasil).totalBerat(), 1e-9);
        assertEquals(2, hasilDari(hasil).porsi());
    }

    @Test
    void tambahBahanMenambahBarisDenganGramAwal() throws Exception {
        MvcResult hasil = mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("aksi", "tambah").param("bahanBaru", String.valueOf(wortel.getId()))
                        .param("namaMakanan", "Sup Saya").param("porsi", "1")
                        .param("bahan[0].bahanId", String.valueOf(beras.getId())).param("bahan[0].gram", "50"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"bahan[1].bahanId\"")))
                .andReturn();

        HitungNutrisiForm form = formDari(hasil);
        assertEquals(2, form.getBahan().size());
        assertEquals(wortel.getId(), form.getBahan().get(1).getBahanId());
        assertEquals(30, form.getBahan().get(1).getGram(), 1e-9);
        assertEquals(80, hasilDari(hasil).totalBerat(), 1e-9);
    }

    @Test
    void hapusBarisMenghilangkanBahanDariHasil() throws Exception {
        MvcResult hasil = mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("hapus", "0").param("namaMakanan", "Nasi Tim Ayam").param("porsi", "1")
                        .param("bahan[0].bahanId", String.valueOf(beras.getId())).param("bahan[0].gram", "50")
                        .param("bahan[1].bahanId", String.valueOf(ayam.getId())).param("bahan[1].gram", "40"))
                .andExpect(status().isOk())
                .andReturn();

        HitungNutrisiForm form = formDari(hasil);
        assertEquals(1, form.getBahan().size());
        assertEquals(ayam.getId(), form.getBahan().get(0).getBahanId());
        assertEquals(40, hasilDari(hasil).totalBerat(), 1e-9);
    }

    @Test
    void semuaBahanDihapusMenghasilkanGiziNol() throws Exception {
        MvcResult hasil = mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("hapus", "0").param("namaMakanan", "Kosong").param("porsi", "1")
                        .param("bahan[0].bahanId", String.valueOf(beras.getId())).param("bahan[0].gram", "50"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Belum ada bahan")))
                .andReturn();

        assertEquals(0, hasilDari(hasil).totalBerat(), 1e-9);
        assertEquals(KandunganGizi.nol(), hasilDari(hasil).gizi());
    }

    @Test
    void muatPresetDariNamaTanpaMembedakanHurufBesarKecil() throws Exception {
        MvcResult hasil = mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("aksi", "muat").param("namaMakanan", "bubur kacang hijau").param("porsi", "3")
                        .param("bahan[0].bahanId", String.valueOf(ayam.getId())).param("bahan[0].gram", "10"))
                .andExpect(status().isOk())
                .andReturn();

        HitungNutrisiForm form = formDari(hasil);
        assertEquals("Bubur Kacang Hijau", form.getNamaMakanan());
        assertEquals(1, form.getPorsi());
        assertEquals(2, form.getBahan().size());
        assertEquals(kacangHijau.getId(), form.getBahan().get(0).getBahanId());
        assertEquals(60, form.getBahan().get(0).getGram(), 1e-9);
    }

    @Test
    void namaTidakDikenalHanyaMenggantiNamaTanpaMengubahBahan() throws Exception {
        MvcResult hasil = mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("aksi", "muat").param("namaMakanan", "Bubur Buatan Ibu").param("porsi", "1")
                        .param("bahan[0].bahanId", String.valueOf(beras.getId())).param("bahan[0].gram", "70"))
                .andExpect(status().isOk())
                .andReturn();

        HitungNutrisiForm form = formDari(hasil);
        assertEquals("Bubur Buatan Ibu", form.getNamaMakanan());
        assertEquals(1, form.getBahan().size());
        assertEquals(70, form.getBahan().get(0).getGram(), 1e-9);
    }

    @Test
    void inputTidakValidDikoreksiTanpaMenggagalkanPerhitungan() throws Exception {
        MvcResult hasil = mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("namaMakanan", "").param("porsi", "0")
                        .param("bahan[0].bahanId", String.valueOf(beras.getId())).param("bahan[0].gram", "-20")
                        .param("bahan[1].bahanId", String.valueOf(ayam.getId())).param("bahan[1].gram", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(HitungNutrisiForm.NAMA_BAWAAN)))
                .andReturn();

        HasilNutrisi nutrisi = hasilDari(hasil);
        assertEquals(1, nutrisi.porsi());
        assertEquals(0, nutrisi.totalBerat(), 1e-9);
    }

    @Test
    void kolomAngkaKosongAtauBukanAngkaDikoreksiBukan400() throws Exception {
        // Pengguna mengosongkan kolom porsi dan gram, atau memakai koma desimal
        MvcResult hasil = mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("namaMakanan", "Uji Kosong").param("porsi", "")
                        .param("bahan[0].bahanId", String.valueOf(beras.getId())).param("bahan[0].gram", "")
                        .param("bahan[1].bahanId", String.valueOf(ayam.getId())).param("bahan[1].gram", "12,5"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(1, formDari(hasil).getPorsi());
        assertEquals(0, formDari(hasil).getBahan().get(0).getGram(), 1e-9);
        assertEquals(12.5, formDari(hasil).getBahan().get(1).getGram(), 1e-9);
        assertEquals(12.5, hasilDari(hasil).totalBerat(), 1e-9);
    }

    @Test
    void bahanTidakAdaMenghasilkan404() throws Exception {
        mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("namaMakanan", "X").param("porsi", "1")
                        .param("bahan[0].bahanId", "999999").param("bahan[0].gram", "10"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/app/nutrisi").with(orangTua()).with(csrf())
                        .param("aksi", "tambah").param("bahanBaru", "999999"))
                .andExpect(status().isNotFound());
    }

    // ==================== API JSON ====================

    @Test
    void apiCariMengembalikanPresetBesertaKomposisi() throws Exception {
        mvc.perform(get("/api/nutrisi/cari").param("nama", "nasi").with(orangTua()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nama").value("Nasi Tim Ayam"))
                .andExpect(jsonPath("$[0].porsi").value(1))
                .andExpect(jsonPath("$[0].bahan.length()").value(2))
                .andExpect(jsonPath("$[0].bahan[0].nama").value("Beras Putih"))
                .andExpect(jsonPath("$[0].bahan[0].gram").value(50.0));
    }

    @Test
    void apiCariTanpaKataMengembalikanSemuaPresetUrutNama() throws Exception {
        mvc.perform(get("/api/nutrisi/cari").with(orangTua()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nama").value("Bubur Kacang Hijau"))
                .andExpect(jsonPath("$[1].nama").value("Nasi Tim Ayam"));
    }

    @Test
    void apiCariTidakMenemukanMengembalikanDaftarKosong() throws Exception {
        mvc.perform(get("/api/nutrisi/cari").param("nama", "tidak ada").with(orangTua()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ==================== Hak akses ====================

    @Test
    void adminTidakBisaMembukaCekNutrisiDanApi() throws Exception {
        mvc.perform(get("/app/nutrisi").with(user(KADER).roles("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/nutrisi/cari").with(user(KADER).roles("ADMIN"))).andExpect(status().isForbidden());
    }

    @Test
    void pengunjungDiarahkanKeLogin() throws Exception {
        mvc.perform(get("/app/nutrisi")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/nutrisi/cari")).andExpect(status().is3xxRedirection());
    }
}
