package com.nutriku.menu;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.menu.entity.Menu;
import com.nutriku.menu.entity.MenuBalita;
import com.nutriku.menu.entity.MenuIbuMenyusui;
import com.nutriku.menu.entity.WaktuMakan;
import com.nutriku.menu.service.RekomendasiMenuService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RekomendasiMenuServiceTest {

    private final MenuBalita sarapanBalita = new MenuBalita(
            "Uji Sarapan Balita", "Data uji",
            WaktuMakan.SARAPAN, 100, "Protein", 12, 36);

    private final MenuBalita siangBalita = new MenuBalita(
            "Uji Siang Balita", "Data uji",
            WaktuMakan.MAKAN_SIANG, 100, "Zat Besi", 12, 36);

    private final MenuBalita malamBalitaBayi = new MenuBalita(
            "Uji Malam Balita Kecil", "Data uji",
            WaktuMakan.MAKAN_MALAM, 100, "Protein", 12, 23);

    private final MenuIbuMenyusui sarapanIbu = new MenuIbuMenyusui(
            "Uji Sarapan Ibu", "Data uji",
            WaktuMakan.SARAPAN, 100,
            "Kalsium", 0, 24, 40.0, 90.0);

    private final MenuIbuMenyusui malamIbu = new MenuIbuMenyusui(
            "Uji Malam Ibu", "Data uji",
            WaktuMakan.MAKAN_MALAM, 100,
            "Protein", 0, 24, 40.0, 90.0);

    private List<Menu> semuaMenu() {
        return new ArrayList<>(
                List.of(
                        sarapanBalita,
                        siangBalita,
                        malamBalitaBayi,
                        sarapanIbu,
                        malamIbu
                )
        );
    }

    @Test
    void rekomendasiBalitaHanyaBerisiMenuBalitaYangCocokUsia() {
        KriteriaMenu k =
                KriteriaMenu.untukBalita(
                        JenisKelamin.LAKI_LAKI, 24);

        Map<WaktuMakan, List<Menu>> hasil =
                RekomendasiMenuService.kelompokkan(semuaMenu(), k);

        assertEquals(1, hasil.get(WaktuMakan.SARAPAN).size());
        assertSame(sarapanBalita,
                hasil.get(WaktuMakan.SARAPAN).get(0));

        assertEquals(1, hasil.get(WaktuMakan.MAKAN_SIANG).size());
        assertSame(siangBalita,
                hasil.get(WaktuMakan.MAKAN_SIANG).get(0));

        assertTrue(hasil.get(WaktuMakan.MAKAN_MALAM).isEmpty());
    }

    @Test
    void rekomendasiIbuMenyusuiHanyaBerisiMenuIbu() {
        KriteriaMenu k =
                KriteriaMenu.untukIbuMenyusui(12, 60.0);

        Map<WaktuMakan, List<Menu>> hasil =
                RekomendasiMenuService.kelompokkan(semuaMenu(), k);

        assertSame(sarapanIbu,
                hasil.get(WaktuMakan.SARAPAN).get(0));

        assertTrue(hasil.get(WaktuMakan.MAKAN_SIANG).isEmpty());

        assertSame(malamIbu,
                hasil.get(WaktuMakan.MAKAN_MALAM).get(0));
    }

    @Test
    void ketigaWaktuMakanSelaluAdaDenganUrutanTetap() {
        KriteriaMenu k =
                KriteriaMenu.untukBalita(
                        JenisKelamin.PEREMPUAN, 24);

        Map<WaktuMakan, List<Menu>> hasil =
                RekomendasiMenuService.kelompokkan(semuaMenu(), k);

        assertEquals(
                List.of(
                        WaktuMakan.SARAPAN,
                        WaktuMakan.MAKAN_SIANG,
                        WaktuMakan.MAKAN_MALAM
                ),
                new ArrayList<>(hasil.keySet())
        );
    }

    @Test
    void tidakAdaMenuCocokMenghasilkanSemuaKelompokKosong() {
        KriteriaMenu k =
                KriteriaMenu.untukBalita(
                        JenisKelamin.LAKI_LAKI, 50);

        Map<WaktuMakan, List<Menu>> hasil =
                RekomendasiMenuService.kelompokkan(semuaMenu(), k);

        assertEquals(3, hasil.size());
        assertTrue(RekomendasiMenuService.semuaKosong(hasil));
    }

    @Test
    void daftarMenuKosongMenghasilkanSemuaKelompokKosong() {
        KriteriaMenu k =
                KriteriaMenu.untukIbuMenyusui(12, 60.0);

        Map<WaktuMakan, List<Menu>> hasil =
                RekomendasiMenuService.kelompokkan(List.of(), k);

        assertEquals(3, hasil.size());
        assertTrue(RekomendasiMenuService.semuaKosong(hasil));
    }

    @Test
    void semuaKosongBernilaiFalseJikaAdaMenuCocok() {
        KriteriaMenu k =
                KriteriaMenu.untukBalita(
                        JenisKelamin.LAKI_LAKI, 24);

        Map<WaktuMakan, List<Menu>> hasil =
                RekomendasiMenuService.kelompokkan(semuaMenu(), k);

        assertFalse(RekomendasiMenuService.semuaKosong(hasil));
    }

    @Test
    void kriteriaNullMenghasilkanSemuaKelompokKosong() {
        Map<WaktuMakan, List<Menu>> hasil =
                RekomendasiMenuService.kelompokkan(semuaMenu(), null);

        assertTrue(RekomendasiMenuService.semuaKosong(hasil));
    }
}