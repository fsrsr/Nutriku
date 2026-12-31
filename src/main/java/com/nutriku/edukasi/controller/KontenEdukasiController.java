package com.nutriku.edukasi.controller;

import com.nutriku.auth.service.PenggunaService;
import com.nutriku.common.exception.BerkasTidakValidException;
import com.nutriku.edukasi.dto.ModulForm;
import com.nutriku.edukasi.dto.SoalForm;
import com.nutriku.edukasi.service.EdukasiService;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Kelola Konten admin (F-14) bagian edukasi: tab Modul Edukasi dan Soal Quiz.
 * Tab Data Menu dan Bahan & Gizi dikerjakan pemilik fitur masing-masing.
 */
@Controller
@RequestMapping("/admin/konten")
public class KontenEdukasiController {

    private static final String KE_MODUL = "redirect:/admin/konten/modul";
    private static final String KE_SOAL = "redirect:/admin/konten/soal";

    private final EdukasiService edukasiService;
    private final PenggunaService penggunaService;

    /**
     * @param edukasiService  layanan edukasi
     * @param penggunaService layanan pengguna (untuk topbar)
     */
    public KontenEdukasiController(EdukasiService edukasiService, PenggunaService penggunaService) {
        this.edukasiService = edukasiService;
        this.penggunaService = penggunaService;
    }

    /**
     * Menu "Kelola Konten" di sidebar membuka tab pertama (Modul Edukasi).
     *
     * @return redirect ke tab modul
     */
    @GetMapping
    public String awal() {
        return KE_MODUL;
    }

    // ==================== Modul ====================

    /**
     * Tabel modul. Parameter {@code tambah} atau {@code edit} membuka modal form.
     *
     * @param tambah ada jika modal tambah dibuka
     * @param edit   id modul yang diedit
     * @param auth   admin yang login
     * @param model  model halaman
     * @return template admin/konten-modul
     */
    @GetMapping("/modul")
    public String daftarModul(@RequestParam(required = false) String tambah,
                              @RequestParam(required = false) Long edit,
                              Authentication auth, Model model) {
        if (edit != null) {
            model.addAttribute("modulForm", ModulForm.dari(edukasiService.cariModul(edit)));
            return tampilkanModul(auth, model, true, edit);
        }
        model.addAttribute("modulForm", new ModulForm());
        return tampilkanModul(auth, model, tambah != null, null);
    }

    /**
     * Menyimpan modul baru.
     *
     * @param modulForm data form
     * @param hasil     hasil validasi
     * @param gambar    gambar modul, boleh kosong
     * @param auth      admin yang login
     * @param model     model halaman
     * @param ra        flash attribute
     * @return redirect ke tabel modul, atau halaman yang sama jika tidak valid
     */
    @PostMapping("/modul")
    public String tambahModul(@Valid @ModelAttribute ModulForm modulForm, BindingResult hasil,
                              @RequestParam(required = false) MultipartFile gambar,
                              Authentication auth, Model model, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            return tampilkanModul(auth, model, true, null);
        }
        try {
            edukasiService.tambahModul(modulForm, gambar);
        } catch (BerkasTidakValidException e) {
            hasil.reject("gambar", e.getMessage());
            return tampilkanModul(auth, model, true, null);
        }
        ra.addFlashAttribute("pesanSukses", "Modul berhasil ditambahkan.");
        return KE_MODUL;
    }

    /**
     * Menyimpan perubahan modul.
     *
     * @param id        id modul
     * @param modulForm data form
     * @param hasil     hasil validasi
     * @param gambar    gambar baru, kosong berarti tidak diganti
     * @param auth      admin yang login
     * @param model     model halaman
     * @param ra        flash attribute
     * @return redirect ke tabel modul, atau halaman yang sama jika tidak valid
     */
    @PostMapping("/modul/{id}")
    public String ubahModul(@PathVariable Long id, @Valid @ModelAttribute ModulForm modulForm, BindingResult hasil,
                            @RequestParam(required = false) MultipartFile gambar,
                            Authentication auth, Model model, RedirectAttributes ra) {
        edukasiService.cariModul(id);
        if (hasil.hasErrors()) {
            return tampilkanModul(auth, model, true, id);
        }
        try {
            edukasiService.ubahModul(id, modulForm, gambar);
        } catch (BerkasTidakValidException e) {
            hasil.reject("gambar", e.getMessage());
            return tampilkanModul(auth, model, true, id);
        }
        ra.addFlashAttribute("pesanSukses", "Modul diperbarui.");
        return KE_MODUL;
    }

    /**
     * Menghapus modul beserta soal, hasil quiz, dan progres pengguna.
     *
     * @param id id modul
     * @param ra flash attribute
     * @return redirect ke tabel modul
     */
    @PostMapping("/modul/{id}/hapus")
    public String hapusModul(@PathVariable Long id, RedirectAttributes ra) {
        edukasiService.hapusModul(id);
        ra.addFlashAttribute("pesanSukses", "Modul dihapus.");
        return KE_MODUL;
    }

    // ==================== Soal ====================

    /**
     * Tabel soal. Parameter {@code tambah} atau {@code edit} membuka modal form.
     *
     * @param tambah ada jika modal tambah dibuka
     * @param edit   id soal yang diedit
     * @param auth   admin yang login
     * @param model  model halaman
     * @return template admin/konten-soal
     */
    @GetMapping("/soal")
    public String daftarSoal(@RequestParam(required = false) String tambah,
                             @RequestParam(required = false) Long edit,
                             Authentication auth, Model model) {
        if (edit != null) {
            model.addAttribute("soalForm", SoalForm.dari(edukasiService.cariSoalLengkap(edit)));
            return tampilkanSoal(auth, model, true, edit);
        }
        model.addAttribute("soalForm", new SoalForm());
        return tampilkanSoal(auth, model, tambah != null, null);
    }

    /**
     * Menyimpan soal baru.
     *
     * @param soalForm data form
     * @param hasil    hasil validasi
     * @param auth     admin yang login
     * @param model    model halaman
     * @param ra       flash attribute
     * @return redirect ke tabel soal, atau halaman yang sama jika tidak valid
     */
    @PostMapping("/soal")
    public String tambahSoal(@Valid @ModelAttribute SoalForm soalForm, BindingResult hasil,
                             Authentication auth, Model model, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            return tampilkanSoal(auth, model, true, null);
        }
        edukasiService.tambahSoal(soalForm);
        ra.addFlashAttribute("pesanSukses", "Soal berhasil ditambahkan.");
        return KE_SOAL;
    }

    /**
     * Menyimpan perubahan soal.
     *
     * @param id       id soal
     * @param soalForm data form
     * @param hasil    hasil validasi
     * @param auth     admin yang login
     * @param model    model halaman
     * @param ra       flash attribute
     * @return redirect ke tabel soal, atau halaman yang sama jika tidak valid
     */
    @PostMapping("/soal/{id}")
    public String ubahSoal(@PathVariable Long id, @Valid @ModelAttribute SoalForm soalForm, BindingResult hasil,
                           Authentication auth, Model model, RedirectAttributes ra) {
        edukasiService.cariSoal(id);
        if (hasil.hasErrors()) {
            return tampilkanSoal(auth, model, true, id);
        }
        edukasiService.ubahSoal(id, soalForm);
        ra.addFlashAttribute("pesanSukses", "Soal diperbarui.");
        return KE_SOAL;
    }

    /**
     * @param id id soal
     * @param ra flash attribute
     * @return redirect ke tabel soal
     */
    @PostMapping("/soal/{id}/hapus")
    public String hapusSoal(@PathVariable Long id, RedirectAttributes ra) {
        edukasiService.hapusSoal(id);
        ra.addFlashAttribute("pesanSukses", "Soal dihapus.");
        return KE_SOAL;
    }

    // ==================== Bantuan ====================

    private String tampilkanModul(Authentication auth, Model model, boolean modalTerbuka, Long idEdit) {
        siapkan(auth, model, "modul", modalTerbuka, idEdit);
        model.addAttribute("daftarModul", edukasiService.semuaModul());
        return "admin/konten-modul";
    }

    private String tampilkanSoal(Authentication auth, Model model, boolean modalTerbuka, Long idEdit) {
        siapkan(auth, model, "soal", modalTerbuka, idEdit);
        model.addAttribute("daftarSoal", edukasiService.semuaSoal());
        model.addAttribute("daftarModul", edukasiService.semuaModul());
        return "admin/konten-soal";
    }

    private void siapkan(Authentication auth, Model model, String tab, boolean modalTerbuka, Long idEdit) {
        model.addAttribute("currentUser", penggunaService.cariDenganEmail(auth.getName()));
        model.addAttribute("activePage", "konten");
        model.addAttribute("judulHalaman", "Kelola Konten");
        model.addAttribute("tabKonten", tab);
        model.addAttribute("modalTerbuka", modalTerbuka);
        model.addAttribute("idEdit", idEdit);
    }
}
