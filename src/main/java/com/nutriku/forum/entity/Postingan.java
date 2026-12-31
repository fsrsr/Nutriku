package com.nutriku.forum.entity;

import com.nutriku.auth.entity.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Topik diskusi yang dibuat orang tua. Komentar adalah komposisi: ikut terhapus bersama postingannya.
 */
@Entity
@DiscriminatorValue("POSTINGAN")
public class Postingan extends KontenForum {

    private static final int PANJANG_RINGKASAN = 140;

    @Column(length = 150)
    private String judul;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private KategoriForum kategori;

    @OneToMany(mappedBy = "postingan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    @BatchSize(size = 50)
    private List<Komentar> komentarList = new ArrayList<>();

    /** Konstruktor kosong untuk JPA. */
    protected Postingan() {
    }

    /**
     * @param penulis  pengguna yang membuat diskusi
     * @param judul    judul topik
     * @param kategori kategori topik
     * @param isi      isi diskusi
     */
    public Postingan(User penulis, String judul, KategoriForum kategori, String isi) {
        super(penulis, isi);
        this.judul = judul;
        this.kategori = kategori;
    }

    /**
     * Menambahkan komentar dan memasang postingan ini sebagai induknya.
     *
     * @param komentar komentar baru
     */
    public void tambahKomentar(Komentar komentar) {
        komentar.setPostingan(this);
        komentarList.add(komentar);
    }

    /**
     * Melepas komentar; karena orphanRemoval, komentar beserta sukanya ikut terhapus.
     *
     * @param komentar komentar milik postingan ini
     */
    public void hapusKomentar(Komentar komentar) {
        komentarList.remove(komentar);
    }

    /** @return jumlah komentar */
    public int getJumlahKomentar() {
        return komentarList.size();
    }

    /** @return cuplikan isi, maksimal 140 karakter */
    @Override
    public String getRingkasan() {
        return potongIsi(PANJANG_RINGKASAN);
    }

    /** @return judul topik */
    public String getJudul() {
        return judul;
    }

    /** @return kategori topik */
    public KategoriForum getKategori() {
        return kategori;
    }

    /** @return daftar komentar, terlama di depan (tidak bisa diubah langsung) */
    public List<Komentar> getKomentarList() {
        return Collections.unmodifiableList(komentarList);
    }
}
