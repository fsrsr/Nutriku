package com.nutriku.menu.controller;

import com.nutriku.auth.service.PenggunaService;
import com.nutriku.common.service.FileStorageService;
import com.nutriku.menu.entity.Menu;
import com.nutriku.menu.entity.MenuBalita;
import com.nutriku.menu.entity.MenuIbuMenyusui;
import com.nutriku.menu.entity.WaktuMakan;
import com.nutriku.menu.repository.MenuRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/konten/menu")
public class KontenMenuController {

    private final MenuRepository menuRepository;
    private final FileStorageService fileStorageService;
    private final PenggunaService penggunaService;

    public KontenMenuController(
            MenuRepository menuRepository,
            FileStorageService fileStorageService,
            PenggunaService penggunaService) {
        this.menuRepository = menuRepository;
        this.fileStorageService = fileStorageService;
        this.penggunaService = penggunaService;
    }

    @GetMapping
    public String tampilkan(
            Model model,
            Authentication authentication,
            @RequestParam(required = false) Long idEdit) {

        model.addAttribute("currentUser",
                penggunaService.cariDenganEmail(authentication.getName()));
        model.addAttribute("activePage", "konten");
        model.addAttribute("judulHalaman", "Kelola Konten");
        model.addAttribute("tabKonten", "menu");
        model.addAttribute("daftarMenu",
                menuRepository.cariSemuaDenganBahan());
        model.addAttribute("menuEdit", idEdit == null
                ? null : menuRepository.findById(idEdit).orElse(null));
        model.addAttribute("waktuMakanList", WaktuMakan.values());

        return "admin/konten-menu";
    }

    @PostMapping
    public String tambah(
            @RequestParam String nama,
            @RequestParam(required = false) String deskripsi,
            @RequestParam WaktuMakan waktuMakan,
            @RequestParam double kalori,
            @RequestParam(required = false) String labelGizi,
            @RequestParam String sasaran,
            @RequestParam(required = false, defaultValue = "12") int usiaMinBulan,
            @RequestParam(required = false, defaultValue = "59") int usiaMaksBulan,
            @RequestParam(required = false, defaultValue = "40") double bbIbuMin,
            @RequestParam(required = false, defaultValue = "90") double bbIbuMaks,
            @RequestParam(required = false) MultipartFile foto,
            RedirectAttributes ra) {

        Menu menu = buatMenu(nama, deskripsi, waktuMakan, kalori,
                labelGizi, sasaran, usiaMinBulan, usiaMaksBulan,
                bbIbuMin, bbIbuMaks);

        if (foto != null && !foto.isEmpty()) {
            menu.setFotoPath(fileStorageService.simpan(foto, "menu"));
        }

        menuRepository.save(menu);
        ra.addFlashAttribute("pesanSukses",
                "Menu berhasil ditambahkan.");

        return "redirect:/admin/konten/menu";
    }

    @PostMapping("/{id}")
    public String ubah(
            @PathVariable Long id,
            @RequestParam String nama,
            @RequestParam(required = false) String deskripsi,
            @RequestParam WaktuMakan waktuMakan,
            @RequestParam double kalori,
            @RequestParam(required = false) String labelGizi,
            @RequestParam String sasaran,
            @RequestParam(required = false, defaultValue = "12") int usiaMinBulan,
            @RequestParam(required = false, defaultValue = "59") int usiaMaksBulan,
            @RequestParam(required = false, defaultValue = "40") double bbIbuMin,
            @RequestParam(required = false, defaultValue = "90") double bbIbuMaks,
            @RequestParam(required = false) MultipartFile foto,
            RedirectAttributes ra) {

        Menu menu = menuRepository.findById(id).orElse(null);

        if (menu == null) {
            ra.addFlashAttribute("pesanGagal",
                    "Menu tidak ditemukan.");
            return "redirect:/admin/konten/menu";
        }

        if (!menu.getSasaran().equals(sasaran)) {
            ra.addFlashAttribute("pesanGagal",
                    "Sasaran menu tidak dapat diubah saat mengedit.");
            return "redirect:/admin/konten/menu";
        }

        menu.setNama(nama);
        menu.setDeskripsi(deskripsi);
        menu.setWaktuMakan(waktuMakan);
        menu.setKalori(kalori);
        menu.setLabelGizi(labelGizi);

        if (menu instanceof MenuBalita balita) {
            balita.setUsiaMinBulan(usiaMinBulan);
            balita.setUsiaMaksBulan(usiaMaksBulan);
        }

        if (menu instanceof MenuIbuMenyusui ibu) {
            ibu.setUsiaBayiMinBulan(usiaMinBulan);
            ibu.setUsiaBayiMaksBulan(usiaMaksBulan);
            ibu.setBbIbuMin(bbIbuMin);
            ibu.setBbIbuMaks(bbIbuMaks);
        }

        if (foto != null && !foto.isEmpty()) {
            String fotoLama = menu.getFotoPath();
            String fotoBaru = fileStorageService.simpan(foto, "menu");

            menu.setFotoPath(fotoBaru);

            if (fotoLama != null && fotoLama.startsWith("menu/")) {
                fileStorageService.hapus(fotoLama);
            }
        }

        menuRepository.save(menu);
        ra.addFlashAttribute("pesanSukses",
                "Menu berhasil diperbarui.");

        return "redirect:/admin/konten/menu";
    }

    @PostMapping("/{id}/hapus")
    public String hapus(
            @PathVariable Long id,
            RedirectAttributes ra) {

        Menu menu = menuRepository.findById(id).orElse(null);

        if (menu == null) {
            ra.addFlashAttribute("pesanGagal",
                    "Menu tidak ditemukan.");
            return "redirect:/admin/konten/menu";
        }

        String foto = menu.getFotoPath();

        menuRepository.delete(menu);

        if (foto != null && foto.startsWith("menu/")) {
            fileStorageService.hapus(foto);
        }

        ra.addFlashAttribute("pesanSukses",
                "Menu berhasil dihapus.");

        return "redirect:/admin/konten/menu";
    }

    private Menu buatMenu(
            String nama,
            String deskripsi,
            WaktuMakan waktuMakan,
            double kalori,
            String labelGizi,
            String sasaran,
            int usiaMinBulan,
            int usiaMaksBulan,
            double bbIbuMin,
            double bbIbuMaks) {

        if ("Balita".equalsIgnoreCase(sasaran)) {
            return new MenuBalita(
                    nama, deskripsi, waktuMakan, kalori,
                    labelGizi, usiaMinBulan, usiaMaksBulan);
        }

        if ("Ibu Menyusui".equalsIgnoreCase(sasaran)) {
            return new MenuIbuMenyusui(
                    nama, deskripsi, waktuMakan, kalori,
                    labelGizi, usiaMinBulan, usiaMaksBulan,
                    bbIbuMin, bbIbuMaks);
        }

        throw new IllegalArgumentException(
                "Sasaran menu tidak valid.");
    }
}
