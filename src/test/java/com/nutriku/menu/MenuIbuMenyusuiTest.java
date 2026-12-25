package com.nutriku.menu;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.menu.entity.MenuIbuMenyusui;
import com.nutriku.menu.entity.WaktuMakan;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Menguji aturan kecocokan {@link MenuIbuMenyusui}.
 */
class MenuIbuMenyusuiTest {

    /** Menu uji untuk usia bayi 0 sampai 24 bulan dan berat badan ibu 40 sampai 90 kg. */
    private final MenuIbuMenyusui menu = new MenuIbuMenyusui(
            "Menu Uji Ibu", "Data uji", WaktuMakan.MAKAN_SIANG, 100, "Protein, Kalsium",
            0, 24, 40.0, 90.0);

    @Test
    void cocokJikaUsiaBayiDanBeratBadanDalamRentang() {
        assertTrue(menu.cocokUntuk(KriteriaMenu.untukIbuMenyusui(12, 60.0)));
    }

    @Test
    void batasRentangTermasukCocok() {
        assertTrue(menu.cocokUntuk(KriteriaMenu.untukIbuMenyusui(0, 40.0)));
        assertTrue(menu.cocokUntuk(KriteriaMenu.untukIbuMenyusui(24, 90.0)));
    }

    @Test
    void tidakCocokJikaUsiaBayiDiLuarRentang() {
        assertFalse(menu.cocokUntuk(KriteriaMenu.untukIbuMenyusui(25, 60.0)));
    }

    @Test
    void tidakCocokJikaBeratBadanIbuDiLuarRentang() {
        assertFalse(menu.cocokUntuk(KriteriaMenu.untukIbuMenyusui(12, 39.9)));
        assertFalse(menu.cocokUntuk(KriteriaMenu.untukIbuMenyusui(12, 90.1)));
    }

    @Test
    void tidakCocokJikaBeratBadanIbuKosong() {
        assertFalse(menu.cocokUntuk(KriteriaMenu.untukIbuMenyusui(12, null)));
    }

    @Test
    void tidakCocokUntukKriteriaBalita() {
        assertFalse(menu.cocokUntuk(KriteriaMenu.untukBalita(JenisKelamin.LAKI_LAKI, 12)));
    }

    @Test
    void tidakCocokJikaKriteriaNull() {
        assertFalse(menu.cocokUntuk(null));
    }

    @Test
    void sasaranAdalahIbuMenyusui() {
        assertEquals("Ibu Menyusui", menu.getSasaran());
    }
}