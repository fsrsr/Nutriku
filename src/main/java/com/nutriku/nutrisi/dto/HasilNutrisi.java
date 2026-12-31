package com.nutriku.nutrisi.dto;

import com.nutriku.nutrisi.entity.AkgBalita;
import com.nutriku.nutrisi.entity.KandunganGizi;

import java.util.List;

/**
 * Hasil perhitungan Cek Nutrisi: ringkasan makanan, total gizi, dan persentase terhadap AKG balita.
 *
 * @param namaMakanan   nama makanan yang dihitung
 * @param porsi         jumlah porsi
 * @param totalBerat    total berat semua porsi (gram)
 * @param beratPerPorsi berat satu porsi (gram)
 * @param gizi          total kandungan gizi semua porsi
 * @param rincian       rincian bahan beserta gramasi satu porsi
 */
public record HasilNutrisi(String namaMakanan, int porsi, double totalBerat, double beratPerPorsi,
                           KandunganGizi gizi, List<RincianBahan> rincian) {

    /** @return persentase vitamin A terhadap AKG balita (0 sampai 100) */
    public int persenVitaminA() {
        return AkgBalita.persen(gizi.getVitaminA(), AkgBalita.VITAMIN_A);
    }

    /** @return persentase vitamin C terhadap AKG balita (0 sampai 100) */
    public int persenVitaminC() {
        return AkgBalita.persen(gizi.getVitaminC(), AkgBalita.VITAMIN_C);
    }

    /** @return persentase kalsium terhadap AKG balita (0 sampai 100) */
    public int persenKalsium() {
        return AkgBalita.persen(gizi.getKalsium(), AkgBalita.KALSIUM);
    }

    /** @return persentase zat besi terhadap AKG balita (0 sampai 100) */
    public int persenZatBesi() {
        return AkgBalita.persen(gizi.getZatBesi(), AkgBalita.ZAT_BESI);
    }
}
