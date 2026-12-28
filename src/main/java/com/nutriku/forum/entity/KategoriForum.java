package com.nutriku.forum.entity;

/**
 * Kategori topik diskusi forum.
 */
public enum KategoriForum {

    /** Makanan pendamping ASI. */
    MPASI("MPASI"),

    /** Kebutuhan gizi anak dan ibu. */
    NUTRISI("Nutrisi"),

    /** Berbagi resep. */
    RESEP("Resep"),

    /** Tinggi, berat, dan perkembangan anak, termasuk stunting. */
    PERTUMBUHAN("Pertumbuhan");

    private final String label;

    KategoriForum(String label) {
        this.label = label;
    }

    /** @return nama kategori untuk tampilan */
    public String getLabel() {
        return label;
    }

    /**
     * Mengubah teks dari URL menjadi kategori, tanpa membedakan huruf besar/kecil.
     *
     * @param teks nilai parameter, contoh "MPASI"
     * @return kategori yang cocok, atau null jika kosong / tidak dikenal (berarti semua kategori)
     */
    public static KategoriForum dariTeks(String teks) {
        if (teks == null) {
            return null;
        }
        for (KategoriForum kategori : values()) {
            if (kategori.name().equalsIgnoreCase(teks.strip())) {
                return kategori;
            }
        }
        return null;
    }
}
