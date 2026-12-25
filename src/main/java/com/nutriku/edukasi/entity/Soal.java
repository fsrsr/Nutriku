package com.nutriku.edukasi.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Satu soal pilihan ganda dengan 3 atau 4 pilihan (A sampai D).
 */
@Entity
@Table(name = "soal")
public class Soal extends BaseEntity {

    /** Huruf pilihan sesuai urutan. */
    public static final String HURUF_PILIHAN = "ABCD";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(nullable = false, length = 300)
    private String pertanyaan;

    @Column(name = "pilihan_a", nullable = false, length = 200)
    private String pilihanA;

    @Column(name = "pilihan_b", nullable = false, length = 200)
    private String pilihanB;

    @Column(name = "pilihan_c", nullable = false, length = 200)
    private String pilihanC;

    @Column(name = "pilihan_d", length = 200)
    private String pilihanD;

    @Column(nullable = false, length = 1)
    private char kunci;

    @Column(nullable = false, length = 500)
    private String pembahasan;

    /** Konstruktor kosong untuk JPA. */
    protected Soal() {
    }

    /**
     * @param pertanyaan pertanyaan
     * @param pilihanA   pilihan A
     * @param pilihanB   pilihan B
     * @param pilihanC   pilihan C
     * @param pilihanD   pilihan D, boleh null untuk soal 3 pilihan
     * @param kunci      huruf jawaban benar
     * @param pembahasan penjelasan jawaban
     */
    public Soal(String pertanyaan, String pilihanA, String pilihanB, String pilihanC, String pilihanD,
                char kunci, String pembahasan) {
        ubah(pertanyaan, pilihanA, pilihanB, pilihanC, pilihanD, kunci, pembahasan);
    }

    /**
     * Overloading konstruktor untuk soal dengan 3 pilihan.
     *
     * @param pertanyaan pertanyaan
     * @param pilihanA   pilihan A
     * @param pilihanB   pilihan B
     * @param pilihanC   pilihan C
     * @param kunci      huruf jawaban benar (A sampai C)
     * @param pembahasan penjelasan jawaban
     */
    public Soal(String pertanyaan, String pilihanA, String pilihanB, String pilihanC,
                char kunci, String pembahasan) {
        this(pertanyaan, pilihanA, pilihanB, pilihanC, null, kunci, pembahasan);
    }

    /**
     * Mengubah seluruh isi soal sekaligus, agar kunci selalu diperiksa terhadap pilihan yang baru.
     *
     * @param pertanyaan pertanyaan
     * @param pilihanA   pilihan A
     * @param pilihanB   pilihan B
     * @param pilihanC   pilihan C
     * @param pilihanD   pilihan D, boleh kosong
     * @param kunci      huruf jawaban benar
     * @param pembahasan penjelasan jawaban
     * @throws IllegalArgumentException jika isian wajib kosong atau kunci tidak ada di pilihan
     */
    public void ubah(String pertanyaan, String pilihanA, String pilihanB, String pilihanC, String pilihanD,
                     char kunci, String pembahasan) {
        this.pertanyaan = wajib(pertanyaan, "Pertanyaan");
        this.pilihanA = wajib(pilihanA, "Pilihan A");
        this.pilihanB = wajib(pilihanB, "Pilihan B");
        this.pilihanC = wajib(pilihanC, "Pilihan C");
        this.pilihanD = pilihanD == null || pilihanD.isBlank() ? null : pilihanD.strip();
        this.pembahasan = wajib(pembahasan, "Pembahasan");
        char k = Character.toUpperCase(kunci);
        int indeks = HURUF_PILIHAN.indexOf(k);
        if (indeks < 0 || indeks >= getPilihan().size()) {
            throw new IllegalArgumentException("Kunci jawaban " + kunci + " tidak ada di pilihan.");
        }
        this.kunci = k;
    }

    /**
     * @return pilihan jawaban yang terisi, urut A sampai D
     */
    public List<String> getPilihan() {
        List<String> pilihan = new ArrayList<>(List.of(pilihanA, pilihanB, pilihanC));
        if (pilihanD != null) {
            pilihan.add(pilihanD);
        }
        return pilihan;
    }

    /**
     * @param jawaban huruf jawaban, huruf kecil dianggap sama dengan huruf besar
     * @return true jika jawaban sama dengan kunci
     */
    public boolean isBenar(char jawaban) {
        return Character.toUpperCase(jawaban) == kunci;
    }

    /**
     * @param indeks posisi pilihan, 0 untuk A
     * @return huruf pilihan, contoh 'A'
     */
    public static char huruf(int indeks) {
        return HURUF_PILIHAN.charAt(indeks);
    }

    /**
     * Versi instance dari {@link #huruf(int)}, dipakai di template Thymeleaf.
     *
     * @param indeks posisi pilihan, 0 untuk A
     * @return huruf pilihan
     */
    public char hurufKe(int indeks) {
        return huruf(indeks);
    }

    /** @return teks pilihan yang benar */
    public String getTeksKunci() {
        return getPilihan().get(HURUF_PILIHAN.indexOf(kunci));
    }

    private static String wajib(String nilai, String nama) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(nama + " wajib diisi.");
        }
        return nilai.strip();
    }

    /** @return quiz pemilik soal */
    public Quiz getQuiz() {
        return quiz;
    }

    /**
     * Dipanggil oleh {@link Quiz#tambahSoal(Soal)}, jangan dipanggil langsung.
     *
     * @param quiz quiz pemilik
     */
    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    /** @return pertanyaan */
    public String getPertanyaan() {
        return pertanyaan;
    }

    /** @return pilihan A */
    public String getPilihanA() {
        return pilihanA;
    }

    /** @return pilihan B */
    public String getPilihanB() {
        return pilihanB;
    }

    /** @return pilihan C */
    public String getPilihanC() {
        return pilihanC;
    }

    /** @return pilihan D, null jika soal hanya punya 3 pilihan */
    public String getPilihanD() {
        return pilihanD;
    }

    /** @return huruf kunci jawaban (A sampai D) */
    public char getKunci() {
        return kunci;
    }

    /** @return pembahasan jawaban */
    public String getPembahasan() {
        return pembahasan;
    }
}
