package com.nutriku.edukasi.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Induk abstract semua materi di dalam modul ({@link MateriVideo} dan {@link MateriTeks}).
 * Disimpan di satu tabel materi dengan kolom diskriminator "tipe".
 * Mengimplementasikan {@link Comparable} agar daftar materi bisa diurutkan berdasarkan nomor urutan.
 */
@Entity
@Table(name = "materi")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Materi extends BaseEntity implements Comparable<Materi> {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modul_id", nullable = false)
    protected Modul modul;

    @Column(nullable = false, length = 150)
    protected String judul;

    @Column(nullable = false)
    protected int urutan;

    /** Konstruktor kosong untuk JPA. */
    protected Materi() {
    }

    /**
     * @param judul  judul materi
     * @param urutan nomor urutan tampil, dimulai dari 1
     */
    protected Materi(String judul, int urutan) {
        setJudul(judul);
        setUrutan(urutan);
    }

    /**
     * @return tipe materi untuk ditampilkan, contoh "Video" atau "Teks"
     */
    public abstract String getTipe();

    /**
     * Nama fragment Thymeleaf di {@code app/edukasi/fragmen-materi.html} yang merender materi ini.
     * Setiap turunan menentukan sendiri cara tampilnya (polymorphism).
     *
     * @return nama fragment, contoh "materiVideo"
     */
    public abstract String tampilkan();

    /**
     * Membandingkan dua materi berdasarkan nomor urutan.
     *
     * @param lain materi lain
     * @return negatif jika materi ini tampil lebih dulu
     */
    @Override
    public int compareTo(Materi lain) {
        return Integer.compare(this.urutan, lain.urutan);
    }

    /** @return modul pemilik materi */
    public Modul getModul() {
        return modul;
    }

    /**
     * Dipanggil oleh {@link Modul#tambahMateri(Materi)}, jangan dipanggil langsung.
     *
     * @param modul modul pemilik
     */
    public void setModul(Modul modul) {
        this.modul = modul;
    }

    /** @return judul materi */
    public String getJudul() {
        return judul;
    }

    /**
     * @param judul judul materi, tidak boleh kosong
     * @throws IllegalArgumentException jika judul kosong
     */
    public void setJudul(String judul) {
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul materi wajib diisi.");
        }
        this.judul = judul.strip();
    }

    /** @return nomor urutan tampil */
    public int getUrutan() {
        return urutan;
    }

    /**
     * @param urutan nomor urutan, minimal 1
     * @throws IllegalArgumentException jika urutan kurang dari 1
     */
    public void setUrutan(int urutan) {
        if (urutan < 1) {
            throw new IllegalArgumentException("Urutan materi dimulai dari 1.");
        }
        this.urutan = urutan;
    }
}
