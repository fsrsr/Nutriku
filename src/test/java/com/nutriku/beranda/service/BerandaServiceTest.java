package com.nutriku.beranda.service;

import com.nutriku.menu.entity.Menu;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class BerandaServiceTest {

    @Test
    void menuHariIniBergiliranPerHari() {
        Menu a = Mockito.mock(Menu.class);
        Menu b = Mockito.mock(Menu.class);
        List<Menu> daftar = List.of(a, b);
        LocalDate hari1 = LocalDate.of(2026, 1, 1);   // hari ke-1
        assertSame(b, BerandaService.pilihMenuHariIni(daftar, hari1));
        assertSame(a, BerandaService.pilihMenuHariIni(daftar, hari1.plusDays(1)));
        assertNull(BerandaService.pilihMenuHariIni(List.of(), hari1));
    }
}
