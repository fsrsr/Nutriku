package com.nutriku.forum.entity;

import com.nutriku.auth.entity.User;
import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Tanda suka seorang pengguna pada satu konten forum. Pasangan konten dan pengguna unik.
 */
@Entity
@Table(name = "suka", uniqueConstraints =
        @UniqueConstraint(name = "uk_suka_konten_pengguna", columnNames = {"konten_id", "pengguna_id"}))
public class Suka extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "konten_id", nullable = false)
    private KontenForum konten;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pengguna_id", nullable = false)
    private User pengguna;

    /** Konstruktor kosong untuk JPA. */
    protected Suka() {
    }

    /**
     * @param konten   konten yang disukai
     * @param pengguna pengguna yang menyukai
     */
    Suka(KontenForum konten, User pengguna) {
        this.konten = konten;
        this.pengguna = pengguna;
    }

    /** @return konten yang disukai */
    public KontenForum getKonten() {
        return konten;
    }

    /** @return pengguna yang menyukai */
    public User getPengguna() {
        return pengguna;
    }
}
