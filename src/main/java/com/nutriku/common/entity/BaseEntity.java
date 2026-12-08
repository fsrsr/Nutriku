package com.nutriku.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

/**
 * Induk semua entity: menyediakan id dan waktu dibuat/diubah.
 * Atribut bersifat protected agar bisa dipakai turunan, akses luar lewat getter.
 */
@MappedSuperclass
public abstract class BaseEntity {

    /** Zona waktu aplikasi. */
    private static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(name = "dibuat_pada", nullable = false, updatable = false)
    protected LocalDateTime dibuatPada;

    @Column(name = "diubah_pada")
    protected LocalDateTime diubahPada;

    /** Mengisi waktu dibuat sebelum disimpan pertama kali. */
    @PrePersist
    protected void sebelumSimpan() {
        LocalDateTime sekarang = LocalDateTime.now(ZONA);
        this.dibuatPada = sekarang;
        this.diubahPada = sekarang;
    }

    /** Memperbarui waktu diubah sebelum update. */
    @PreUpdate
    protected void sebelumUbah() {
        this.diubahPada = LocalDateTime.now(ZONA);
    }

    /** @return id entity, null jika belum disimpan */
    public Long getId() {
        return id;
    }

    /** @return waktu entity dibuat */
    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }

    /** @return waktu entity terakhir diubah */
    public LocalDateTime getDiubahPada() {
        return diubahPada;
    }

    /** @return true jika entity belum pernah disimpan */
    public boolean isBaru() {
        return id == null;
    }

    /**
     * Dua entity sama jika kelasnya sama dan id-nya sama (dan tidak null).
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BaseEntity lain = (BaseEntity) o;
        return id != null && Objects.equals(id, lain.id);
    }

    /** Hash konstan per kelas agar aman untuk entity yang belum punya id. */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
