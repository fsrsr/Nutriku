package com.nutriku.laporan.entity;

import com.nutriku.anak.entity.JenisKelamin;

/**
 * Satu baris tabel LMS standar WHO (value object, bukan entity).
 * Rumus LMS: z = ((x / M)^L - 1) / (L * S), atau z = ln(x / M) / S jika L = 0.
 */
public final class StandarWho {

    private static final double BATAS_SD = 3.0;

    private final IndikatorWho indikator;
    private final JenisKelamin jenisKelamin;
    private final double kunci;
    private final double l;
    private final double m;
    private final double s;

    /**
     * @param indikator    indikator WHO
     * @param jenisKelamin jenis kelamin
     * @param kunci        usia (bulan) atau panjang/tinggi (cm)
     * @param l            parameter L (Box-Cox power)
     * @param m            parameter M (median)
     * @param s            parameter S (koefisien variasi)
     */
    public StandarWho(IndikatorWho indikator, JenisKelamin jenisKelamin, double kunci, double l, double m, double s) {
        this.indikator = indikator;
        this.jenisKelamin = jenisKelamin;
        this.kunci = kunci;
        this.l = l;
        this.m = m;
        this.s = s;
    }

    /**
     * Menghitung Z-score sebuah ukuran. Untuk indikator berat di luar +/-3 SD dipakai
     * koreksi WHO (jarak antar-SD tetap), sesuai dokumen WHO Child Growth Standards.
     *
     * @param x ukuran anak (cm atau kg)
     * @return Z-score
     */
    public double zScore(double x) {
        double z = zLms(x);
        if (!indikator.isBerbasisBerat() || Math.abs(z) <= BATAS_SD) {
            return z;
        }
        if (z > BATAS_SD) {
            double sd3 = nilaiPadaSd(BATAS_SD);
            return BATAS_SD + (x - sd3) / (sd3 - nilaiPadaSd(2));
        }
        double sd3neg = nilaiPadaSd(-BATAS_SD);
        return -BATAS_SD + (x - sd3neg) / (nilaiPadaSd(-2) - sd3neg);
    }

    /**
     * Ukuran pada Z-score tertentu, misalnya median (0) atau garis -2 SD.
     *
     * @param sd nilai Z-score
     * @return ukuran (cm atau kg)
     */
    public double nilaiPadaSd(double sd) {
        if (l == 0) {
            return m * Math.exp(s * sd);
        }
        return m * Math.pow(1 + l * s * sd, 1 / l);
    }

    private double zLms(double x) {
        if (l == 0) {
            return Math.log(x / m) / s;
        }
        return (Math.pow(x / m, l) - 1) / (l * s);
    }

    /** @return indikator WHO */
    public IndikatorWho getIndikator() {
        return indikator;
    }

    /** @return jenis kelamin */
    public JenisKelamin getJenisKelamin() {
        return jenisKelamin;
    }

    /** @return usia (bulan) atau panjang/tinggi (cm) */
    public double getKunci() {
        return kunci;
    }

    /** @return parameter L */
    public double getL() {
        return l;
    }

    /** @return parameter M (median) */
    public double getM() {
        return m;
    }

    /** @return parameter S */
    public double getS() {
        return s;
    }
}
