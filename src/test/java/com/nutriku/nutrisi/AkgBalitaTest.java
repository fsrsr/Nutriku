package com.nutriku.nutrisi;

import com.nutriku.nutrisi.dto.HasilNutrisi;
import com.nutriku.nutrisi.entity.AkgBalita;
import com.nutriku.nutrisi.entity.KandunganGizi;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AkgBalitaTest {

    @Test
    void persenDibulatkan() {
        assertEquals(50, AkgBalita.persen(200, AkgBalita.VITAMIN_A));
        assertEquals(33, AkgBalita.persen(1, 3));
    }

    @Test
    void persenDibatasiSampai100DanTidakNegatif() {
        assertEquals(100, AkgBalita.persen(9999, AkgBalita.ZAT_BESI));
        assertEquals(0, AkgBalita.persen(-5, AkgBalita.ZAT_BESI));
        assertEquals(0, AkgBalita.persen(0, AkgBalita.KALSIUM));
    }

    @Test
    void akgNolDitolak() {
        assertThrows(IllegalArgumentException.class, () -> AkgBalita.persen(10, 0));
    }

    @Test
    void hasilNutrisiMenghitungPersenSetiapZat() {
        KandunganGizi gizi = new KandunganGizi(10, 20, 5, 200, 20, 325, 3.5);
        HasilNutrisi hasil = new HasilNutrisi("Uji", 1, 100, 100, gizi, List.of());

        assertEquals(50, hasil.persenVitaminA());
        assertEquals(50, hasil.persenVitaminC());
        assertEquals(50, hasil.persenKalsium());
        assertEquals(50, hasil.persenZatBesi());
    }
}
