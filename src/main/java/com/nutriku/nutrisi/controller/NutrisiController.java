package com.nutriku.nutrisi.controller;

import com.nutriku.nutrisi.dto.HitungNutrisiForm;
import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.service.NutrisiService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Halaman Cek Nutrisi Makanan untuk orang tua (F-09).
 * Tidak ada data yang disimpan, jadi POST langsung menampilkan hasil (tanpa redirect).
 */
@Controller
@RequestMapping("/app/nutrisi")
public class NutrisiController {

    private final NutrisiService nutrisiService;

    /**
     * @param nutrisiService layanan cek nutrisi
     */
    public NutrisiController(NutrisiService nutrisiService) {
        this.nutrisiService = nutrisiService;
    }

    /**
     * Membuat kolom angka form (gramasi dan porsi) tidak pernah menolak input: kolom kosong atau
     * bukan angka dianggap 0, lalu dikoreksi ke batas wajar oleh setter di DTO. Tanpa ini, kolom
     * gram yang dikosongkan pengguna membuat permintaan ditolak dengan HTTP 400.
     *
     * @param binder pengikat data untuk model attribute "form"
     */
    @InitBinder("form")
    public void aturPengikat(WebDataBinder binder) {
        binder.registerCustomEditor(double.class, PenyuntingAngkaLonggar.untukDesimal());
        binder.registerCustomEditor(int.class, PenyuntingAngkaLonggar.untukBulat());
    }

    /**
     * Menampilkan kalkulator dengan preset makanan pertama.
     *
     * @param model model halaman
     * @return template app/nutrisi
     */
    @GetMapping
    public String halaman(Model model) {
        return tampilkan(model, nutrisiService.formAwal());
    }

    /**
     * Menghitung ulang gizi setelah pengguna mengubah form atau menekan salah satu tombol aksi.
     *
     * @param form  isi form kalkulator
     * @param aksi  "tambah" (tambah bahan), "muat" (muat preset dari nama makanan), atau kosong
     * @param hapus urutan baris bahan yang dihapus, kosong jika tidak ada
     * @param model model halaman
     * @return template app/nutrisi
     */
    @PostMapping
    public String hitung(@ModelAttribute("form") HitungNutrisiForm form,
                         @RequestParam(required = false) String aksi,
                         @RequestParam(required = false) Integer hapus,
                         Model model) {
        return tampilkan(model, nutrisiService.terapkanAksi(form, aksi, hapus));
    }

    private String tampilkan(Model model, HitungNutrisiForm form) {
        List<BahanMakanan> daftarBahan = nutrisiService.semuaBahan();
        model.addAttribute("form", form);
        model.addAttribute("hasil", nutrisiService.hitung(form));
        model.addAttribute("daftarBahan", daftarBahan);
        model.addAttribute("namaBahan", daftarBahan.stream()
                .collect(Collectors.toMap(BahanMakanan::getId, BahanMakanan::getNama, (a, b) -> a)));
        model.addAttribute("daftarPreset", nutrisiService.cariPreset(""));
        model.addAttribute("activePage", "nutrisi");
        model.addAttribute("judulHalaman", "Cek Nutrisi Makanan");
        return "app/nutrisi";
    }
}
