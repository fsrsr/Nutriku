package com.nutriku.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Pengguna dengan peran orang tua / ibu menyusui. Mendaftar sendiri lewat registrasi 3 langkah.
 * Relasi ke data anak ditambahkan di Tahap 2.
 */
@Entity
@DiscriminatorValue("ORANG_TUA")
public class OrangTua extends User {

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pengguna", length = 30)
    private StatusPengguna statusPengguna;

    @Column(length = 200)
    private String alamat;

    @Column(length = 10)
    private String rw;

    @Column(name = "berat_badan_ibu")
    private Double beratBadanIbu;

    /** Konstruktor kosong untuk JPA. */
    protected OrangTua() {
    }

    /**
     * @param nama           nama lengkap
     * @param email          email login
     * @param passwordHash   kata sandi yang sudah di-hash
     * @param noHp           nomor HP
     * @param statusPengguna status ibu menyusui / orang tua balita / keduanya
     * @param alamat         alamat lengkap
     * @param rw             nomor RW di Kelurahan Margasari, boleh null
     */
    public OrangTua(String nama, String email, String passwordHash, String noHp,
                    StatusPengguna statusPengguna, String alamat, String rw) {
        super(nama, email, passwordHash, noHp);
        this.statusPengguna = statusPengguna;
        this.alamat = alamat;
        this.rw = rw;
    }

    /**
     * @return true jika pengguna ibu menyusui (termasuk status "keduanya")
     */
    public boolean isMenyusui() {
        return statusPengguna == StatusPengguna.IBU_MENYUSUI || statusPengguna == StatusPengguna.KEDUANYA;
    }

    /** @return {@link Role#ORANG_TUA} */
    @Override
    public Role getRole() {
        return Role.ORANG_TUA;
    }

    /** @return "/app/beranda" */
    @Override
    public String getHalamanAwal() {
        return "/app/beranda";
    }

    /** @return status pengguna */
    public StatusPengguna getStatusPengguna() {
        return statusPengguna;
    }

    /** @param statusPengguna status pengguna baru */
    public void setStatusPengguna(StatusPengguna statusPengguna) {
        this.statusPengguna = statusPengguna;
    }

    /** @return alamat */
    public String getAlamat() {
        return alamat;
    }

    /** @param alamat alamat baru */
    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    /** @return nomor RW, contoh "05" */
    public String getRw() {
        return rw;
    }

    /** @param rw nomor RW */
    public void setRw(String rw) {
        this.rw = rw;
    }

    /** @return berat badan ibu dalam kg, null jika belum diisi */
    public Double getBeratBadanIbu() {
        return beratBadanIbu;
    }

    /** @param beratBadanIbu berat badan ibu dalam kg */
    public void setBeratBadanIbu(Double beratBadanIbu) {
        this.beratBadanIbu = beratBadanIbu;
    }
}
