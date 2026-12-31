package com.nutriku.edukasi.entity;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Quiz penutup modul. Komposisi dengan {@link Soal}: soal hanya ada di dalam quiz ini.
 * Dibuat oleh konstruktor {@link Modul}, tidak dibuat sendiri dari luar package.
 */
@Entity
@Table(name = "quiz")
public class Quiz extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modul_id", nullable = false, unique = true)
    private Modul modul;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Soal> soalList = new ArrayList<>();

    /** Konstruktor kosong untuk JPA. */
    protected Quiz() {
    }

    /**
     * @param modul modul pemilik quiz
     */
    Quiz(Modul modul) {
        this.modul = modul;
    }

    /**
     * Menambahkan soal ke quiz ini.
     *
     * @param soal soal baru
     */
    public void tambahSoal(Soal soal) {
        soal.setQuiz(this);
        soalList.add(soal);
    }

    /**
     * Menghapus soal; karena orphanRemoval, soal ikut terhapus dari database.
     *
     * @param soal soal milik quiz ini
     */
    public void hapusSoal(Soal soal) {
        soalList.remove(soal);
    }

    /** @return jumlah soal */
    public int getJumlahSoal() {
        return soalList.size();
    }

    /**
     * Menilai jawaban dan membuat {@link HasilQuiz}. Soal yang tidak dijawab dihitung salah.
     *
     * @param jawaban  pasangan id soal dan huruf jawaban, contoh {12=A, 13=C}
     * @param pengguna orang tua yang mengerjakan
     * @param sekarang waktu pengerjaan
     * @return hasil quiz (belum disimpan)
     * @throws JawabanTidakValidException jika quiz belum punya soal, pengguna kosong, atau jawaban null
     */
    public HasilQuiz periksa(Map<Long, Character> jawaban, OrangTua pengguna, LocalDateTime sekarang)
            throws JawabanTidakValidException {
        if (soalList.isEmpty()) {
            throw new JawabanTidakValidException("Quiz ini belum memiliki soal.");
        }
        if (pengguna == null) {
            throw new JawabanTidakValidException("Pengguna yang mengerjakan quiz tidak diketahui.");
        }
        if (jawaban == null) {
            throw new JawabanTidakValidException("Jawaban quiz tidak boleh kosong.");
        }
        int benar = (int) soalList.stream()
                .filter(soal -> {
                    Character pilihan = jawaban.get(soal.getId());
                    return pilihan != null && soal.isBenar(pilihan);
                })
                .count();
        int salah = soalList.size() - benar;
        return new HasilQuiz(pengguna, this, benar, salah, sekarang);
    }

    /** @return modul pemilik */
    public Modul getModul() {
        return modul;
    }

    /** @return daftar soal urut id (tidak bisa diubah langsung) */
    public List<Soal> getSoalList() {
        return Collections.unmodifiableList(soalList);
    }
}
