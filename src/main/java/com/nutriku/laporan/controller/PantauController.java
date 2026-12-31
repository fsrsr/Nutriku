package com.nutriku.laporan.controller;

import com.nutriku.laporan.dto.KunjunganForm;
import com.nutriku.laporan.dto.RingkasanAnakDipantau;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.laporan.service.LaporanService;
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

import java.util.List;

/**
 * Halaman kader: Pantau Anak Berisiko dan rencana kunjungan (F-15).
 */
@Controller
@RequestMapping("/admin/pantau")
public class PantauController {

    private final LaporanService laporanService;

    /**
     * @param laporanService layanan pemantauan
     */
    public PantauController(LaporanService laporanService) {
        this.laporanService = laporanService;
    }

    /**
     * Daftar anak Waspada dan Berisiko. Modal detail dibuka lewat ?detail=idAnak.
     *
     * @param status filter status, kosong untuk semua
     * @param cari   kata kunci nama anak atau orang tua
     * @param urut   "naik" (terendah dulu) atau "turun"
     * @param detail id anak untuk modal detail, boleh kosong
     * @param model  model halaman
     * @return template admin/pantau
     */
    @GetMapping
    public String daftar(@RequestParam(required = false) StatusGizi status,
                         @RequestParam(defaultValue = "") String cari,
                         @RequestParam(defaultValue = "naik") String urut,
                         @RequestParam(required = false) Long detail,
                         Model model) {
        boolean urutNaik = !"turun".equals(urut);
        List<RingkasanAnakDipantau> semuaDipantau = laporanService.daftarAnakDipantau(null, null, true);
        model.addAttribute("activePage", "pantau");
        model.addAttribute("judulHalaman", "Pantau Anak Berisiko");
        model.addAttribute("totalDipantau", semuaDipantau.size());
        model.addAttribute("jumlahWaspada", semuaDipantau.stream().filter(r -> r.status() == StatusGizi.WASPADA).count());
        model.addAttribute("jumlahBerisiko", semuaDipantau.stream().filter(r -> r.status() == StatusGizi.BERISIKO).count());
        model.addAttribute("daftar", laporanService.daftarAnakDipantau(status, cari, urutNaik));
        model.addAttribute("status", status);
        model.addAttribute("cari", cari);
        model.addAttribute("urutNaik", urutNaik);
        if (detail != null) {
            model.addAttribute("detail", laporanService.detailDipantau(detail));
            model.addAttribute("daftarKunjungan", laporanService.daftarKunjungan(detail));
            if (!model.containsAttribute("kunjunganForm")) {
                model.addAttribute("kunjunganForm", new KunjunganForm());
            }
        }
        return "admin/pantau";
    }

    /**
     * Menyimpan rencana kunjungan kader.
     *
     * @param anakId id anak
     * @param form   tanggal dan catatan
     * @param hasil  hasil validasi
     * @param auth   kader yang login
     * @param ra     flash attribute
     * @return kembali ke modal detail anak
     */
    @PostMapping("/{anakId}/kunjungan")
    public String jadwalkan(@PathVariable Long anakId, @Valid @ModelAttribute("kunjunganForm") KunjunganForm form,
                            BindingResult hasil, Authentication auth, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.kunjunganForm", hasil);
            ra.addFlashAttribute("kunjunganForm", form);
            return "redirect:/admin/pantau?detail=" + anakId;
        }
        laporanService.jadwalkanKunjungan(anakId, auth.getName(), form);
        ra.addFlashAttribute("pesanSukses", "Kunjungan tindak lanjut kader dijadwalkan.");
        return "redirect:/admin/pantau?detail=" + anakId;
    }
}
