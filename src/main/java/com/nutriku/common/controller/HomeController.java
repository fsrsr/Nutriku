package com.nutriku.common.controller;

import com.nutriku.auth.service.PenggunaService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Menampilkan halaman publik (landing).
 */
@Controller
public class HomeController {

    private final PenggunaService penggunaService;

    /**
     * @param penggunaService layanan data pengguna, untuk mencari halaman awal
     */
    public HomeController(PenggunaService penggunaService) {
        this.penggunaService = penggunaService;
    }

    /**
     * Halaman landing Nutriku. Pengguna yang sudah login diarahkan ke halaman awal sesuai peran.
     *
     * @param auth   pengguna yang login, null atau anonim untuk pengunjung
     * @param keluar ada jika baru saja logout
     * @param model  model halaman
     * @return template public/landing atau redirect ke halaman awal
     */
    @GetMapping("/")
    public String landing(Authentication auth, @RequestParam(required = false) String keluar, Model model) {
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String halamanAwal = penggunaService.halamanAwal(auth.getName());
            if (!"/".equals(halamanAwal)) {
                return "redirect:" + halamanAwal;
            }
        }
        if (keluar != null) {
            model.addAttribute("pesanSukses", "Anda telah keluar dari akun.");
        }
        return "public/landing";
    }
}
