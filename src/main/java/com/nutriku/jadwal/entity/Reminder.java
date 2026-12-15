package com.nutriku.jadwal.entity;

import com.nutriku.anak.entity.Anak;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Kelas induk abstrak untuk pengingat kegiatan orang tua.
 * Diturunkan menjadi {@link ReminderSekali} dan {@link ReminderBerulang},
 * disimpan dalam satu tabel {@code reminder} dengan kolom diskriminator {@code tipe}.
 * Terhubung ke {@link OrangTua} sebagai pemilik dan opsional berasosiasi ke {@link Anak}.
 */
@Entity
@Table(name = "reminder")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Reminder extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pemilik_id", nullable = false)
    protected OrangTua pemilik;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "anak_id")
    protected Anak anak;

    @Column(nullable = false, length = 150)
    protected String judul;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    protected KategoriReminder kategori;

    @Column(nullable = false)
    protected LocalDate tanggal;

    @Column(nullable = false)
    protected LocalTime jam;

    @Column(nullable = false)
    protected boolean aktif = true;

    /** Konstruktor kosong untuk JPA. */
    protected Reminder() {
    }

    /**
     * @param pemilik  orang tua pemilik pengingat (wajib)
     * @param anak     anak yang berkaitan, boleh null
     * @param judul    judul pengingat
     * @param kategori kategori pengingat
     * @param tanggal  tanggal mulai pengingat
     * @param jam      jam pengingat
     */
    protected Reminder(OrangTua pemilik, Anak anak, String judul, KategoriReminder kategori,
                       LocalDate tanggal, LocalTime jam) {
        this.pemilik = pemilik;
        this.anak = anak;
        setJudul(judul);
        this.kategori = kategori;
        this.tanggal = tanggal;
        this.jam = jam;
        this.aktif = true;
    }

    /**
     * Memeriksa apakah pengingat ini aktif dan jatuh tempo pada tanggal tertentu.
     * Memanfaatkan polimorfisme {@link #hitungWaktuBerikutnya(LocalDateTime)}.
     *
     * @param hari tanggal yang diperiksa
     * @return true jika pengingat jatuh tempo pada tanggal {@code hari}
     */
    public boolean isJatuhTempoPada(LocalDate hari) {
        if (!aktif || hari == null) {
            return false;
        }
        return hitungWaktuBerikutnya(hari.atStartOfDay())
                .map(waktu -> waktu.toLocalDate().equals(hari))
                .orElse(false);
    }

    /**
     * Menonaktifkan pengingat sehingga tidak lagi muncul sebagai pengingat aktif.
     */
    public void nonaktifkan() {
        this.aktif = false;
    }

    /**
     * Mengembalikan waktu awal pengingat (kombinasi tanggal mulai dan jam).
     *
     * @return waktu awal pengingat
     */
    public LocalDateTime getWaktuAwal() {
        return LocalDateTime.of(tanggal, jam);
    }

    /**
     * Menghitung waktu kejadian pengingat berikutnya mulai dari waktu acuan {@code dari}.
     * Diimplementasikan secara polimorfik oleh {@link ReminderSekali} dan {@link ReminderBerulang}.
     *
     * @param dari waktu acuan (inklusif)
     * @return waktu pengingat berikutnya, atau kosong jika sudah tidak aktif atau sudah lewat
     */
    public abstract Optional<LocalDateTime> hitungWaktuBerikutnya(LocalDateTime dari);

    /** @return label ringkas pola pengingat, contoh "Sekali" atau "Berulang Harian" */
    public abstract String getKeteranganPola();

    /** @return orang tua pemilik pengingat */
    public OrangTua getPemilik() {
        return pemilik;
    }

    /** @param pemilik orang tua pemilik */
    public void setPemilik(OrangTua pemilik) {
        this.pemilik = pemilik;
    }

    /** @return anak yang terkait, atau null jika pengingat umum */
    public Anak getAnak() {
        return anak;
    }

    /** @param anak anak yang terkait, boleh null */
    public void setAnak(Anak anak) {
        this.anak = anak;
    }

    /** @return judul pengingat */
    public String getJudul() {
        return judul;
    }

    /** @param judul judul pengingat, spasi di awal dan akhir dibuang */
    public void setJudul(String judul) {
        this.judul = judul == null ? null : judul.strip();
    }

    /** @return kategori pengingat */
    public KategoriReminder getKategori() {
        return kategori;
    }

    /** @param kategori kategori pengingat */
    public void setKategori(KategoriReminder kategori) {
        this.kategori = kategori;
    }

    /** @return tanggal mulai pengingat */
    public LocalDate getTanggal() {
        return tanggal;
    }

    /** @param tanggal tanggal mulai pengingat */
    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    /** @return jam pengingat */
    public LocalTime getJam() {
        return jam;
    }

    /** @param jam jam pengingat */
    public void setJam(LocalTime jam) {
        this.jam = jam;
    }

    /** @return true jika pengingat masih aktif */
    public boolean isAktif() {
        return aktif;
    }

    /** @param aktif status aktif pengingat */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
