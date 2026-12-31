package com.nutriku.laporan.service;

import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.laporan.entity.IndikatorWho;
import com.nutriku.laporan.entity.StandarWho;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Tabel LMS standar WHO Child Growth Standards, dimuat dari resources/who/*.csv saat aplikasi mulai.
 * Dipakai PenghitungZScoreWho (Z-score) dan LaporanService (garis median dan -2 SD di grafik).
 */
@Component
public class TabelWho {

    private final Map<IndikatorWho, Map<JenisKelamin, NavigableMap<Double, StandarWho>>> tabel =
            new EnumMap<>(IndikatorWho.class);

    /** Memuat semua tabel. Gagal start dengan pesan jelas jika ada file yang hilang. */
    public TabelWho() {
        for (IndikatorWho indikator : IndikatorWho.values()) {
            Map<JenisKelamin, NavigableMap<Double, StandarWho>> perJk = new EnumMap<>(JenisKelamin.class);
            for (JenisKelamin jk : JenisKelamin.values()) {
                perJk.put(jk, muat(indikator, jk));
            }
            tabel.put(indikator, perJk);
        }
    }

    /**
     * Mencari baris standar dengan kunci persis.
     *
     * @param indikator indikator WHO
     * @param jk        jenis kelamin
     * @param kunci     usia (bulan) atau panjang/tinggi (cm, kelipatan 0,5)
     * @return baris standar, kosong jika di luar tabel
     */
    public Optional<StandarWho> cari(IndikatorWho indikator, JenisKelamin jk, double kunci) {
        return Optional.ofNullable(tabel.get(indikator).get(jk).get(kunci));
    }

    /**
     * Baris standar menurut usia.
     *
     * @param indikator TB_U atau BB_U
     * @param jk        jenis kelamin
     * @param usiaBulan usia (bulan)
     * @return baris standar
     * @throws DiLuarRentangWhoException jika usia di luar 0 sampai 60 bulan
     */
    public StandarWho menurutUsia(IndikatorWho indikator, JenisKelamin jk, int usiaBulan) {
        return cari(indikator, jk, usiaBulan)
                .orElseThrow(() -> new DiLuarRentangWhoException(DiLuarRentangWhoException.PESAN_USIA));
    }

    /**
     * @param indikator TB_U atau BB_U
     * @param jk        jenis kelamin
     * @param usiaBulan usia (bulan)
     * @return median WHO (cm atau kg)
     */
    public double median(IndikatorWho indikator, JenisKelamin jk, int usiaBulan) {
        return menurutUsia(indikator, jk, usiaBulan).getM();
    }

    /**
     * @param indikator TB_U atau BB_U
     * @param jk        jenis kelamin
     * @param usiaBulan usia (bulan)
     * @return ukuran pada garis -2 SD (batas stunting untuk TB/U)
     */
    public double batasMinus2Sd(IndikatorWho indikator, JenisKelamin jk, int usiaBulan) {
        return menurutUsia(indikator, jk, usiaBulan).nilaiPadaSd(-2);
    }

    private static NavigableMap<Double, StandarWho> muat(IndikatorWho indikator, JenisKelamin jk) {
        String file = indikator.namaFile(jk);
        ClassPathResource sumber = new ClassPathResource(file);
        if (!sumber.exists()) {
            throw new IllegalStateException("File standar WHO belum tersedia: src/main/resources/" + file
                    + ". Lihat docs/08-ZSCORE-WHO.md bagian 3.");
        }
        NavigableMap<Double, StandarWho> hasil = new TreeMap<>();
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(sumber.getInputStream(), StandardCharsets.UTF_8))) {
            in.readLine(); // header kunci,l,m,s
            String baris;
            while ((baris = in.readLine()) != null) {
                if (baris.isBlank()) {
                    continue;
                }
                String[] k = baris.split(",");
                double kunci = Double.parseDouble(k[0]);
                hasil.put(kunci, new StandarWho(indikator, jk, kunci,
                        Double.parseDouble(k[1]), Double.parseDouble(k[2]), Double.parseDouble(k[3])));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membaca " + file, e);
        }
        return hasil;
    }
}
