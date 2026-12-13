package com.nutriku.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Pengguna dengan peran admin / kader posyandu. Dibuat lewat seeder, tidak bisa mendaftar sendiri.
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    @Column(name = "wilayah_kerja", length = 100)
    private String wilayahKerja;

    /** Konstruktor kosong untuk JPA. */
    protected Admin() {
    }

    /**
     * @param nama         nama lengkap
     * @param email        email login
     * @param passwordHash kata sandi yang sudah di-hash
     * @param noHp         nomor HP
     * @param wilayahKerja wilayah kerja kader
     */
    public Admin(String nama, String email, String passwordHash, String noHp, String wilayahKerja) {
        super(nama, email, passwordHash, noHp);
        this.wilayahKerja = wilayahKerja;
    }

    /** @return {@link Role#ADMIN} */
    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    /** @return "/admin/dashboard" */
    @Override
    public String getHalamanAwal() {
        return "/admin/dashboard";
    }

    /** @return wilayah kerja kader */
    public String getWilayahKerja() {
        return wilayahKerja;
    }

    /** @param wilayahKerja wilayah kerja baru */
    public void setWilayahKerja(String wilayahKerja) {
        this.wilayahKerja = wilayahKerja;
    }
}
