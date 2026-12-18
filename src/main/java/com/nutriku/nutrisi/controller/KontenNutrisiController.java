package com.nutriku.nutrisi.controller;

import com.nutriku.auth.service.PenggunaService;
import com.nutriku.nutrisi.dto.BahanForm;
import com.nutriku.nutrisi.service.BahanMasihDipakaiException;
import com.nutriku.nutrisi.service.NamaBahanDuplikatException;
import com.nutriku.nutrisi.service.NutrisiService;
import jakarta.validation.Valid;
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

/**
 * Kelola Konten admin (F-14) bagian nutrisi: tab Bahan &amp; Gizi.
 * Tab Modul, Soal, dan Menu dikerjakan pemilik fitur masing-masing.
 */
@Controller
@RequestMapping("/admin/konten/bahan")
public class KontenNutrisiController {

    private static final String KE_BAHAN = "redirect:/admin/konten/bahan";

    private final NutrisiService nutrisiService;
    private final PenggunaService penggunaService;

    /**
     * @param nutrisiService  layanan cek nutrisi
     * @param penggunaService layanan pengguna (untuk topbar)
     */
    public KontenNutrisiController(NutrisiService nutrisiService, PenggunaService penggunaService) {
        this.nutrisiService = nutrisiService;
        this.penggunaService = penggunaService;
    }

    /**
     * Tabel bahan. Parameter {@code tambah} atau {@code edit} membuka modal form.
     *
     * @param tambah ada jika modal tambah dibuka
     * @param edit   id bahan yang diedit
     * @param auth   admin yang login
     * @param model  model halaman
     * @return template admin/konten-bahan
     */
    @GetMapping
    public String daftar(@RequestParam(required = false) String tambah,
                         @RequestParam(required = false) Long edit,
                         Authentication auth, Model model) {
        if (edit != null) {
            model.addAttribute("bahanForm", BahanForm.dari(nutrisiService.cariBahan(edit)));
            return tampilkan(auth, model, true, edit);
        }
        model.addAttribute("bahanForm", new BahanForm());
        return tampilkan(auth, model, tambah != null, null);
    }

    /**
     * Menyimpan bahan baru.
     *
     * @param bahanForm data form
     * @param hasil     hasil validasi
     * @param auth      admin yang login
     * @param model     model halaman
     * @param ra        flash attribute
     * @return redirect ke tabel bahan, atau halaman yang sama jika tidak valid
     */
    @PostMapping
    public String tambah(@Valid @ModelAttribute BahanForm bahanForm, BindingResult hasil,
                         Authentication auth, Model model, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            return tampilkan(auth, model, true, null);
        }
        try {
            nutrisiService.tambahBahan(bahanForm);
        } catch (NamaBahanDuplikatException e) {
            hasil.rejectValue("nama", "duplikat", e.getMessage());
            return tampilkan(auth, model, true, null);
        }
        ra.addFlashAttribute("pesanSukses", "Bahan berhasil ditambahkan.");
        return KE_BAHAN;
    }

    /**
     * Menyimpan perubahan bahan.
     *
     * @param id        id bahan
     * @param bahanForm data form
     * @param hasil     hasil validasi
     * @param auth      admin yang login
     * @param model     model halaman
     * @param ra        flash attribute
     * @return redirect ke tabel bahan, atau halaman yang sama jika tidak valid
     */
    @PostMapping("/{id}")
    public String ubah(@PathVariable Long id, @Valid @ModelAttribute BahanForm bahanForm, BindingResult hasil,
                       Authentication auth, Model model, RedirectAttributes ra) {
        nutrisiService.cariBahan(id);
        if (hasil.hasErrors()) {
            return tampilkan(auth, model, true, id);
        }
        try {
            nutrisiService.ubahBahan(id, bahanForm);
        } catch (NamaBahanDuplikatException e) {
            hasil.rejectValue("nama", "duplikat", e.getMessage());
            return tampilkan(auth, model, true, id);
        }
        ra.addFlashAttribute("pesanSukses", "Bahan diperbarui.");
        return KE_BAHAN;
    }

    /**
     * Menghapus bahan yang tidak dipakai makanan atau menu.
     *
     * @param id id bahan
     * @param ra flash attribute
     * @return redirect ke tabel bahan
     */
    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable Long id, RedirectAttributes ra) {
        try {
            nutrisiService.hapusBahan(id);
            ra.addFlashAttribute("pesanSukses", "Bahan dihapus.");
        } catch (BahanMasihDipakaiException e) {
            ra.addFlashAttribute("pesanGagal", e.getMessage());
        }
        return KE_BAHAN;
    }

    private String tampilkan(Authentication auth, Model model, boolean modalTerbuka, Long idEdit) {
        model.addAttribute("currentUser", penggunaService.cariDenganEmail(auth.getName()));
        model.addAttribute("activePage", "konten");
        model.addAttribute("judulHalaman", "Kelola Konten");
        model.addAttribute("tabKonten", "bahan");
        model.addAttribute("modalTerbuka", modalTerbuka);
        model.addAttribute("idEdit", idEdit);
        model.addAttribute("daftarBahan", nutrisiService.semuaBahan());
        return "admin/konten-bahan";
    }
}
