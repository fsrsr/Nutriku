package com.nutriku.edukasi.entity;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

/**
 * Catatan apakah seorang orang tua sudah menyelesaikan modul tertentu.
 * Modul dianggap selesai setelah quiz-nya diselesaikan. Satu baris per pasangan pengguna dan modul.
 */
@Entity
@Table(name = "progres_belajar",
        uniqueConstraints = @UniqueConstraint(columnNames = {"pengguna_id", "modul_id"}))
public class ProgresBelajar extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pengguna_id", nullable = false)
    private OrangTua pengguna;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modul_id", nullable = false)
    private Modul modul;

    @Column(nullable = false)
    private boolean selesai;

    @Column(name = "tanggal_selesai")
    private LocalDate tanggalSelesai;

    /** Konstruktor kosong untuk JPA. */
    protected ProgresBelajar() {
    }

    /**
     * @param pengguna orang tua
     * @param modul    modul yang dipelajari
     * @throws IllegalArgumentException jika pengguna atau modul kosong
     */
    public ProgresBelajar(OrangTua pengguna, Modul modul) {
        if (pengguna == null || modul == null) {
            throw new IllegalArgumentException("Pengguna dan modul wajib diisi.");
        }
        this.pengguna = pengguna;
        this.modul = modul;
    }

    /**
     * Menandai modul selesai. Jika sudah pernah selesai, tanggal selesai pertama tidak berubah.
     *
     * @param tanggal tanggal selesai
     */
    public void tandaiSelesai(LocalDate tanggal) {
        if (!selesai) {
            selesai = true;
            tanggalSelesai = tanggal;
        }
    }

    /** @return true jika modul sudah selesai */
    public boolean isSelesai() {
        return selesai;
    }

    /** @return tanggal pertama kali selesai, null jika belum */
    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    /** @return orang tua pemilik progres */
    public OrangTua getPengguna() {
        return pengguna;
    }

    /** @return modul yang dilacak */
    public Modul getModul() {
        return modul;
    }
}
