package com.nutriku.edukasi;

import com.nutriku.edukasi.entity.Soal;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test {@link Soal}: cek jawaban, daftar pilihan, dan validasi kunci.
 */
class SoalTest {

    @Test
    void isBenarTidakMembedakanHurufBesarKecil() {
        Soal soal = new Soal("Kapan MPASI dimulai?", "4 bulan", "6 bulan", "9 bulan", 'b', "Usia 6 bulan.");
        assertTrue(soal.isBenar('B'));
        assertTrue(soal.isBenar('b'));
        assertFalse(soal.isBenar('A'));
        assertEquals('B', soal.getKunci());
        assertEquals("6 bulan", soal.getTeksKunci());
    }

    @Test
    void soalTigaPilihanTidakMenampilkanPilihanD() {
        Soal soal = new Soal("Pertanyaan", "A1", "B1", "C1", 'A', "Pembahasan");
        assertEquals(List.of("A1", "B1", "C1"), soal.getPilihan());
    }

    @Test
    void soalEmpatPilihan() {
        Soal soal = new Soal("Pertanyaan", "A1", "B1", "C1", "D1", 'D', "Pembahasan");
        assertEquals(4, soal.getPilihan().size());
        assertTrue(soal.isBenar('D'));
        assertEquals('D', soal.hurufKe(3));
    }

    @Test
    void kunciDiLuarPilihanDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new Soal("Pertanyaan", "A1", "B1", "C1", 'D', "Pembahasan"));
        assertThrows(IllegalArgumentException.class,
                () -> new Soal("Pertanyaan", "A1", "B1", "C1", 'X', "Pembahasan"));
    }

    @Test
    void pertanyaanKosongDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new Soal(" ", "A1", "B1", "C1", 'A', "Pembahasan"));
    }
}
