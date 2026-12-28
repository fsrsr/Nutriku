package com.nutriku.forum.entity;

import com.nutriku.auth.entity.User;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Tanggapan pada sebuah {@link Postingan}.
 */
@Entity
@DiscriminatorValue("KOMENTAR")
public class Komentar extends KontenForum {

    private static final int PANJANG_RINGKASAN = 60;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "postingan_id")
    private Postingan postingan;

    /** Konstruktor kosong untuk JPA. */
    protected Komentar() {
    }

    /**
     * @param penulis pengguna yang berkomentar
     * @param isi     isi komentar
     */
    public Komentar(User penulis, String isi) {
        super(penulis, isi);
    }

    /** @return cuplikan isi, maksimal 60 karakter */
    @Override
    public String getRingkasan() {
        return potongIsi(PANJANG_RINGKASAN);
    }

    /** @return postingan yang dikomentari */
    public Postingan getPostingan() {
        return postingan;
    }

    /** @param postingan postingan induk, dipasang oleh {@link Postingan#tambahKomentar(Komentar)} */
    void setPostingan(Postingan postingan) {
        this.postingan = postingan;
    }
}
