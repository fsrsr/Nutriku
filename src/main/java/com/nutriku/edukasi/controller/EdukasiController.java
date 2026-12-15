package com.nutriku.edukasi.controller;

import com.nutriku.edukasi.dto.DaftarModul;
import com.nutriku.edukasi.dto.QuizSesi;
import com.nutriku.edukasi.entity.HasilQuiz;
import com.nutriku.edukasi.entity.JawabanTidakValidException;
import com.nutriku.edukasi.entity.Modul;
import com.nutriku.edukasi.service.EdukasiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Halaman Edukasi dan Quiz untuk orang tua (F-10): daftar modul, detail modul,
 * quiz satu soal per layar, dan halaman hasil.
 */
@Controller
@RequestMapping("/app/edukasi")
public class EdukasiController {

    private static final String KE_DAFTAR = "redirect:/app/edukasi";
    private static final String KE_QUIZ = "redirect:/app/edukasi/quiz";
    private static final String TAB_SELESAI = "selesai";

    private final EdukasiService edukasiService;

    /**
     * @param edukasiService layanan edukasi
     */
    public EdukasiController(EdukasiService edukasiService) {
        this.edukasiService = edukasiService;
    }

    /**
     * Daftar modul dengan tab Topik / Topik Selesai dan pencarian.
     *
     * @param tab   "selesai" untuk tab Topik Selesai, selain itu tab Topik
     * @param cari  kata kunci pencarian
     * @param auth  pengguna yang login
     * @param model model halaman
     * @return template app/edukasi/daftar
     */
    @GetMapping
    public String daftar(@RequestParam(required = false) String tab,
                         @RequestParam(required = false) String cari,
                         Authentication auth, Model model) {
        boolean tabSelesai = TAB_SELESAI.equals(tab);
        DaftarModul daftar = edukasiService.daftarModul(auth.getName(), tabSelesai, cari);
        model.addAttribute("daftar", daftar);
        model.addAttribute("tabSelesai", tabSelesai);
        model.addAttribute("cari", cari == null ? "" : cari);
        siapkan(model);
        return "app/edukasi/daftar";
    }

    /**
     * Detail modul: video, poin penting, dan tombol mulai quiz.
     *
     * @param id    id modul
     * @param auth  pengguna yang login
     * @param model model halaman
     * @return template app/edukasi/modul
     */
    @GetMapping("/{id}")
    public String modul(@PathVariable Long id, Authentication auth, Model model) {
        Modul modul = edukasiService.cariModul(id);
        model.addAttribute("modul", modul);
        model.addAttribute("selesai", edukasiService.isSelesai(auth.getName(), modul));
        siapkan(model);
        return "app/edukasi/modul";
    }

    /**
     * Memulai (atau mengulang) quiz sebuah modul.
     *
     * @param id      id modul
     * @param session session pengguna
     * @param ra      flash attribute
     * @return redirect ke halaman quiz
     */
    @PostMapping("/{id}/quiz")
    public String mulaiQuiz(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        try {
            session.setAttribute(QuizSesi.KUNCI_SESSION, edukasiService.mulaiQuiz(id));
            return KE_QUIZ;
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("pesanGagal", e.getMessage());
            return "redirect:/app/edukasi/" + id;
        }
    }

    /**
     * Menampilkan soal yang sedang dikerjakan.
     *
     * @param session session pengguna
     * @param model   model halaman
     * @return template app/edukasi/quiz, atau kembali ke daftar jika tidak ada quiz berjalan
     */
    @GetMapping("/quiz")
    public String quiz(HttpSession session, Model model) {
        QuizSesi sesi = ambilSesi(session);
        if (sesi == null) {
            return KE_DAFTAR;
        }
        model.addAttribute("sesi", sesi);
        model.addAttribute("soal", edukasiService.cariSoal(sesi.getIdSoalSekarang()));
        siapkan(model);
        return "app/edukasi/quiz";
    }

    /**
     * "Periksa Jawaban": mencatat jawaban soal yang tampil lalu menampilkan pembahasannya.
     *
     * @param jawaban huruf jawaban yang dipilih
     * @param session session pengguna
     * @param ra      flash attribute
     * @return redirect ke halaman quiz
     */
    @PostMapping("/quiz/periksa")
    public String periksa(@RequestParam(required = false) String jawaban, HttpSession session,
                          RedirectAttributes ra) {
        QuizSesi sesi = ambilSesi(session);
        if (sesi == null) {
            return KE_DAFTAR;
        }
        if (jawaban == null || jawaban.length() != 1) {
            ra.addFlashAttribute("pesanGagal", "Pilih salah satu jawaban terlebih dahulu.");
            return KE_QUIZ;
        }
        try {
            edukasiService.jawabSoal(sesi, jawaban.charAt(0));
            session.setAttribute(QuizSesi.KUNCI_SESSION, sesi);
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("pesanGagal", e.getMessage());
        }
        return KE_QUIZ;
    }

    /**
     * Lanjut ke soal berikutnya, atau menilai quiz jika soal terakhir sudah dijawab.
     *
     * @param auth    pengguna yang login
     * @param session session pengguna
     * @param ra      flash attribute
     * @return redirect ke soal berikutnya atau ke halaman hasil
     */
    @PostMapping("/quiz/lanjut")
    public String lanjut(Authentication auth, HttpSession session, RedirectAttributes ra) {
        QuizSesi sesi = ambilSesi(session);
        if (sesi == null) {
            return KE_DAFTAR;
        }
        try {
            if (sesi.lanjut()) {
                session.setAttribute(QuizSesi.KUNCI_SESSION, sesi);
                return KE_QUIZ;
            }
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("pesanGagal", e.getMessage());
            return KE_QUIZ;
        }
        try {
            HasilQuiz hasil = edukasiService.selesaikanQuiz(sesi, auth.getName());
            return "redirect:/app/edukasi/hasil/" + hasil.getId();
        } catch (JawabanTidakValidException e) {
            ra.addFlashAttribute("pesanGagal", e.getMessage());
            return "redirect:/app/edukasi/" + sesi.getModulId();
        } finally {
            session.removeAttribute(QuizSesi.KUNCI_SESSION);
        }
    }

    /**
     * Membatalkan quiz yang sedang berjalan.
     *
     * @param session session pengguna
     * @return redirect ke detail modul
     */
    @PostMapping("/quiz/batal")
    public String batal(HttpSession session) {
        QuizSesi sesi = ambilSesi(session);
        session.removeAttribute(QuizSesi.KUNCI_SESSION);
        return sesi == null ? KE_DAFTAR : "redirect:/app/edukasi/" + sesi.getModulId();
    }

    /**
     * Halaman hasil quiz (skor, jumlah benar dan salah).
     *
     * @param id    id hasil quiz
     * @param auth  pengguna yang login
     * @param model model halaman
     * @return template app/edukasi/hasil
     */
    @GetMapping("/hasil/{id}")
    public String hasil(@PathVariable Long id, Authentication auth, Model model) {
        model.addAttribute("hasil", edukasiService.cariHasilMilik(id, auth.getName()));
        siapkan(model);
        return "app/edukasi/hasil";
    }

    private QuizSesi ambilSesi(HttpSession session) {
        Object sesi = session.getAttribute(QuizSesi.KUNCI_SESSION);
        return sesi instanceof QuizSesi quizSesi ? quizSesi : null;
    }

    private void siapkan(Model model) {
        model.addAttribute("activePage", "edukasi");
        model.addAttribute("judulHalaman", "Edukasi & Quiz");
    }
}
