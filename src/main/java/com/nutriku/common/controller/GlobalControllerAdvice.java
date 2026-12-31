package com.nutriku.common.controller;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.anak.service.AnakService;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.User;
import com.nutriku.auth.service.PenggunaService;
import com.nutriku.jadwal.dto.ItemPengingat;
import com.nutriku.jadwal.service.JadwalService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * Menambahkan data layout bersama (currentUser, daftarAnak, anakAktif, pengingatHariIni)
 * ke model semua halaman /app/**.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    private final PenggunaService penggunaService;
    private final AnakService anakService;
    private final AnakAktifResolver anakAktifResolver;
    private final JadwalService jadwalService;

    /**
     * @param penggunaService   layanan pengguna
     * @param anakService       layanan data anak
     * @param anakAktifResolver pengelola anak aktif
     * @param jadwalService     layanan jadwal dan pengingat
     */
    public GlobalControllerAdvice(PenggunaService penggunaService, AnakService anakService,
                                  AnakAktifResolver anakAktifResolver, JadwalService jadwalService) {
        this.penggunaService = penggunaService;
        this.anakService = anakService;
        this.anakAktifResolver = anakAktifResolver;
        this.jadwalService = jadwalService;
    }

    /**
     * @param model   model halaman
     * @param auth    pengguna yang login, null untuk pengunjung
     * @param request request saat ini
     */
    @ModelAttribute
    public void isiDataLayout(Model model, Authentication auth, HttpServletRequest request) {
        String uri = request.getRequestURI().substring(request.getContextPath().length());
        if (auth == null || !(uri.startsWith("/app/") || uri.startsWith("/admin/"))) {
            return;
        }
        User pengguna = penggunaService.cariDenganEmail(auth.getName());
        model.addAttribute("currentUser", pengguna);
        if (pengguna instanceof OrangTua orangTua) {
            List<Anak> daftarAnak = anakService.daftarAnak(auth.getName());
            model.addAttribute("daftarAnak", daftarAnak);
            model.addAttribute("anakAktif", anakAktifResolver.tentukan(daftarAnak, request.getSession()));
            List<ItemPengingat> pengingatHariIni = jadwalService.pengingatHariIni(orangTua);
            model.addAttribute("pengingatHariIni", pengingatHariIni);
            model.addAttribute("jumlahPengingatHariIni", pengingatHariIni.size());
        }
    }
}
