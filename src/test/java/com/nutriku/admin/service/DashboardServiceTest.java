package com.nutriku.admin.service;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.laporan.dto.RingkasanAnakDipantau;
import com.nutriku.laporan.entity.StatusGizi;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DashboardServiceTest {

    private static RingkasanAnakDipantau anak(double z) {
        return new RingkasanAnakDipantau(1L, "A", null, "1 thn", JenisKelamin.LAKI_LAKI, "B", "08",
                LocalDate.of(2026, 1, 1), 10, 80, z, StatusGizi.dariZScore(z));
    }

    @Test
    void hitungPerStatusDariPengukuranTerakhir() {
        Map<StatusGizi, Long> hasil = DashboardService.hitungPerStatus(List.of(anak(0.1), anak(-1.0), anak(-1.5), anak(-2.5), anak(-3)));
        assertEquals(2L, hasil.get(StatusGizi.NORMAL));
        assertEquals(1L, hasil.get(StatusGizi.WASPADA));
        assertEquals(2L, hasil.get(StatusGizi.BERISIKO));
        assertNull(DashboardService.hitungPerStatus(List.of()).get(StatusGizi.NORMAL));
    }
}
