package com.nutriku.edukasi;

import com.nutriku.edukasi.dto.QuizSesi;
import com.nutriku.edukasi.entity.ProgresBelajar;
import com.nutriku.edukasi.entity.Modul;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test status quiz di session dan {@link ProgresBelajar#tandaiSelesai}.
 */
class QuizSesiTest {

    @Test
    void alurDuaSoal() {
        QuizSesi sesi = new QuizSesi(1L, "Modul", List.of(10L, 11L));
        assertEquals(1, sesi.getNomorSoal());
        assertEquals(50, sesi.getPersenProgres());
        assertThrows(IllegalStateException.class, sesi::lanjut);

        sesi.catatJawaban('a');
        assertTrue(sesi.isSudahDijawab());
        assertThrows(IllegalStateException.class, () -> sesi.catatJawaban('B'));
        assertTrue(sesi.lanjut());

        assertEquals(11L, sesi.getIdSoalSekarang());
        assertTrue(sesi.isSoalTerakhir());
        sesi.catatJawaban('C');
        assertFalse(sesi.lanjut());
        assertEquals(Map.of(10L, 'A', 11L, 'C'), sesi.getJawaban());
    }

    @Test
    void quizTanpaSoalTidakBisaDimulai() {
        assertThrows(IllegalArgumentException.class, () -> new QuizSesi(1L, "Modul", List.of()));
    }

    @Test
    void tanggalSelesaiPertamaTidakBerubah() {
        OrangTua siti = new OrangTua("Siti", "siti@nutriku.id", "x", "0812", StatusPengguna.KEDUANYA, "RW 05", "05");
        ProgresBelajar progres = new ProgresBelajar(siti, new Modul("Modul", "Uji", "Ringkasan", 4));
        assertFalse(progres.isSelesai());
        progres.tandaiSelesai(LocalDate.of(2026, 12, 1));
        progres.tandaiSelesai(LocalDate.of(2026, 12, 15));
        assertTrue(progres.isSelesai());
        assertEquals(LocalDate.of(2026, 12, 1), progres.getTanggalSelesai());
    }
}
