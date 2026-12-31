package com.nutriku.nutrisi.entity;

/**
 * Angka kecukupan gizi (AKG) harian balita usia 1 sampai 3 tahun, dipakai untuk menampilkan
 * progress bar di Cek Nutrisi. Nilai mengacu pada AKG Permenkes 28/2019 dan bisa disesuaikan
 * di sini tanpa mengubah bagian lain.
 */
public final class AkgBalita {

    /** Vitamin A (mcg). */
    public static final double VITAMIN_A = 400;
    /** Vitamin C (mg). */
    public static final double VITAMIN_C = 40;
    /** Kalsium (mg). */
    public static final double KALSIUM = 650;
    /** Zat besi (mg). */
    public static final double ZAT_BESI = 7;

    private AkgBalita() {
    }

    /**
     * @param nilai kandungan zat yang dihitung
     * @param akg   angka kecukupan zat tersebut, harus lebih dari 0
     * @return persentase terhadap AKG, dibulatkan dan dibatasi 0 sampai 100
     */
    public static int persen(double nilai, double akg) {
        if (akg <= 0) {
            throw new IllegalArgumentException("AKG harus lebih dari 0.");
        }
        long persen = Math.round(nilai / akg * 100.0);
        return (int) Math.max(0, Math.min(100, persen));
    }
}
