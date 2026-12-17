package com.nutriku.auth.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

/**
 * Pengguna Nutriku. Induk abstract dari {@link OrangTua} dan {@link Admin},
 * disimpan di satu tabel users dengan kolom diskriminator "tipe".
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class User extends BaseEntity {

    /** Panjang minimal kata sandi. */
    public static final int PANJANG_MIN_KATA_SANDI = 6;

    @Column(nullable = false, length = 100)
    protected String nama;

    @Column(nullable = false, unique = true, length = 120)
    protected String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    protected String passwordHash;

    @Column(name = "no_hp", length = 20)
    protected String noHp;

    @Column(nullable = false)
    protected boolean aktif = true;

    /** Konstruktor kosong untuk JPA. */
    protected User() {
    }

    /**
     * @param nama         nama lengkap
     * @param email        email login (disimpan huruf kecil)
     * @param passwordHash kata sandi yang sudah di-hash BCrypt
     * @param noHp         nomor HP
     */
    protected User(String nama, String email, String passwordHash, String noHp) {
        setNama(nama);
        setEmail(email);
        this.passwordHash = passwordHash;
        this.noHp = noHp;
    }

    /**
     * Mengganti kata sandi setelah kata sandi lama dicek.
     *
     * @param lama    kata sandi lama (teks biasa)
     * @param baru    kata sandi baru (teks biasa, minimal 6 karakter)
     * @param encoder encoder BCrypt
     * @throws IllegalArgumentException jika kata sandi lama salah atau kata sandi baru terlalu pendek
     */
    public void gantiPassword(String lama, String baru, PasswordEncoder encoder) {
        if (lama == null || !encoder.matches(lama, passwordHash)) {
            throw new IllegalArgumentException("Kata sandi lama salah.");
        }
        if (baru == null || baru.length() < PANJANG_MIN_KATA_SANDI) {
            throw new IllegalArgumentException("Kata sandi baru minimal 6 karakter.");
        }
        this.passwordHash = encoder.encode(baru);
    }

    /**
     * Inisial dari dua kata pertama nama, contoh "Siti Rahma" menjadi "SR".
     *
     * @return inisial huruf besar, atau "?" jika nama kosong
     */
    public String getInisial() {
        if (nama == null || nama.isBlank()) {
            return "?";
        }
        StringBuilder inisial = new StringBuilder();
        for (String kata : nama.trim().split("\\s+")) {
            inisial.append(kata.charAt(0));
            if (inisial.length() == 2) {
                break;
            }
        }
        return inisial.toString().toUpperCase(Locale.ROOT);
    }

    /**
     * @return peran pengguna, ditentukan oleh kelas turunan
     */
    public abstract Role getRole();

    /**
     * @return URL halaman pertama setelah login, contoh "/app/beranda"
     */
    public abstract String getHalamanAwal();

    /** @return nama lengkap */
    public String getNama() {
        return nama;
    }

    /** @param nama nama lengkap, spasi di awal/akhir dibuang */
    public void setNama(String nama) {
        this.nama = nama == null ? null : nama.trim();
    }

    /** @return email login (huruf kecil) */
    public String getEmail() {
        return email;
    }

    /** @param email email login, disimpan huruf kecil tanpa spasi */
    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    /** @return hash BCrypt kata sandi */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** @return nomor HP */
    public String getNoHp() {
        return noHp;
    }

    /** @param noHp nomor HP */
    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    /** @return true jika akun boleh login */
    public boolean isAktif() {
        return aktif;
    }

    /** @param aktif false untuk menonaktifkan akun */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
