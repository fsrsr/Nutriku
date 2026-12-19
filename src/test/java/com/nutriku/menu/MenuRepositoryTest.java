package com.nutriku.menu;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.menu.entity.Menu;
import com.nutriku.menu.entity.MenuBalita;
import com.nutriku.menu.entity.MenuIbuMenyusui;
import com.nutriku.menu.entity.WaktuMakan;
import com.nutriku.menu.repository.MenuRepository;
import com.nutriku.menu.service.RekomendasiMenuService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Menguji penyimpanan menu ke database H2 dan rekomendasi dari data tersimpan.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MenuRepositoryTest {

    @Autowired
    private MenuRepository menuRepository;
    @Autowired
    private RekomendasiMenuService service;

    @Test
    void menuBalitaDanIbuTersimpanDenganJenisMasingMasing() {
        menuRepository.saveAll(List.of(
                new MenuBalita("Uji Balita", "Data uji", WaktuMakan.SARAPAN, 100, "Protein", 12, 36),
                new MenuIbuMenyusui("Uji Ibu", "Data uji", WaktuMakan.SARAPAN, 100, "Kalsium",
                        0, 24, 40.0, 90.0)));
        menuRepository.flush();

        List<Menu> semua = menuRepository.cariSemuaDenganBahan();

        assertTrue(semua.stream().anyMatch(m -> m instanceof MenuBalita && m.getNama().equals("Uji Balita")));
        assertTrue(semua.stream().anyMatch(m -> m instanceof MenuIbuMenyusui && m.getNama().equals("Uji Ibu")));
    }

    @Test
    void rekomendasikanMembacaMenuDariDatabase() {
        menuRepository.saveAndFlush(
                new MenuBalita("Uji Sarapan DB", "Data uji", WaktuMakan.SARAPAN, 100, "Protein", 12, 36));

        Map<WaktuMakan, List<Menu>> hasil =
                service.rekomendasikan(KriteriaMenu.untukBalita(JenisKelamin.LAKI_LAKI, 24));

        assertTrue(hasil.get(WaktuMakan.SARAPAN).stream().anyMatch(m -> m.getNama().equals("Uji Sarapan DB")));
        assertFalse(RekomendasiMenuService.semuaKosong(hasil));
        assertEquals(3, hasil.size());
    }
}