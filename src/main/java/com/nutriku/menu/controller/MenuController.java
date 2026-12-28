
package com.nutriku.menu.controller;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.User;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.menu.entity.Menu;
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
            @RequestParam(required = false) String sasaran) {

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

        Integer usiaAnakBulan = null;
        Double beratBadanIbu = null;

        if (anakAktif != null) {
            usiaAnakBulan = anakAktif.hitungUsiaBulan(hariIni);

            KriteriaMenu kriteriaBalita = KriteriaMenu.untukBalita(
                    anakAktif.getJenisKelamin(),
                    usiaAnakBulan
            );

            rekomendasiBalita =
                    rekomendasiMenuService.rekomendasikan(kriteriaBalita);
        }

        boolean tampilkanMenuIbu =
                orangTua != null && orangTua.isMenyusui();

        if (tampilkanMenuIbu && anakAktif != null) {
            beratBadanIbu = orangTua.getBeratBadanIbu();

            if (beratBadanIbu != null) {
                KriteriaMenu kriteriaIbu =
                        KriteriaMenu.untukIbuMenyusui(
                                usiaAnakBulan,
                                beratBadanIbu
                        );

                rekomendasiIbu =
                        rekomendasiMenuService.rekomendasikan(kriteriaIbu);
            }
        }

        model.addAttribute("activePage", "menu");
        model.addAttribute("judulHalaman", "Rekomendasi Menu");

        model.addAttribute("sasaran", sasaran);

        model.addAttribute("anakAktif", anakAktif);
        model.addAttribute("usiaAnakBulan", usiaAnakBulan);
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
