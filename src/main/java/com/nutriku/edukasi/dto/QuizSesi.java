package com.nutriku.edukasi.dto;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Status quiz yang sedang dikerjakan, disimpan di session sampai quiz selesai.
 * Jawaban baru dinilai lewat {@code Quiz.periksa()} setelah soal terakhir.
 */
public class QuizSesi implements Serializable {

    /** Kunci atribut session. */
    public static final String KUNCI_SESSION = "quizSesi";

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long modulId;
    private final String judulModul;
    private final List<Long> idSoal;
    private final Map<Long, Character> jawaban = new LinkedHashMap<>();
    private int indeks;

    /**
     * @param modulId    id modul
     * @param judulModul judul modul untuk ditampilkan
     * @param idSoal     id soal urut tampil, minimal satu
     * @throws IllegalArgumentException jika tidak ada soal
     */
    public QuizSesi(Long modulId, String judulModul, List<Long> idSoal) {
        if (idSoal == null || idSoal.isEmpty()) {
            throw new IllegalArgumentException("Quiz belum memiliki soal.");
        }
        this.modulId = modulId;
        this.judulModul = judulModul;
        this.idSoal = List.copyOf(idSoal);
    }

    /**
     * Mencatat jawaban untuk soal yang sedang tampil. Jawaban tidak bisa diganti setelah diperiksa.
     *
     * @param huruf huruf jawaban (A sampai D)
     * @throws IllegalStateException jika soal ini sudah dijawab
     */
    public void catatJawaban(char huruf) {
        if (isSudahDijawab()) {
            throw new IllegalStateException("Soal ini sudah dijawab.");
        }
        jawaban.put(getIdSoalSekarang(), Character.toUpperCase(huruf));
    }

    /**
     * Pindah ke soal berikutnya.
     *
     * @return true jika masih ada soal, false jika soal terakhir sudah dilewati (quiz selesai)
     * @throws IllegalStateException jika soal sekarang belum dijawab
     */
    public boolean lanjut() {
        if (!isSudahDijawab()) {
            throw new IllegalStateException("Jawab soal ini terlebih dahulu.");
        }
        if (isSoalTerakhir()) {
            return false;
        }
        indeks++;
        return true;
    }

    /** @return id soal yang sedang tampil */
    public Long getIdSoalSekarang() {
        return idSoal.get(indeks);
    }

    /** @return true jika soal yang sedang tampil sudah dijawab */
    public boolean isSudahDijawab() {
        return jawaban.containsKey(getIdSoalSekarang());
    }

    /** @return jawaban untuk soal yang sedang tampil, null jika belum dijawab */
    public Character getJawabanSekarang() {
        return jawaban.get(getIdSoalSekarang());
    }

    /** @return true jika soal yang tampil adalah soal terakhir */
    public boolean isSoalTerakhir() {
        return indeks == idSoal.size() - 1;
    }

    /** @return nomor soal yang tampil, dimulai dari 1 */
    public int getNomorSoal() {
        return indeks + 1;
    }

    /** @return jumlah soal */
    public int getJumlahSoal() {
        return idSoal.size();
    }

    /** @return persentase lebar progress bar (0 sampai 100) */
    public int getPersenProgres() {
        return Math.round(getNomorSoal() * 100f / getJumlahSoal());
    }

    /** @return id modul */
    public Long getModulId() {
        return modulId;
    }

    /** @return judul modul */
    public String getJudulModul() {
        return judulModul;
    }

    /** @return semua jawaban yang sudah dicatat (tidak bisa diubah) */
    public Map<Long, Character> getJawaban() {
        return Collections.unmodifiableMap(jawaban);
    }
}
