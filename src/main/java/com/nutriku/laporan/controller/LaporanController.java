package com.nutriku.laporan.controller;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.laporan.dto.JenisGrafik;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.laporan.service.LaporanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Halaman laporan pertumbuhan dan risiko stunting anak aktif (F-06).
 */
@Controller
public class LaporanController {

    private final LaporanService laporanService;
    private final AnakAktifResolver anakAktifResolver;

    /**
     * @param laporanService    penyusun data laporan
     * @param anakAktifResolver penentu anak aktif
     */
    public LaporanController(LaporanService laporanService, AnakAktifResolver anakAktifResolver) {
        this.laporanService = laporanService;
        this.anakAktifResolver = anakAktifResolver;
    }

    /**
     * @param jenis   jenis grafik
     * @param rentang 6 atau 12 bulan terakhir
     * @param tahun   tahun data, kosong untuk tahun terbaru yang punya data
     * @param auth    orang tua yang login
     * @param session session (anak aktif)
     * @param model   model halaman
     * @return template app/laporan
     */
    @GetMapping("/app/laporan")
    public String laporan(@RequestParam(defaultValue = "TINGGI") JenisGrafik jenis,
                          @RequestParam(defaultValue = "6") int rentang,
                          @RequestParam(required = false) Integer tahun,
                          Authentication auth, HttpSession session, Model model) {
        model.addAttribute("activePage", "laporan");
        model.addAttribute("judulHalaman", "Laporan Pertumbuhan");
        Anak anak = anakAktifResolver.cari(auth.getName(), session);
        if (anak == null) {
            return "app/laporan";
        }
        int rentangValid = rentang == 12 ? 12 : 6;
        List<Integer> daftarTahun = laporanService.daftarTahun(anak.getId(), auth.getName());
        int tahunValid = tahun != null && daftarTahun.contains(tahun) ? tahun : daftarTahun.getFirst();
        model.addAttribute("anak", anak);
        model.addAttribute("laporan",
                laporanService.buatLaporan(anak.getId(), auth.getName(), jenis, rentangValid, tahunValid));
        model.addAttribute("jenis", jenis);
        model.addAttribute("daftarJenis", JenisGrafik.values());
        model.addAttribute("rentang", rentangValid);
        model.addAttribute("tahun", tahunValid);
        model.addAttribute("daftarTahun", daftarTahun);
        model.addAttribute("daftarStatus", StatusGizi.values());
        return "app/laporan";
    }
}
