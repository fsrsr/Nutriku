package com.nutriku.nutrisi;

import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.KandunganGizi;
import com.nutriku.nutrisi.entity.Makanan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MakananTest {

    private static final double DELTA = 1e-9;

    private BahanMakanan beras;
    private BahanMakanan ayam;
    private Makanan nasiTim;

    @BeforeEach
    void siapkan() {
        beras = new BahanMakanan("Beras Putih", new KandunganGizi(6.8, 78.9, 0.7, 0, 0, 6, 0.8));
        ayam = new BahanMakanan("Daging Ayam", new KandunganGizi(27.0, 0, 3.6, 24, 0, 14, 1.5));
        nasiTim = new Makanan("Nasi Tim Ayam", 1);
        nasiTim.tambahBahan(beras, 50);
        nasiTim.tambahBahan(ayam, 40);
    }

    @Test
    void totalBeratMenjumlahkanGramasi() {
        assertEquals(90, nasiTim.hitungTotalBerat(), DELTA);
        assertEquals(90, nasiTim.hitungBeratPerPorsi(), DELTA);
    }

    @Test
    void totalGiziMenjumlahkanGiziPerBahanSesuaiGram() {
        KandunganGizi gizi = nasiTim.hitungTotalGizi();

        // protein: 6,8 x 50/100 + 27 x 40/100 = 3,4 + 10,8
        assertEquals(14.2, gizi.getProtein(), DELTA);
        // karbohidrat: 78,9 x 0,5
        assertEquals(39.45, gizi.getKarbohidrat(), DELTA);
        // zat besi: 0,8 x 0,5 + 1,5 x 0,4
        assertEquals(1.0, gizi.getZatBesi(), DELTA);
    }

    @Test
    void jumlahPorsiMengalikanGiziDanBerat() {
        nasiTim.setJumlahPorsi(3);

        assertEquals(42.6, nasiTim.hitungTotalGizi().getProtein(), DELTA);
        assertEquals(270, nasiTim.hitungTotalBerat(), DELTA);
        assertEquals(90, nasiTim.hitungBeratPerPorsi(), DELTA);
    }

    @Test
    void tanpaBahanGiziNolDanBeratNol() {
        Makanan kosong = new Makanan("Kosong", 2);

        assertEquals(KandunganGizi.nol(), kosong.hitungTotalGizi());
        assertEquals(0, kosong.hitungTotalBerat(), DELTA);
    }

    @Test
    void ubahGramasiMemperbaruiHasil() {
        nasiTim.ubahGramasi(0, 100);
        assertEquals(6.8 + 10.8, nasiTim.hitungTotalGizi().getProtein(), DELTA);

        nasiTim.ubahGramasi(ayam, 0);
        assertEquals(6.8, nasiTim.hitungTotalGizi().getProtein(), DELTA);
    }

    @Test
    void hapusBahanDenganIndeksAtauBahan() {
        nasiTim.hapusBahan(0);
        assertEquals(1, nasiTim.getKomposisiList().size());
        assertEquals("Daging Ayam", nasiTim.getKomposisiList().get(0).getBahan().getNama());

        nasiTim.hapusBahan(ayam);
        assertTrue(nasiTim.getKomposisiList().isEmpty());
    }

    @Test
    void indeksAtauBahanTidakAdaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> nasiTim.ubahGramasi(5, 10));
        assertThrows(IllegalArgumentException.class, () -> nasiTim.hapusBahan(-1));
        BahanMakanan asing = new BahanMakanan("Wortel", KandunganGizi.nol());
        assertThrows(IllegalArgumentException.class, () -> nasiTim.hapusBahan(asing));
    }

    @Test
    void gramNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> nasiTim.tambahBahan(beras, -1));
        assertThrows(IllegalArgumentException.class, () -> nasiTim.ubahGramasi(0, -5));
    }

    @Test
    void jumlahPorsiHarusDalamRentang() {
        assertThrows(IllegalArgumentException.class, () -> nasiTim.setJumlahPorsi(0));
        assertThrows(IllegalArgumentException.class, () -> nasiTim.setJumlahPorsi(Makanan.PORSI_MAKS + 1));
    }

    @Test
    void daftarKomposisiTidakBisaDiubahLangsung() {
        assertThrows(UnsupportedOperationException.class, () -> nasiTim.getKomposisiList().clear());
    }
}
