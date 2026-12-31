package com.nutriku.laporan.entity;

import com.nutriku.anak.entity.JenisKelamin;

/**
 * Indikator standar pertumbuhan WHO yang dipakai Nutriku.
 * Kunci tabel TB/U dan BB/U adalah usia (bulan); kunci BB/PB dan BB/TB adalah panjang/tinggi (cm).
 */
public enum IndikatorWho {

    /** Panjang/tinggi badan menurut umur, dasar status stunting. */
    TB_U("tb_u", false),

    /** Berat badan menurut umur. */
    BB_U("bb_u", true),

    /** Berat badan menurut panjang badan (anak di bawah 24 bulan, diukur berbaring). */
    BB_PB("bb_pb", true),

    /** Berat badan menurut tinggi badan (anak 24 bulan ke atas, diukur berdiri). */
    BB_TB("bb_tb", true);

    private final String prefixFile;
    private final boolean berbasisBerat;

    IndikatorWho(String prefixFile, boolean berbasisBerat) {
        this.prefixFile = prefixFile;
        this.berbasisBerat = berbasisBerat;
    }

    /**
     * Nama file CSV di folder resources/who.
     *
     * @param jk jenis kelamin
     * @return contoh "who/tb_u_perempuan.csv"
     */
    public String namaFile(JenisKelamin jk) {
        return "who/" + prefixFile + "_" + (jk == JenisKelamin.LAKI_LAKI ? "laki" : "perempuan") + ".csv";
    }

    /** @return true untuk indikator berat, yang memakai koreksi WHO di luar +/-3 SD */
    public boolean isBerbasisBerat() {
        return berbasisBerat;
    }

    /**
     * Indikator berat menurut panjang/tinggi yang sesuai usia anak.
     *
     * @param usiaBulan usia anak (bulan)
     * @return BB_PB di bawah 24 bulan, selain itu BB_TB
     */
    public static IndikatorWho beratMenurutTinggi(int usiaBulan) {
        return usiaBulan < 24 ? BB_PB : BB_TB;
    }
}
