package com.nutriku.admin.service;

import com.nutriku.admin.dto.RingkasanDashboard;
import com.nutriku.admin.repository.DashboardRepository;
import com.nutriku.laporan.dto.RingkasanAnakDipantau;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.laporan.service.LaporanService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Menyusun angka dashboard kader dari data asli (tanpa angka contoh).
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    /** Jumlah aktivitas pengukuran terbaru yang ditampilkan. */
    public static final int JUMLAH_AKTIVITAS = 5;

    private final DashboardRepository dashboardRepository;
    private final LaporanService laporanService;

    /**
     * @param dashboardRepository query hitung dan aktivitas
     * @param laporanService      status terakhir tiap anak
     */
    public DashboardService(DashboardRepository dashboardRepository, LaporanService laporanService) {
        this.dashboardRepository = dashboardRepository;
        this.laporanService = laporanService;
    }

    /** @return ringkasan dashboard */
    public RingkasanDashboard ringkasan() {
        Map<StatusGizi, Long> perStatus = hitungPerStatus(laporanService.ringkasanSemuaAnak());
        long totalAnak = dashboardRepository.hitungAnak();
        long sudahDiukur = perStatus.values().stream().mapToLong(Long::longValue).sum();
        List<RingkasanDashboard.Aktivitas> aktivitas = dashboardRepository
                .pengukuranTerbaru(PageRequest.of(0, JUMLAH_AKTIVITAS)).stream()
                .map(p -> new RingkasanDashboard.Aktivitas(p.getAnak().getNama(), p.getAnak().getOrangTua().getRw(),
                        p.getTanggalUkur(),
                        p.getPenilaian() == null ? null : p.getPenilaian().getZTbU(),
                        p.getPenilaian() == null ? null : p.getPenilaian().getStatus()))
                .toList();
        return new RingkasanDashboard(dashboardRepository.hitungOrangTua(), totalAnak,
                perStatus.getOrDefault(StatusGizi.NORMAL, 0L),
                perStatus.getOrDefault(StatusGizi.WASPADA, 0L),
                perStatus.getOrDefault(StatusGizi.BERISIKO, 0L),
                Math.max(0, totalAnak - sudahDiukur), aktivitas);
    }

    /**
     * @param semua status terakhir tiap anak
     * @return jumlah anak per status
     */
    static Map<StatusGizi, Long> hitungPerStatus(List<RingkasanAnakDipantau> semua) {
        return semua.stream().collect(Collectors.groupingBy(RingkasanAnakDipantau::status, Collectors.counting()));
    }
}
