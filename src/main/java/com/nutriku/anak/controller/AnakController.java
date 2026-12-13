package com.nutriku.anak.controller;

import com.nutriku.anak.dto.AnakForm;
import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.anak.service.AnakService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.time.Clock;
import java.time.LocalDate;

/**
 * Halaman Data Anak (F-03): daftar, tambah, edit, hapus, dan ganti anak aktif.
 */
@Controller
@RequestMapping("/app/anak")
public class AnakController {

    private static final String TEMPLATE = "app/anak";
    private static final String KE_DAFTAR = "redirect:/app/anak";

    private final AnakService anakService;
    private final AnakAktifResolver anakAktifResolver;
    private final Clock clock;

    /**
     * @param anakService       layanan data anak
     * @param anakAktifResolver pengelola anak aktif di session
     * @param clock             jam aplikasi
     */
    public AnakController(AnakService anakService, AnakAktifResolver anakAktifResolver, Clock clock) {
        this.anakService = anakService;
        this.anakAktifResolver = anakAktifResolver;
        this.clock = clock;
    }

    /**
     * Daftar anak. Parameter {@code tambah} atau {@code edit} membuka modal form.
     *
     * @param tambah ada jika modal tambah dibuka
     * @param edit   id anak yang diedit
     * @param auth   pengguna yang login
     * @param model  model halaman
     * @return template app/anak
     */
    @GetMapping
    public String daftar(@RequestParam(required = false) String tambah,
                         @RequestParam(required = false) Long edit,
                         Authentication auth, Model model) {
        if (edit != null) {
            model.addAttribute("anakForm", AnakForm.dari(anakService.cariMilik(edit, auth.getName())));
            return tampilkan(model, true, edit);
        }
        model.addAttribute("anakForm", new AnakForm());
        return tampilkan(model, tambah != null, null);
    }

    /**
     * Menyimpan anak baru dan menjadikannya anak aktif.
     *
     * @param anakForm data form
     * @param hasil    hasil validasi
     * @param auth     pengguna yang login
     * @param session  session pengguna
     * @param model    model halaman
     * @param ra       flash attribute
     * @return redirect ke daftar, atau halaman yang sama jika tidak valid
     */
    @PostMapping
    public String tambah(@Valid @ModelAttribute AnakForm anakForm, BindingResult hasil,
                         Authentication auth, HttpSession session, Model model, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            return tampilkan(model, true, null);
        }
        Anak baru = anakService.tambah(anakForm, auth.getName());
        anakAktifResolver.pilih(session, baru);
        ra.addFlashAttribute("pesanSukses", "Data anak berhasil ditambahkan.");
        return KE_DAFTAR;
    }

    /**
     * Menyimpan perubahan data anak.
     *
     * @param id       id anak
     * @param anakForm data form
     * @param hasil    hasil validasi
     * @param auth     pengguna yang login
     * @param model    model halaman
     * @param ra       flash attribute
     * @return redirect ke daftar, atau halaman yang sama jika tidak valid
     */
    @PostMapping("/{id}")
    public String ubah(@PathVariable Long id, @Valid @ModelAttribute AnakForm anakForm, BindingResult hasil,
                       Authentication auth, Model model, RedirectAttributes ra) {
        anakService.cariMilik(id, auth.getName());
        if (hasil.hasErrors()) {
            return tampilkan(model, true, id);
        }
        anakService.ubah(id, anakForm, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Data anak diperbarui.");
        return KE_DAFTAR;
    }

    /**
     * Menghapus anak beserta riwayat pengukurannya.
     *
     * @param id   id anak
     * @param auth pengguna yang login
     * @param ra   flash attribute
     * @return redirect ke daftar
     */
    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        anakService.hapus(id, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Data anak dihapus.");
        return KE_DAFTAR;
    }

    /**
     * Mengganti anak aktif (dropdown topbar atau tombol Pilih), lalu kembali ke halaman asal.
     *
     * @param anakId  id anak yang dipilih
     * @param referer halaman asal
     * @param auth    pengguna yang login
     * @param session session pengguna
     * @param ra      flash attribute
     * @return redirect ke halaman asal di bawah /app/
     */
    @PostMapping("/aktif")
    public String pilihAktif(@RequestParam Long anakId,
                             @RequestHeader(value = "Referer", required = false) String referer,
                             Authentication auth, HttpSession session, RedirectAttributes ra) {
        anakAktifResolver.pilih(session, anakService.cariMilik(anakId, auth.getName()));
        ra.addFlashAttribute("pesanSukses", "Profil anak aktif diperbarui.");
        return "redirect:" + halamanAsal(referer);
    }

    private String tampilkan(Model model, boolean modalTerbuka, Long idEdit) {
        model.addAttribute("activePage", "anak");
        model.addAttribute("judulHalaman", "Data Anak");
        model.addAttribute("hariIni", LocalDate.now(clock));
        model.addAttribute("pilihanJenisKelamin", JenisKelamin.values());
        model.addAttribute("modalTerbuka", modalTerbuka);
        model.addAttribute("idEdit", idEdit);
        return TEMPLATE;
    }

    /** Hanya path lokal di bawah /app/ yang diterima, agar tidak bisa dipakai untuk redirect ke situs lain. */
    private String halamanAsal(String referer) {
        try {
            String path = referer == null ? null : URI.create(referer).getPath();
            if (path != null && path.startsWith("/app/")) {
                return path;
            }
        } catch (IllegalArgumentException e) {
            // Referer tidak valid, pakai halaman bawaan
        }
        return "/app/anak";
    }
}
