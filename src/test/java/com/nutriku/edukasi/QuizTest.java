package com.nutriku.edukasi;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.edukasi.entity.HasilQuiz;
import com.nutriku.edukasi.entity.JawabanTidakValidException;
import com.nutriku.edukasi.entity.Modul;
import com.nutriku.edukasi.entity.Quiz;
import com.nutriku.edukasi.entity.Soal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test {@link Quiz#periksa}: skor, jumlah benar, dan jumlah salah.
 */
class QuizTest {

    private static final LocalDateTime WAKTU = LocalDateTime.of(2026, 12, 15, 10, 0);

    private final OrangTua siti = new OrangTua("Siti Rahma", "siti@nutriku.id", "x", "0812",
            StatusPengguna.KEDUANYA, "RW 05", "05");
    private Quiz quiz;

    @BeforeEach
    void siapkan() {
        Modul modul = new Modul("Mengenal Stunting", "Stunting", "Ringkasan", 4);
        quiz = modul.getQuiz();
        quiz.tambahSoal(soal(1L, 'A'));
        quiz.tambahSoal(soal(2L, 'B'));
        quiz.tambahSoal(soal(3L, 'C'));
    }

    private static Soal soal(Long id, char kunci) {
        Soal s = new Soal("Pertanyaan " + id, "Satu", "Dua", "Tiga", kunci, "Pembahasan");
        ReflectionTestUtils.setField(s, "id", id);
        return s;
    }

    @Test
    void semuaBenarSkor100DanLulus() throws Exception {
        HasilQuiz hasil = quiz.periksa(Map.of(1L, 'A', 2L, 'B', 3L, 'C'), siti, WAKTU);
        assertEquals(100, hasil.getSkor());
        assertEquals(3, hasil.getJumlahBenar());
        assertEquals(0, hasil.getJumlahSalah());
        assertTrue(hasil.isLulus());
        assertSame(siti, hasil.getPengguna());
        assertSame(quiz, hasil.getQuiz());
        assertEquals(WAKTU, hasil.getDikerjakanPada());
    }

    @Test
    void sebagianBenarSkorDibulatkan() throws Exception {
        HasilQuiz hasil = quiz.periksa(Map.of(1L, 'a', 2L, 'C', 3L, 'A'), siti, WAKTU);
        assertEquals(33, hasil.getSkor());
        assertEquals(1, hasil.getJumlahBenar());
        assertEquals(2, hasil.getJumlahSalah());
        assertFalse(hasil.isLulus());
    }

    @Test
    void soalTidakDijawabDihitungSalah() throws Exception {
        HasilQuiz hasil = quiz.periksa(Map.of(1L, 'A', 2L, 'B'), siti, WAKTU);
        assertEquals(67, hasil.getSkor());
        assertEquals(2, hasil.getJumlahBenar());
        assertEquals(1, hasil.getJumlahSalah());
    }

    @Test
    void batasLulusTepat70() throws Exception {
        Modul modul = new Modul("Sepuluh Soal", "Uji", "Ringkasan", 4);
        Quiz sepuluh = modul.getQuiz();
        for (long i = 1; i <= 10; i++) {
            sepuluh.tambahSoal(soal(i, 'A'));
        }
        Map<Long, Character> tujuhBenar = new java.util.HashMap<>();
        for (long i = 1; i <= 10; i++) {
            tujuhBenar.put(i, i <= 7 ? 'A' : 'B');
        }
        HasilQuiz hasil = sepuluh.periksa(tujuhBenar, siti, WAKTU);
        assertEquals(70, hasil.getSkor());
        assertTrue(hasil.isLulus());
    }

    @Test
    void quizTanpaSoalMelemparException() {
        Quiz kosong = new Modul("Kosong", "Uji", "Ringkasan", 4).getQuiz();
        JawabanTidakValidException e = assertThrows(JawabanTidakValidException.class,
                () -> kosong.periksa(Map.of(), siti, WAKTU));
        assertEquals("Quiz ini belum memiliki soal.", e.getMessage());
    }

    @Test
    void penggunaKosongMelemparException() {
        assertThrows(JawabanTidakValidException.class, () -> quiz.periksa(Map.of(), null, WAKTU));
    }

    @Test
    void modulBaruLangsungPunyaQuizKosong() {
        Modul modul = new Modul("Baru", "Uji", "Ringkasan", 4);
        assertSame(modul, modul.getQuiz().getModul());
        assertEquals(0, modul.getQuiz().getJumlahSoal());
    }
}
