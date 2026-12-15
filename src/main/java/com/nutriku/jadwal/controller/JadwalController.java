package com.nutriku.jadwal.controller;

import com.nutriku.anak.entity.Anak;
import com.nutriku.common.util.FormatUtil;
import com.nutriku.jadwal.dto.JadwalForm;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.service.JadwalService;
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

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Halaman Jadwal &amp; Pengingat (F-07): kalender bulanan, daftar pengingat gabungan,
 * form tambah jadwal/reminder, dan hapus dengan pemeriksaan kepemilikan.
 */
@Controller
@RequestMapping("/app/jadwal")
public class JadwalController {

    private static final String TEMPLATE = "app/jadwal";
    private static final DateTimeFormatter FORMAT_BULAN_LABEL =
            DateTimeFormatter.ofPattern("MMMM yyyy", FormatUtil.LOCALE_ID);
    private static final List<String> NAMA_HARI = List.of("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab");

    private final JadwalService jadwalService;
    private final Clock clock;

    /**
     * @param jadwalService layanan jadwal dan pengingat
     * @param clock         jam aplikasi
     */
    public JadwalController(JadwalService jadwalService, Clock clock) {
        this.jadwalService = jadwalService;
        this.clock = clock;
    }

    /**
     * Menampilkan kalender bulanan dan daftar pengingat milik orang tua yang login.
     *
     * @param bulan  parameter bulan format YYYY-MM, opsional (default bulan saat ini)
     * @param tambah ada jika modal tambah dibuka
     * @param auth   pengguna yang login
     * @param model  model halaman
     * @return template {@code app/jadwal}
     */
    @GetMapping
    public String halaman(@RequestParam(required = false) String bulan,
                          @RequestParam(required = false) String tambah,
                          Authentication auth, Model model) {
        YearMonth bulanAktif = parseBulan(bulan);
        Anak anakAktif = (Anak) model.getAttribute("anakAktif");
        Long anakAktifId = anakAktif == null ? null : anakAktif.getId();
        model.addAttribute("jadwalForm", JadwalForm.bawaan(LocalDate.now(clock), anakAktifId));
        return tampilkan(model, auth.getName(), bulanAktif, tambah != null);
    }

    /**
     * Menyimpan jadwal atau pengingat baru dari form modal.
     *
     * @param jadwalForm data form
     * @param hasil      hasil validasi Bean Validation
     * @param bulan      bulan kalender yang sedang dilihat
     * @param auth       pengguna yang login
     * @param model      model halaman
     * @param ra         flash attribute
     * @return redirect ke halaman jadwal, atau render ulang modal jika validasi gagal
     */
    @PostMapping
    public String simpan(@Valid @ModelAttribute JadwalForm jadwalForm, BindingResult hasil,
                         @RequestParam(required = false) String bulan,
                         Authentication auth, Model model, RedirectAttributes ra) {
        YearMonth bulanAktif = parseBulan(bulan);
        Optional<String> galatAturan = jadwalService.validasiAturan(jadwalForm);
        galatAturan.ifPresent(pesan -> hasil.rejectValue("anakId", "wajib", pesan));

        if (hasil.hasErrors()) {
            return tampilkan(model, auth.getName(), bulanAktif, true);
        }

        try {
            jadwalService.simpan(jadwalForm, auth.getName());
        } catch (IllegalArgumentException ex) {
            hasil.rejectValue("kategori", "tidakValid", ex.getMessage());
            return tampilkan(model, auth.getName(), bulanAktif, true);
        }

        YearMonth tujuan = jadwalForm.getTanggal() != null
                ? YearMonth.from(jadwalForm.getTanggal()) : bulanAktif;
        ra.addFlashAttribute("pesanSukses", "Jadwal berhasil ditambahkan.");
        return redirectKeBulan(tujuan);
    }

    /**
     * Menghapus jadwal (Posyandu atau Imunisasi) milik orang tua yang login.
     *
     * @param id    id jadwal
     * @param bulan bulan kalender aktif untuk redirect kembali
     * @param auth  pengguna yang login
     * @param ra    flash attribute
     * @return redirect ke halaman jadwal
     */
    @PostMapping("/jadwal/{id}/hapus")
    public String hapusJadwal(@PathVariable Long id,
                              @RequestParam(required = false) String bulan,
                              Authentication auth, RedirectAttributes ra) {
        jadwalService.hapusJadwal(id, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Jadwal dihapus.");
        return redirectKeBulan(parseBulan(bulan));
    }

    /**
     * Menghapus pengingat (sekali atau berulang) milik orang tua yang login.
     *
     * @param id    id pengingat
     * @param bulan bulan kalender aktif untuk redirect kembali
     * @param auth  pengguna yang login
     * @param ra    flash attribute
     * @return redirect ke halaman jadwal
     */
    @PostMapping("/reminder/{id}/hapus")
    public String hapusReminder(@PathVariable Long id,
                                @RequestParam(required = false) String bulan,
                                Authentication auth, RedirectAttributes ra) {
        jadwalService.hapusReminder(id, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Pengingat dihapus.");
        return redirectKeBulan(parseBulan(bulan));
    }

    private String tampilkan(Model model, String email, YearMonth bulanAktif, boolean modalTerbuka) {
        model.addAttribute("activePage", "jadwal");
        model.addAttribute("judulHalaman", "Jadwal & Reminder");
        model.addAttribute("bulanAktif", bulanAktif.toString());
        model.addAttribute("bulanSebelumnya", bulanAktif.minusMonths(1).toString());
        model.addAttribute("bulanBerikutnya", bulanAktif.plusMonths(1).toString());
        model.addAttribute("labelBulan", bulanAktif.atDay(1).format(FORMAT_BULAN_LABEL));
        model.addAttribute("namaHari", NAMA_HARI);
        model.addAttribute("kalender", jadwalService.buatKalender(email, bulanAktif));
        model.addAttribute("daftarPengingat", jadwalService.daftarPengingatHalaman(email));
        model.addAttribute("pilihanPengulangan", Pengulangan.values());
        model.addAttribute("modalTerbuka", modalTerbuka);
        return TEMPLATE;
    }

    private YearMonth parseBulan(String bulan) {
        if (bulan != null && !bulan.isBlank()) {
            try {
                return YearMonth.parse(bulan.strip());
            } catch (DateTimeParseException e) {
                // Parameter bulan tidak valid, pakai bulan sekarang
            }
        }
        return YearMonth.now(clock);
    }

    private String redirectKeBulan(YearMonth bulan) {
        return "redirect:/app/jadwal?bulan=" + bulan;
    }
}
