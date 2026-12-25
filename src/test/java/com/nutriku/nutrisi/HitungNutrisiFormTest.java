package com.nutriku.nutrisi;

import com.nutriku.nutrisi.dto.BarisBahanForm;
import com.nutriku.nutrisi.dto.HitungNutrisiForm;
import com.nutriku.nutrisi.dto.RincianBahan;
import com.nutriku.nutrisi.entity.Makanan;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HitungNutrisiFormTest {

    @Test
    void gramTidakValidDikoreksi() {
        BarisBahanForm baris = new BarisBahanForm(1L, -10);
        assertEquals(0, baris.getGram(), 1e-9);

        baris.setGram(Double.NaN);
        assertEquals(0, baris.getGram(), 1e-9);

        baris.setGram(999999);
        assertEquals(BarisBahanForm.GRAM_MAKS, baris.getGram(), 1e-9);
    }

    @Test
    void gramTampilTanpaNolDiBelakang() {
        assertEquals("50", new BarisBahanForm(1L, 50).getGramTampil());
        assertEquals("12.5", new BarisBahanForm(1L, 12.5).getGramTampil());
        assertEquals("0", new BarisBahanForm(1L, 0).getGramTampil());
        assertEquals("12,5", new RincianBahan("Bayam", 12.5).gramTampil());
        assertEquals("50", new RincianBahan("Bayam", 50).gramTampil());
    }

    @Test
    void porsiDikoreksiKeRentang() {
        HitungNutrisiForm form = new HitungNutrisiForm();
        form.setPorsi(0);
        assertEquals(1, form.getPorsi());
        form.setPorsi(500);
        assertEquals(Makanan.PORSI_MAKS, form.getPorsi());
        form.setPorsi(4);
        assertEquals(4, form.getPorsi());
    }

    @Test
    void namaDipangkasDanKosongMemakaiNamaBawaan() {
        HitungNutrisiForm form = new HitungNutrisiForm();
        form.setNamaMakanan("  Bubur Ayam  ");
        assertEquals("Bubur Ayam", form.getNamaMakanan());

        form.setNamaMakanan("   ");
        assertEquals(HitungNutrisiForm.NAMA_BAWAAN, form.getNamaTampil());

        form.setNamaMakanan(null);
        assertEquals("", form.getNamaMakanan());

        form.setNamaMakanan("x".repeat(300));
        assertEquals(HitungNutrisiForm.NAMA_MAKS, form.getNamaMakanan().length());
    }

    @Test
    void tambahDanHapusBaris() {
        HitungNutrisiForm form = new HitungNutrisiForm();
        assertTrue(form.tambahBaris(1L, 30));
        assertTrue(form.tambahBaris(2L, 40));

        form.hapusBaris(0);
        assertEquals(1, form.getBahan().size());
        assertEquals(2L, form.getBahan().get(0).getBahanId());

        form.hapusBaris(9);   // di luar daftar, diabaikan
        form.hapusBaris(-1);
        assertEquals(1, form.getBahan().size());
    }

    @Test
    void jumlahBarisDibatasi() {
        HitungNutrisiForm form = new HitungNutrisiForm();
        for (int i = 0; i < HitungNutrisiForm.BARIS_MAKS; i++) {
            assertTrue(form.tambahBaris((long) i + 1, 10));
        }
        assertFalse(form.tambahBaris(99L, 10));
    }

    @Test
    void bersihkanMembuangBarisTanpaBahan() {
        HitungNutrisiForm form = new HitungNutrisiForm();
        form.getBahan().add(new BarisBahanForm(null, 10));
        form.getBahan().add(new BarisBahanForm(3L, 20));
        form.getBahan().add(null);

        form.bersihkan();

        assertEquals(1, form.getBahan().size());
        assertEquals(3L, form.getBahan().get(0).getBahanId());
    }
}
