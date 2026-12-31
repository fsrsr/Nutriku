package com.nutriku.forum.controller;

import com.nutriku.forum.dto.KomentarForm;
import com.nutriku.forum.dto.PostinganForm;
import com.nutriku.forum.entity.KategoriForum;
import com.nutriku.forum.service.ForumService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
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
 * Halaman Forum Diskusi (F-11): daftar, buat diskusi, detail, komentar, suka, dan hapus.
 * Dibuka orang tua dan admin (moderasi), hak menulis dan menghapus diperiksa di {@link ForumService}.
 */
@Controller
@RequestMapping("/app/forum")
public class ForumController {

    private static final String KE_DAFTAR = "redirect:/app/forum";
    private static final String TAB_POPULER = "populer";

    private final ForumService forumService;

    /**
     * @param forumService layanan forum
     */
    public ForumController(ForumService forumService) {
        this.forumService = forumService;
    }

    /**
     * Daftar diskusi. Parameter {@code buat} membuka modal buat diskusi.
     *
     * @param kategori filter kategori, kosong berarti semua
     * @param q        kata kunci judul
     * @param tab      "populer" untuk urut jumlah suka, selain itu terbaru
     * @param buat     ada jika modal buat diskusi dibuka
     * @param auth     pengguna yang login
     * @param model    model halaman
     * @return template app/forum/daftar
     */
    @GetMapping
    public String daftar(@RequestParam(required = false) String kategori,
                         @RequestParam(required = false) String q,
                         @RequestParam(required = false) String tab,
                         @RequestParam(required = false) String buat,
                         Authentication auth, Model model) {
        model.addAttribute("postinganForm", new PostinganForm());
        return tampilkanDaftar(kategori, q, tab, buat != null, auth, model);
    }

    /**
     * Menerbitkan diskusi baru.
     *
     * @param postinganForm data form
     * @param hasil         hasil validasi
     * @param auth          pengguna yang login
     * @param model         model halaman
     * @param ra            flash attribute
     * @return redirect ke diskusi baru, atau daftar dengan modal terbuka jika tidak valid
     */
    @PostMapping
    public String buat(@Valid @ModelAttribute PostinganForm postinganForm, BindingResult hasil,
                       Authentication auth, Model model, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            return tampilkanDaftar(null, null, null, true, auth, model);
        }
        Long id = forumService.buat(postinganForm, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Diskusi berhasil diterbitkan.");
        return keDetail(id);
    }

    /**
     * @param id    id postingan
     * @param auth  pengguna yang login
     * @param model model halaman
     * @return template app/forum/detail
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication auth, Model model) {
        model.addAttribute("komentarForm", new KomentarForm());
        return tampilkanDetail(id, auth, model);
    }

    /**
     * Mengirim komentar.
     *
     * @param id           id postingan
     * @param komentarForm data form
     * @param hasil        hasil validasi
     * @param auth         pengguna yang login
     * @param model        model halaman
     * @param ra           flash attribute
     * @return redirect ke detail, atau halaman yang sama jika tidak valid
     */
    @PostMapping("/{id}/komentar")
    public String komentari(@PathVariable Long id, @Valid @ModelAttribute KomentarForm komentarForm,
                            BindingResult hasil, Authentication auth, Model model, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            return tampilkanDetail(id, auth, model);
        }
        forumService.komentari(id, komentarForm, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Komentar ditambahkan.");
        return keDetail(id);
    }

    /**
     * Suka atau batal suka pada postingan, lalu kembali ke halaman asal.
     *
     * @param id         id postingan
     * @param dariDaftar true jika tombol ditekan di halaman daftar
     * @param kategori   filter kategori yang sedang aktif di daftar
     * @param q          kata kunci yang sedang aktif di daftar
     * @param tab        tab yang sedang aktif di daftar
     * @param auth       pengguna yang login
     * @param ra         parameter redirect
     * @return redirect ke daftar (dengan filter yang sama) atau ke detail
     */
    @PostMapping("/{id}/suka")
    public String sukaiPostingan(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean dariDaftar,
                                 @RequestParam(required = false) String kategori,
                                 @RequestParam(required = false) String q,
                                 @RequestParam(required = false) String tab,
                                 Authentication auth, RedirectAttributes ra) {
        try {
            forumService.sukaiPostingan(id, auth.getName());
        } catch (DataIntegrityViolationException e) {
            // Tombol ditekan dua kali bersamaan: suka pertama sudah tersimpan, tidak perlu pesan gagal
        }
        if (!dariDaftar) {
            return keDetail(id);
        }
        tambahJikaTerisi(ra, "kategori", kategori);
        tambahJikaTerisi(ra, "q", q);
        tambahJikaTerisi(ra, "tab", tab);
        return KE_DAFTAR + "#diskusi-" + id;
    }

    /**
     * Menghapus postingan beserta komentarnya.
     *
     * @param id   id postingan
     * @param auth pengguna yang login
     * @param ra   flash attribute
     * @return redirect ke daftar
     */
    @PostMapping("/{id}/hapus")
    public String hapusPostingan(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        forumService.hapusPostingan(id, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Diskusi dihapus.");
        return KE_DAFTAR;
    }

    /**
     * Suka atau batal suka pada komentar.
     *
     * @param id   id komentar
     * @param auth pengguna yang login
     * @return redirect ke detail postingannya
     */
    @PostMapping("/komentar/{id}/suka")
    public String sukaiKomentar(@PathVariable Long id, Authentication auth) {
        try {
            return keDetail(forumService.sukaiKomentar(id, auth.getName())) + "#komentar-" + id;
        } catch (DataIntegrityViolationException e) {
            // Tombol ditekan dua kali bersamaan: suka pertama sudah tersimpan
            return KE_DAFTAR;
        }
    }

    /**
     * Menghapus komentar.
     *
     * @param id   id komentar
     * @param auth pengguna yang login
     * @param ra   flash attribute
     * @return redirect ke detail postingannya
     */
    @PostMapping("/komentar/{id}/hapus")
    public String hapusKomentar(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Long postinganId = forumService.hapusKomentar(id, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Komentar dihapus.");
        return keDetail(postinganId);
    }

    private String tampilkanDaftar(String kategori, String q, String tab, boolean modalTerbuka,
                                   Authentication auth, Model model) {
        KategoriForum pilihan = KategoriForum.dariTeks(kategori);
        boolean populer = TAB_POPULER.equals(tab);
        isiHalaman(model);
        model.addAttribute("daftar", forumService.daftar(pilihan, q, populer, auth.getName()));
        model.addAttribute("pilihanKategori", KategoriForum.values());
        model.addAttribute("kategori", pilihan == null ? "" : pilihan.name());
        model.addAttribute("q", q == null ? "" : q.strip());
        model.addAttribute("tab", populer ? TAB_POPULER : "");
        model.addAttribute("modalTerbuka", modalTerbuka);
        return "app/forum/daftar";
    }

    private String tampilkanDetail(Long id, Authentication auth, Model model) {
        isiHalaman(model);
        model.addAttribute("detail", forumService.detail(id, auth.getName()));
        return "app/forum/detail";
    }

    private void isiHalaman(Model model) {
        model.addAttribute("activePage", "forum");
        model.addAttribute("judulHalaman", "Forum Diskusi");
    }

    private static String keDetail(Long id) {
        return KE_DAFTAR + "/" + id;
    }

    private static void tambahJikaTerisi(RedirectAttributes ra, String nama, String nilai) {
        if (nilai != null && !nilai.isBlank()) {
            ra.addAttribute(nama, nilai);
        }
    }
}
