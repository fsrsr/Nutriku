package com.nutriku.jadwal.entity;

import com.nutriku.anak.entity.Anak;
import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Kelas induk abstrak untuk jadwal kesehatan anak.
 * Diturunkan menjadi {@link JadwalPosyandu} dan {@link JadwalImunisasi},
 * disimpan dalam satu tabel {@code jadwal} dengan kolom diskriminator {@code tipe}.
 * Memiliki relasi asosiasi menuju {@link Anak}.
 */
@Entity
@Table(name = "jadwal")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Jadwal extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "anak_id", nullable = false)
    protected Anak anak;

    @Column(nullable = false, length = 150)
    protected String judul;

    @Column(nullable = false)
    protected LocalDate tanggal;

    @Column(nullable = false)
    protected LocalTime jam;

    @Column(length = 150)
    protected String lokasi;

    @Column(length = 300)
    protected String catatan;

    /** Konstruktor kosong untuk JPA. */
    protected Jadwal() {
    }

    /**
     * @param anak    anak yang dijadwalkan (wajib)
     * @param judul   nama kegiatan jadwal
     * @param tanggal tanggal pelaksanaan
     * @param jam     jam pelaksanaan
     * @param lokasi  lokasi kegiatan, boleh null
     * @param catatan catatan tambahan, boleh null
     */
    protected Jadwal(Anak anak, String judul, LocalDate tanggal, LocalTime jam,
                     String lokasi, String catatan) {
        this.anak = anak;
        setJudul(judul);
        this.tanggal = tanggal;
        this.jam = jam;
        setLokasi(lokasi);
        setCatatan(catatan);
    }

    /**
     * Memeriksa apakah waktu jadwal sudah melewati waktu acuan.
     *
     * @param now waktu acuan saat ini
     * @return true jika waktu jadwal sebelum {@code now}
     */
    public boolean isSudahLewat(LocalDateTime now) {
        return now != null && getWaktu().isBefore(now);
    }

    /**
     * Menggabungkan tanggal dan jam jadwal menjadi satu objek {@link LocalDateTime}.
     *
     * @return waktu pelaksanaan jadwal
     */
    public LocalDateTime getWaktu() {
        return LocalDateTime.of(tanggal, jam);
    }

    /**
     * @return jenis jadwal sesuai kelas turunannya, contoh "Posyandu" atau "Imunisasi"
     */
    public abstract String getJenis();

    /**
     * @return nama ikon Lucide untuk jenis jadwal ini
     */
    public abstract String getIkon();

    /** @return anak yang terkait dengan jadwal ini */
    public Anak getAnak() {
        return anak;
    }

    /** @param anak anak yang terkait */
    public void setAnak(Anak anak) {
        this.anak = anak;
    }

    /** @return nama kegiatan jadwal */
    public String getJudul() {
        return judul;
    }

    /** @param judul nama kegiatan, spasi di awal dan akhir dibuang */
    public void setJudul(String judul) {
        this.judul = judul == null ? null : judul.strip();
    }

    /** @return tanggal pelaksanaan jadwal */
    public LocalDate getTanggal() {
        return tanggal;
    }

    /** @param tanggal tanggal pelaksanaan */
    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    /** @return jam pelaksanaan jadwal */
    public LocalTime getJam() {
        return jam;
    }

    /** @param jam jam pelaksanaan */
    public void setJam(LocalTime jam) {
        this.jam = jam;
    }

    /** @return lokasi kegiatan, boleh null */
    public String getLokasi() {
        return lokasi;
    }

    /** @param lokasi lokasi kegiatan, teks kosong diubah menjadi null */
    public void setLokasi(String lokasi) {
        this.lokasi = (lokasi == null || lokasi.isBlank()) ? null : lokasi.strip();
    }

    /** @return catatan tambahan, boleh null */
    public String getCatatan() {
        return catatan;
    }

    /** @param catatan catatan tambahan, teks kosong diubah menjadi null */
    public void setCatatan(String catatan) {
        this.catatan = (catatan == null || catatan.isBlank()) ? null : catatan.strip();
    }
}
