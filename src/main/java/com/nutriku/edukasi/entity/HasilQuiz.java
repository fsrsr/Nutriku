package com.nutriku.edukasi.entity;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Hasil satu kali pengerjaan quiz oleh orang tua. Dibuat oleh {@link Quiz#periksa}.
 * Asosiasi ke {@link Quiz}: hasil menunjuk quiz yang dikerjakan.
 */
@Entity
@Table(name = "hasil_quiz")
public class HasilQuiz extends BaseEntity {

    /** Skor minimal untuk dinyatakan lulus. */
    public static final int NILAI_LULUS = 70;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pengguna_id", nullable = false)
    private OrangTua pengguna;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(nullable = false)
    private int skor;

    @Column(name = "jumlah_benar", nullable = false)
    private int jumlahBenar;

    @Column(name = "jumlah_salah", nullable = false)
    private int jumlahSalah;

    @Column(name = "dikerjakan_pada", nullable = false)
    private LocalDateTime dikerjakanPada;

    /** Konstruktor kosong untuk JPA. */
    protected HasilQuiz() {
    }

    /**
     * Hanya dipanggil oleh {@link Quiz#periksa} (konstruktor tanpa modifier, terlihat di package ini saja).
     */
    HasilQuiz(OrangTua pengguna, Quiz quiz, int jumlahBenar, int jumlahSalah, LocalDateTime dikerjakanPada) {
        this.pengguna = pengguna;
        this.quiz = quiz;
        this.jumlahBenar = jumlahBenar;
        this.jumlahSalah = jumlahSalah;
        this.skor = hitungSkor(jumlahBenar, jumlahBenar + jumlahSalah);
        this.dikerjakanPada = dikerjakanPada;
    }

    /**
     * @param benar jumlah jawaban benar
     * @param total jumlah soal
     * @return skor 0 sampai 100, dibulatkan
     */
    static int hitungSkor(int benar, int total) {
        return total == 0 ? 0 : Math.round(benar * 100f / total);
    }

    /** @return true jika skor minimal {@value #NILAI_LULUS} */
    public boolean isLulus() {
        return skor >= NILAI_LULUS;
    }

    /** @return orang tua yang mengerjakan */
    public OrangTua getPengguna() {
        return pengguna;
    }

    /** @return quiz yang dikerjakan */
    public Quiz getQuiz() {
        return quiz;
    }

    /** @return skor 0 sampai 100 */
    public int getSkor() {
        return skor;
    }

    /** @return jumlah jawaban benar */
    public int getJumlahBenar() {
        return jumlahBenar;
    }

    /** @return jumlah jawaban salah (termasuk tidak dijawab) */
    public int getJumlahSalah() {
        return jumlahSalah;
    }

    /** @return waktu pengerjaan */
    public LocalDateTime getDikerjakanPada() {
        return dikerjakanPada;
    }
}
