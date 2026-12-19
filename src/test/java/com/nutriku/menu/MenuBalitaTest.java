package com.nutriku.menu;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.menu.entity.MenuBalita;
import com.nutriku.menu.entity.WaktuMakan;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Menguji aturan kecocokan {@link MenuBalita}.
 */
class MenuBalitaTest {

    /** Menu uji untuk usia anak 12 sampai 36 bulan. */
    private final MenuBalita menu = new MenuBalita(
            "Menu Uji Balita", "Data uji", WaktuMakan.SARAPAN, 100, "Protein, Zat Besi", 12, 36);

    @Test
    void cocokJikaUsiaDalamRentang() {
        assertTrue(menu.cocokUntuk(KriteriaMenu.untukBalita(JenisKelamin.LAKI_LAKI, 24)));
    }

    @Test
    void batasUsiaTermasukDalamRentang() {
        assertTrue(menu.cocokUntuk(KriteriaMenu.untukBalita(JenisKelamin.PEREMPUAN, 12)));
        assertTrue(menu.cocokUntuk(KriteriaMenu.untukBalita(JenisKelamin.PEREMPUAN, 36)));
    }

    @Test
    void tidakCocokJikaUsiaDiLuarRentang() {
        assertFalse(menu.cocokUntuk(KriteriaMenu.untukBalita(JenisKelamin.LAKI_LAKI, 11)));
        assertFalse(menu.cocokUntuk(KriteriaMenu.untukBalita(JenisKelamin.LAKI_LAKI, 37)));
    }

    @Test
    void jenisKelaminTidakMemengaruhiKecocokan() {
        assertTrue(menu.cocokUntuk(KriteriaMenu.untukBalita(JenisKelamin.LAKI_LAKI, 20)));
        assertTrue(menu.cocokUntuk(KriteriaMenu.untukBalita(JenisKelamin.PEREMPUAN, 20)));
    }

    @Test
    void tidakCocokUntukKriteriaIbuMenyusui() {
        assertFalse(menu.cocokUntuk(KriteriaMenu.untukIbuMenyusui(24, 60.0)));
    }

    @Test
    void tidakCocokJikaKriteriaNull() {
        assertFalse(menu.cocokUntuk(null));
    }

    @Test
    void sasaranAdalahBalita() {
        assertEquals("Balita", menu.getSasaran());
    }

    @Test
    void labelGiziDipecahMenjadiDaftar() {
        assertEquals(List.of("Protein", "Zat Besi"), menu.getLabelList());
    }

    @Test
    void labelGiziKosongMenghasilkanDaftarKosong() {
        MenuBalita tanpaLabel = new MenuBalita(
                "Menu Uji", "Data uji", WaktuMakan.MAKAN_SIANG, 100, "", 12, 36);
        assertTrue(tanpaLabel.getLabelList().isEmpty());
    }
}