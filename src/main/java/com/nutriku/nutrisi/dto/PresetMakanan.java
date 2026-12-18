package com.nutriku.nutrisi.dto;

import com.nutriku.nutrisi.entity.KomposisiBahan;
import com.nutriku.nutrisi.entity.Makanan;

import java.util.List;

/**
 * Preset makanan beserta komposisinya, dikirim sebagai JSON oleh {@code GET /api/nutrisi/cari}.
 *
 * @param id    id makanan
 * @param nama  nama makanan
 * @param porsi jumlah porsi bawaan
 * @param bahan daftar bahan dan gramasinya
 */
public record PresetMakanan(Long id, String nama, int porsi, List<BarisPreset> bahan) {

    /**
     * Satu bahan di dalam preset.
     *
     * @param bahanId id bahan makanan
     * @param nama    nama bahan
     * @param gram    gramasi untuk satu porsi
     */
    public record BarisPreset(Long bahanId, String nama, double gram) {
    }

    /**
     * @param makanan makanan yang komposisinya bisa dibaca
     * @return preset untuk dikirim ke browser
     */
    public static PresetMakanan dari(Makanan makanan) {
        List<BarisPreset> baris = makanan.getKomposisiList().stream()
                .map((KomposisiBahan k) -> new BarisPreset(k.getBahan().getId(), k.getBahan().getNama(), k.getGram()))
                .toList();
        return new PresetMakanan(makanan.getId(), makanan.getNama(), makanan.getJumlahPorsi(), baris);
    }
}
