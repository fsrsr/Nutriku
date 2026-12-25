package com.nutriku.nutrisi.controller;

import com.nutriku.nutrisi.dto.PresetMakanan;
import com.nutriku.nutrisi.service.NutrisiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoint JSON Cek Nutrisi (satu dari dua endpoint JSON aplikasi): pencarian preset makanan
 * untuk autocomplete beserta daftar bahan dan takarannya.
 */
@RestController
@RequestMapping("/api/nutrisi")
public class NutrisiApiController {

    private static final int PANJANG_KATA_MAKS = 100;

    private final NutrisiService nutrisiService;

    /**
     * @param nutrisiService layanan cek nutrisi
     */
    public NutrisiApiController(NutrisiService nutrisiService) {
        this.nutrisiService = nutrisiService;
    }

    /**
     * @param nama potongan nama makanan, kosong berarti semua preset (maksimal 10)
     * @return preset makanan yang cocok beserta komposisinya
     */
    @GetMapping("/cari")
    public List<PresetMakanan> cari(@RequestParam(required = false, defaultValue = "") String nama) {
        String kata = nama.length() > PANJANG_KATA_MAKS ? nama.substring(0, PANJANG_KATA_MAKS) : nama;
        return nutrisiService.cariPreset(kata);
    }
}
