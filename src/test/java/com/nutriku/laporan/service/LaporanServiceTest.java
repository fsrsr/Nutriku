package com.nutriku.laporan.service;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.laporan.dto.RingkasanAnakDipantau;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.pengukuran.entity.Pengukuran;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Logika periode laporan dan filter pantau tanpa database. */
class LaporanServiceTest {

    private static RingkasanAnakDipantau anak(String nama, String ortu, double z) {
        return new RingkasanAnakDipantau(1L, nama, "05", "2 thn", JenisKelamin.PEREMPUAN, ortu, "08",
                LocalDate.of(2026, 12, 1), 10, 80, z, StatusGizi.dariZScore(z));
    }

    private final List<RingkasanAnakDipantau> semua = List.of(
            anak("Aisyah", "Siti Rahma", 0.2),
            anak("Nadia", "Ibu Lilis", -2.4),
            anak("Fajar", "Ibu Rina", -1.3),
            anak("Zahra", "Ibu Dewi", -1.8));

    private static List<String> nama(List<RingkasanAnakDipantau> daftar) {
        return daftar.stream().map(RingkasanAnakDipantau::nama).toList();
    }

    @Test
    void pantauTidakMenampilkanAnakNormalDanUrutTerendahDulu() {
        assertEquals(List.of("Nadia", "Zahra", "Fajar"), nama(LaporanService.saring(semua, null, "", true)));
    }

    @Test
    void pantauFilterStatusCariDanUrutTertinggi() {
        assertEquals(List.of("Nadia"), nama(LaporanService.saring(semua, StatusGizi.BERISIKO, null, true)));
        assertEquals(List.of("Fajar"), nama(LaporanService.saring(semua, null, " RINA ", true)));
        assertEquals(List.of("Zahra"), nama(LaporanService.saring(semua, null, "zah", true)));
        assertEquals(List.of("Fajar", "Zahra"), nama(LaporanService.saring(semua, StatusGizi.WASPADA, "", false)));
    }

    @Test
    void periodeLaporanMengikutiTahunDanRentang() {
        List<Pengukuran> ukur = List.of(
                new Pengukuran(LocalDate.of(2025, 11, 10), 8, 70, null),
                new Pengukuran(LocalDate.of(2026, 1, 10), 8.5, 72, null),
                new Pengukuran(LocalDate.of(2026, 7, 10), 9, 75, null),
                new Pengukuran(LocalDate.of(2026, 12, 10), 10, 78, null));
        assertEquals(List.of(LocalDate.of(2026, 7, 10), LocalDate.of(2026, 12, 10)),
                LaporanService.pilihPeriode(ukur, 6, 2026).stream().map(Pengukuran::getTanggalUkur).toList());
        assertEquals(3, LaporanService.pilihPeriode(ukur, 12, 2026).size());
        assertEquals(1, LaporanService.pilihPeriode(ukur, 12, 2025).size());
        assertEquals(0, LaporanService.pilihPeriode(ukur, 6, 2024).size());
    }
}
