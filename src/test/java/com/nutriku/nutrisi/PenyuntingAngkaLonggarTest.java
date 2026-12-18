package com.nutriku.nutrisi;

import com.nutriku.nutrisi.controller.PenyuntingAngkaLonggar;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test pengubah angka longgar untuk form Cek Nutrisi: kolom kosong, koma desimal, dan teks bukan angka.
 */
class PenyuntingAngkaLonggarTest {

    private static Object desimal(String teks) {
        PenyuntingAngkaLonggar p = PenyuntingAngkaLonggar.untukDesimal();
        p.setAsText(teks);
        return p.getValue();
    }

    private static Object bulat(String teks) {
        PenyuntingAngkaLonggar p = PenyuntingAngkaLonggar.untukBulat();
        p.setAsText(teks);
        return p.getValue();
    }

    @Test
    void kosongAtauNullMenjadiNol() {
        assertEquals(0.0, desimal(""));
        assertEquals(0.0, desimal("   "));
        assertEquals(0.0, desimal(null));
        assertEquals(0, bulat(""));
    }

    @Test
    void angkaBiasaDanKomaDesimalDibaca() {
        assertEquals(12.5, desimal("12.5"));
        assertEquals(12.5, desimal("12,5"));
        assertEquals(50.0, desimal(" 50 "));
        assertEquals(3, bulat("3"));
    }

    @Test
    void pecahanPadaPorsiDibulatkanKeBawah() {
        assertEquals(2, bulat("2.9"));
    }

    @Test
    void bukanAngkaMenjadiNolTanpaError() {
        assertEquals(0.0, desimal("abc"));
        assertEquals(0.0, desimal("NaN"));
        assertEquals(0, bulat("tiga"));
    }

    @Test
    void negatifDanRaksasaDiteruskanAgarDikoreksiSetterDto() {
        assertEquals(-20.0, desimal("-20"));
        assertEquals(Integer.MAX_VALUE, bulat("1e20"));
    }

    @Test
    void getAsTextKosongJikaBelumAdaNilai() {
        assertEquals("", PenyuntingAngkaLonggar.untukDesimal().getAsText());
    }
}
