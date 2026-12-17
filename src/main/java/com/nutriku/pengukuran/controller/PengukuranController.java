package com.nutriku.pengukuran.controller;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.anak.service.AnakService;
import com.nutriku.pengukuran.dto.PengukuranForm;
import com.nutriku.pengukuran.entity.Pengukuran;
import com.nutriku.pengukuran.service.PengukuranService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Halaman Catatan Pengukuran (F-05).
 */
@Controller
@RequestMapping("/app/pengukuran")
public class PengukuranController {

    private static final String TEMPLATE_DAFTAR = "app/pengukuran";
    private static final String TEMPLATE_FORM = "app/pengukuran-form";

    private final PengukuranService pengukuranService;
    private final AnakService anakService;
    private final AnakAktifResolver anakAktifResolver;
    private final Clock clock;

    public PengukuranController(
            PengukuranService pengukuranService,
            AnakService anakService,
            AnakAktifResolver anakAktifResolver,
            Clock clock) {

        this.pengukuranService = pengukuranService;
        this.anakService = anakService;
        this.anakAktifResolver = anakAktifResolver;
        this.clock = clock;
    }

    /**
     * Menampilkan riwayat pengukuran anak.
     */
    @GetMapping
    public String daftar(
            @RequestParam(required = false) Long anakId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            @RequestParam(required = false) String kataKunci,
            Authentication auth,
            HttpSession session,
            Model model) {

        List<Anak> daftarAnak = anakService.daftarAnak(auth.getName());
        Anak anakAktif = anakAktifResolver.tentukan(daftarAnak, session);

        Anak anakTerpilih = anakId == null
                ? anakAktif
                : anakService.cariMilik(anakId, auth.getName());

        List<Pengukuran> daftarPengukuran = anakTerpilih == null
                ? List.of()
                : pengukuranService.daftarRiwayat(
                        anakTerpilih.getId(), tanggal, kataKunci, auth.getName());

        model.addAttribute("activePage", "pengukuran");
        model.addAttribute("judulHalaman", "Catatan Pengukuran");
        model.addAttribute("daftarAnak", daftarAnak);
        model.addAttribute("anakAktif", anakAktif);
        model.addAttribute("anakTerpilih", anakTerpilih);
        model.addAttribute("daftarPengukuran", daftarPengukuran);
        model.addAttribute("tanggal", tanggal);
        model.addAttribute("kataKunci", kataKunci);

        return TEMPLATE_DAFTAR;
    }

    /**
     * Menampilkan formulir pengukuran baru.
     */
    @GetMapping("/tambah")
    public String formTambah(
            Authentication auth,
            HttpSession session,
            Model model,
            RedirectAttributes ra) {

        List<Anak> daftarAnak = anakService.daftarAnak(auth.getName());

        if (daftarAnak.isEmpty()) {
            ra.addFlashAttribute(
                    "pesanGagal", "Tambahkan data anak terlebih dahulu.");
            return "redirect:/app/anak?tambah=1";
        }

        Anak anakAktif = anakAktifResolver.tentukan(daftarAnak, session);

        PengukuranForm form = new PengukuranForm();
        form.setAnakId(anakAktif.getId());
        form.setTanggalUkur(LocalDate.now(clock));

        model.addAttribute("pengukuranForm", form);
        isiModelForm(model, daftarAnak, anakAktif);

        return TEMPLATE_FORM;
    }

    /**
     * Menyimpan catatan pengukuran baru.
     */
    @PostMapping
    public String tambah(
            @Valid @ModelAttribute("pengukuranForm") PengukuranForm form,
            BindingResult hasil,
            Authentication auth,
            HttpSession session,
            Model model,
            RedirectAttributes ra) {

        List<Anak> daftarAnak = anakService.daftarAnak(auth.getName());
        Anak anakAktif = anakAktifResolver.tentukan(daftarAnak, session);

        if (hasil.hasErrors()) {
            isiModelForm(model, daftarAnak, anakAktif);
            return TEMPLATE_FORM;
        }

        try {
            Pengukuran tersimpan = pengukuranService.tambah(form, auth.getName());

            ra.addFlashAttribute(
                    "pesanSukses", "Catatan pengukuran berhasil disimpan.");

            return "redirect:/app/pengukuran?anakId="
                    + tersimpan.getAnak().getId();

        } catch (IllegalArgumentException ex) {
            hasil.reject("pengukuran", ex.getMessage());
            isiModelForm(model, daftarAnak, anakAktif);
            return TEMPLATE_FORM;
        }
    }

    /**
     * Menghapus catatan pengukuran milik anak yang dapat diakses pengguna.
     */
    @PostMapping("/{id}/hapus")
    public String hapus(
            @PathVariable Long id,
            Authentication auth,
            RedirectAttributes ra) {

        pengukuranService.hapus(id, auth.getName());

        ra.addFlashAttribute(
                "pesanSukses", "Catatan pengukuran berhasil dihapus.");

        return "redirect:/app/pengukuran";
    }

    /**
     * Menyiapkan data pendukung formulir.
     */
    private void isiModelForm(
            Model model,
            List<Anak> daftarAnak,
            Anak anakAktif) {

        model.addAttribute("activePage", "pengukuran");
        model.addAttribute("judulHalaman", "Tambah Catatan Pengukuran");
        model.addAttribute("daftarAnak", daftarAnak);
        model.addAttribute("anakAktif", anakAktif);
        model.addAttribute("hariIni", LocalDate.now(clock));
    }
}
