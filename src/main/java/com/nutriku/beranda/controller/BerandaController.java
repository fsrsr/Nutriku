package com.nutriku.beranda.controller;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.beranda.service.BerandaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Beranda orang tua (F-04).
 */
@Controller
public class BerandaController {

    private final BerandaService berandaService;
    private final AnakAktifResolver anakAktifResolver;

    /**
     * @param berandaService    perangkum data beranda
     * @param anakAktifResolver penentu anak aktif
     */
    public BerandaController(BerandaService berandaService, AnakAktifResolver anakAktifResolver) {
        this.berandaService = berandaService;
        this.anakAktifResolver = anakAktifResolver;
    }

    /**
     * @param auth    orang tua yang login
     * @param session session (anak aktif)
     * @param model   model halaman
     * @return template app/beranda
     */
    @GetMapping("/app/beranda")
    public String beranda(Authentication auth, HttpSession session, Model model) {
        model.addAttribute("activePage", "beranda");
        model.addAttribute("judulHalaman", "Beranda");
        Anak anak = anakAktifResolver.cari(auth.getName(), session);
        if (anak != null) {
            model.addAttribute("anak", anak);
            model.addAttribute("ringkasan", berandaService.ringkasan(auth.getName(), anak.getId()));
        }
        return "app/beranda";
    }

    /**
     * Isi dropdown lonceng (pengingat hari ini). Datanya diisi GlobalControllerAdvice.
     *
     * @return fragment lonceng-isi
     */
    @GetMapping("/app/pengingat-hari-ini")
    public String pengingatHariIni() {
        return "layout/fragments :: lonceng-isi";
    }
}
