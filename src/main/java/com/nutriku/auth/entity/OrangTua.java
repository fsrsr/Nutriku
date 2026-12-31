package com.nutriku.auth.entity;

import com.nutriku.anak.entity.Anak;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pengguna dengan peran orang tua / ibu menyusui. Mendaftar sendiri lewat registrasi 3 langkah.
 * Memiliki data anak (komposisi): anak ikut terhapus jika dilepas dari orang tuanya.
 */
@Entity
@DiscriminatorValue("ORANG_TUA")
public class OrangTua extends User {

    private static final Pattern POLA_RW = Pattern.compile("RW\\s*\\.?\\s*0*(\\d{1,3})", Pattern.CASE_INSENSITIVE);

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pengguna", length = 30)
    private StatusPengguna statusPengguna;

    @Column(length = 200)
    private String alamat;

    @Column(length = 10)
    private String rw;

    @Column(name = "berat_badan_ibu")
    private Double beratBadanIbu;

    @OneToMany(mappedBy = "orangTua", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Anak> anakList = new ArrayList<>();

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
     * Memperbarui data diri dari halaman profil. RW dihitung ulang dari alamat, dan berat badan ibu
     * dikosongkan jika pengguna bukan ibu menyusui.
     *
     * @param nama           nama lengkap
     * @param noHp           nomor HP
     * @param statusPengguna status pengguna
     * @param alamat         alamat lengkap
     * @param beratBadanIbu  berat badan ibu dalam kg, boleh null
     */
    public void perbaruiProfil(String nama, String noHp, StatusPengguna statusPengguna, String alamat,
                               Double beratBadanIbu) {
        setNama(nama);
        setNoHp(noHp);
        this.statusPengguna = statusPengguna;
        this.alamat = alamat;
        this.rw = rwDariAlamat(alamat);
        this.beratBadanIbu = isMenyusui() ? beratBadanIbu : null;
    }

    /**
     * Mengambil nomor RW dari teks alamat, contoh "Jl. Saturnus, RW 05" menjadi "05".
     *
     * @param alamat alamat lengkap
     * @return nomor RW dua digit, atau null jika alamat tidak menyebut RW
     */
    public static String rwDariAlamat(String alamat) {
        if (alamat == null) {
            return null;
        }
        Matcher m = POLA_RW.matcher(alamat);
        return m.find() ? String.format("%02d", Integer.parseInt(m.group(1))) : null;
    }

    /**
     * @return true jika pengguna ibu menyusui (termasuk status "keduanya")
     */
    public boolean isMenyusui() {
        return statusPengguna == StatusPengguna.IBU_MENYUSUI || statusPengguna == StatusPengguna.KEDUANYA;
    }

    /**
     * Menambahkan anak dan memasang orang tua ini sebagai pemiliknya.
     *
     * @param anak anak baru
     */
    public void tambahAnak(Anak anak) {
        anak.setOrangTua(this);
        anakList.add(anak);
    }

    /**
     * Melepas anak; karena orphanRemoval, anak dan pengukurannya ikut terhapus.
     *
     * @param anak anak milik orang tua ini
     */
    public void hapusAnak(Anak anak) {
        anakList.remove(anak);
    }

    /**
     * @param anak anak yang diperiksa
     * @return true jika anak tersebut milik orang tua ini
     */
    public boolean memiliki(Anak anak) {
        return anak != null && anak.getOrangTua() != null && id != null
                && Objects.equals(anak.getOrangTua().getId(), id);
    }

    /** @return daftar anak (tidak bisa diubah langsung) */
    public List<Anak> getAnakList() {
        return Collections.unmodifiableList(anakList);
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
