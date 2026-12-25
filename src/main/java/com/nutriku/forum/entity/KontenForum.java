package com.nutriku.forum.entity;

import com.nutriku.auth.entity.Role;
import com.nutriku.auth.entity.User;
import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tulisan di forum. Induk abstract dari {@link Postingan} dan {@link Komentar}, disimpan di satu tabel
 * konten_forum dengan kolom diskriminator "tipe". Suka adalah komposisi: ikut terhapus bersama kontennya.
 */
@Entity
@Table(name = "konten_forum")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class KontenForum extends BaseEntity {

    /** Panjang maksimal isi di database. */
    public static final int PANJANG_MAKS_ISI = 2000;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "penulis_id", nullable = false)
    protected User penulis;

    @Column(nullable = false, length = PANJANG_MAKS_ISI)
    protected String isi;

    @OneToMany(mappedBy = "konten", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    protected List<Suka> sukaList = new ArrayList<>();

    /** Konstruktor kosong untuk JPA. */
    protected KontenForum() {
    }

    /**
     * @param penulis pengguna yang menulis
     * @param isi     isi tulisan
     */
    protected KontenForum(User penulis, String isi) {
        this.penulis = penulis;
        this.isi = isi;
    }

    /**
     * Menyukai konten, atau membatalkannya jika sudah disukai. Satu pengguna hanya punya satu suka.
     *
     * @param pengguna pengguna yang menekan tombol suka
     */
    public void sukaiOleh(User pengguna) {
        boolean dibatalkan = sukaList.removeIf(suka -> samaPengguna(suka.getPengguna(), pengguna));
        if (!dibatalkan) {
            sukaList.add(new Suka(this, pengguna));
        }
    }

    /**
     * @param pengguna pengguna yang diperiksa
     * @return true jika pengguna sudah menyukai konten ini
     */
    public boolean isDisukaiOleh(User pengguna) {
        return sukaList.stream().anyMatch(suka -> samaPengguna(suka.getPengguna(), pengguna));
    }

    /** @return jumlah pengguna yang menyukai konten ini */
    public int getJumlahSuka() {
        return sukaList.size();
    }

    /**
     * Penulis boleh menghapus tulisannya sendiri, admin boleh menghapus semua (moderasi).
     *
     * @param pengguna pengguna yang ingin menghapus
     * @return true jika boleh
     */
    public boolean bolehDihapusOleh(User pengguna) {
        return pengguna != null
                && (pengguna.getRole() == Role.ADMIN || samaPengguna(penulis, pengguna));
    }

    /**
     * @return cuplikan isi, panjangnya ditentukan oleh kelas turunan
     */
    public abstract String getRingkasan();

    /**
     * Memotong isi menjadi satu baris cuplikan.
     *
     * @param panjangMaks jumlah karakter maksimal sebelum dipotong
     * @return isi utuh jika cukup pendek, atau potongan yang diakhiri "..."
     */
    protected String potongIsi(int panjangMaks) {
        String satuBaris = isi.strip().replaceAll("\\s+", " ");
        return satuBaris.length() <= panjangMaks
                ? satuBaris
                : satuBaris.substring(0, panjangMaks).stripTrailing() + "...";
    }

    /** Dibandingkan lewat id karena salah satunya bisa berupa proxy Hibernate. */
    private static boolean samaPengguna(User a, User b) {
        if (a == null || b == null) {
            return false;
        }
        return a == b || (a.getId() != null && a.getId().equals(b.getId()));
    }

    /** @return pengguna yang menulis */
    public User getPenulis() {
        return penulis;
    }

    /** @return isi lengkap */
    public String getIsi() {
        return isi;
    }

    /** @return daftar suka (tidak bisa diubah langsung) */
    public List<Suka> getSukaList() {
        return Collections.unmodifiableList(sukaList);
    }
}
