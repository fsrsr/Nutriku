package com.nutriku.menu.controller;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.User;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.menu.entity.Menu;
import com.nutriku.menu.entity.MenuBalita;
import com.nutriku.menu.entity.WaktuMakan;
import com.nutriku.menu.service.RekomendasiMenuService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/app/menu")
public class MenuController {

    private final RekomendasiMenuService rekomendasiMenuService;
    private final AnakAktifResolver anakAktifResolver;
    private final UserRepository userRepository;
    private final Clock clock;

    public MenuController(
            RekomendasiMenuService rekomendasiMenuService,
            AnakAktifResolver anakAktifResolver,
            UserRepository userRepository,
            Clock clock) {
        this.rekomendasiMenuService = rekomendasiMenuService;
        this.anakAktifResolver = anakAktifResolver;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @GetMapping
    public String rekomendasi(
            Authentication auth,
            HttpSession session,
            Model model,
            @RequestParam(required = false) String sasaran,
            @RequestParam(required = false) JenisKelamin jk,
            @RequestParam(required = false) Integer usia,
            @RequestParam(required = false) Integer usiaBayi) {

        LocalDate hariIni = LocalDate.now(clock);

        Anak anakAktif = anakAktifResolver.cari(auth.getName(), session);

        User pengguna = userRepository.findByEmail(auth.getName())
                .orElse(null);

        OrangTua orangTua = pengguna instanceof OrangTua
                ? (OrangTua) pengguna
                : null;

        Map<WaktuMakan, List<Menu>> rekomendasiBalita =
                buatKelompokKosong();

        Map<WaktuMakan, List<Menu>> rekomendasiIbu =
                buatKelompokKosong();

        // Nilai default form diambil dari anak aktif
        Integer usiaAnakBulan = anakAktif != null
                ? anakAktif.hitungUsiaBulan(hariIni)
                : null;

        // Isian form menggantikan nilai default
        JenisKelamin jkDipakai = jk != null || anakAktif == null
                ? jk
                : anakAktif.getJenisKelamin();
        Integer usiaBalita = usia != null ? usia : usiaAnakBulan;
        Integer usiaBayiDipakai = usiaBayi != null ? usiaBayi : usiaAnakBulan;

        if (usiaBalita != null) {
            rekomendasiBalita = rekomendasiMenuService.rekomendasikan(
                    KriteriaMenu.untukBalita(jkDipakai, usiaBalita));
        }

        boolean tampilkanMenuIbu =
                orangTua != null && orangTua.isMenyusui();

        // Berat badan ibu hanya diambil dari profil (diubah lewat Edit Profil)
        Double beratBadanIbu = tampilkanMenuIbu
                ? orangTua.getBeratBadanIbu()
                : null;

        if (beratBadanIbu != null && usiaBayiDipakai != null) {
            rekomendasiIbu = rekomendasiMenuService.rekomendasikan(
                    KriteriaMenu.untukIbuMenyusui(usiaBayiDipakai, beratBadanIbu));
        }

        model.addAttribute("activePage", "menu");
        model.addAttribute("judulHalaman", "Rekomendasi Menu");

        model.addAttribute("sasaran", sasaran);

        model.addAttribute("anakAktif", anakAktif);
        model.addAttribute("usiaAnakBulan", usiaAnakBulan);
        model.addAttribute("daftarJk", JenisKelamin.values());
        model.addAttribute("jkDipakai", jkDipakai);
        model.addAttribute("usiaBalita", usiaBalita);
        model.addAttribute("usiaBayi", usiaBayiDipakai);
        model.addAttribute("usiaMinBalita", MenuBalita.USIA_MIN_BULAN);
        model.addAttribute("usiaMaksBalita", MenuBalita.USIA_MAKS_BULAN);
        model.addAttribute("usiaAnakTeks",
                anakAktif != null
                        ? anakAktif.getUsiaTeks(hariIni)
                        : null);

        model.addAttribute("waktuMakanList", WaktuMakan.values());

        model.addAttribute("rekomendasi", rekomendasiBalita);

        model.addAttribute("tampilkanMenuIbu", tampilkanMenuIbu);
        model.addAttribute("rekomendasiIbu", rekomendasiIbu);
        model.addAttribute("beratBadanIbu", beratBadanIbu);

        return "app/menu";
    }

    private Map<WaktuMakan, List<Menu>> buatKelompokKosong() {
        Map<WaktuMakan, List<Menu>> hasil =
                new EnumMap<>(WaktuMakan.class);

        for (WaktuMakan waktu : WaktuMakan.values()) {
            hasil.put(waktu, new ArrayList<>());
        }

        return hasil;
    }
}