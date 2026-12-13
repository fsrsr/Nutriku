package com.nutriku.auth.controller;

import com.nutriku.auth.service.PenggunaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Halaman awal SEMENTARA setelah login (hanya sapaan).
 * Diganti BerandaController dan AdminDashboardController di Tahap 11.
 */
@Controller
public class HalamanAwalSementaraController {

    private final PenggunaService penggunaService;

    /**
     * @param penggunaService layanan data pengguna
     */
    public HalamanAwalSementaraController(PenggunaService penggunaService) {
        this.penggunaService = penggunaService;
    }

    /**
     * Beranda orang tua.
     *
     * @param auth  pengguna yang login
     * @param model model halaman
     * @return template app/beranda
     */
    @GetMapping("/app/beranda")
    public String beranda(Authentication auth, Model model) {
        siapkanModel(auth, model, "beranda", "Beranda");
        return "app/beranda";
    }

    /**
     * Dashboard admin / kader.
     *
     * @param auth  pengguna yang login
     * @param model model halaman
     * @return template admin/dashboard
     */
    @GetMapping("/admin/dashboard")
    public String dashboard(Authentication auth, Model model) {
        siapkanModel(auth, model, "dashboard", "Dashboard Kader");
        return "admin/dashboard";
    }

    private void siapkanModel(Authentication auth, Model model, String halaman, String judul) {
        model.addAttribute("currentUser", penggunaService.cariDenganEmail(auth.getName()));
        model.addAttribute("activePage", halaman);
        model.addAttribute("judulHalaman", judul);
    }
}
