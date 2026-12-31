package com.nutriku.auth;

import com.nutriku.auth.entity.OtpVerifikasi;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OtpVerifikasiTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final LocalDateTime batas = LocalDateTime.of(2026, 12, 13, 10, 5);

    private OtpVerifikasi otp() {
        return new OtpVerifikasi("siti@nutriku.id", encoder.encode("123456"), batas);
    }

    @Test
    void kedaluwarsaTepatPadaBatasWaktu() {
        OtpVerifikasi otp = otp();
        assertFalse(otp.isKedaluwarsa(batas.minusSeconds(1)));
        assertTrue(otp.isKedaluwarsa(batas));
        assertTrue(otp.isKedaluwarsa(batas.plusMinutes(1)));
    }

    @Test
    void periksaMemberiPesanSesuaiKeadaan() {
        OtpVerifikasi otp = otp();
        assertEquals("Kode OTP sudah kedaluwarsa. Silakan kirim ulang kode.",
                otp.periksa("123456", batas, encoder).orElseThrow());
        assertEquals("Kode OTP salah. Sisa percobaan: 4.",
                otp.periksa("000000", batas.minusMinutes(1), encoder).orElseThrow());
        assertTrue(otp.periksa("123456", batas.minusMinutes(1), encoder).isEmpty());
        assertTrue(otp.isTerpakai());
    }

    @Test
    void periksaTerkunciSetelahLimaKaliSalah() {
        OtpVerifikasi otp = otp();
        for (int i = 0; i < 4; i++) {
            otp.periksa("000000", batas.minusMinutes(1), encoder);
        }
        assertEquals("Kode salah 5 kali. Silakan kirim ulang kode OTP.",
                otp.periksa("000000", batas.minusMinutes(1), encoder).orElseThrow());
        assertEquals("Kode salah 5 kali. Silakan kirim ulang kode OTP.",
                otp.periksa("123456", batas.minusMinutes(1), encoder).orElseThrow());
        assertFalse(otp.isTerpakai());
    }

    @Test
    void cocokMenambahPercobaan() {
        OtpVerifikasi otp = otp();
        assertFalse(otp.cocok("000000", encoder));
        assertEquals(1, otp.getPercobaan());
        assertTrue(otp.cocok("123456", encoder));
        assertEquals(2, otp.getPercobaan());
        assertEquals(3, otp.getSisaPercobaan());
    }

    @Test
    void terkunciSetelahLimaKaliSalahDanKodeBenarDitolak() {
        OtpVerifikasi otp = otp();
        for (int i = 0; i < 4; i++) {
            assertFalse(otp.cocok("999999", encoder));
            assertFalse(otp.isTerkunci());
        }
        assertFalse(otp.cocok("999999", encoder));
        assertTrue(otp.isTerkunci());
        assertFalse(otp.cocok("123456", encoder));
        assertEquals(OtpVerifikasi.MAKS_PERCOBAAN, otp.getPercobaan());
    }

    @Test
    void kodeKosongTidakCocok() {
        assertFalse(otp().cocok(null, encoder));
    }
}
