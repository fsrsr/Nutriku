package com.nutriku.jadwal.entity;

import com.nutriku.anak.entity.Anak;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Jadwal kunjungan posyandu untuk anak.
 * Turunan konkret dari {@link Jadwal} dengan nilai diskriminator {@code POSYANDU}.
 * Menyimpan atribut {@code namaKegiatan} sesuai class diagram dan menyelaraskannya
 * dengan {@link #judul} pada kelas induk agar konsisten dengan tabel {@code jadwal}.
 */
@Entity
@DiscriminatorValue("POSYANDU")
public class JadwalPosyandu extends Jadwal {

    @Column(name = "nama_kegiatan", length = 150)
    private String namaKegiatan;

    /** Konstruktor kosong untuk JPA. */
    protected JadwalPosyandu() {
    }

    /**
     * @param anak         anak yang dijadwalkan
     * @param namaKegiatan nama kegiatan posyandu
     * @param tanggal      tanggal kunjungan
     * @param jam          jam kunjungan
     * @param lokasi       lokasi posyandu, boleh null
     * @param catatan      catatan tambahan, boleh null
     */
    public JadwalPosyandu(Anak anak, String namaKegiatan, LocalDate tanggal, LocalTime jam,
                          String lokasi, String catatan) {
        super(anak, namaKegiatan, tanggal, jam, lokasi, catatan);
        this.namaKegiatan = this.judul;
    }

    /** @return "Posyandu" */
    @Override
    public String getJenis() {
        return "Posyandu";
    }

    /** @return "calendar-check" */
    @Override
    public String getIkon() {
        return "calendar-check";
    }

    /** @return nama kegiatan posyandu */
    public String getNamaKegiatan() {
        return namaKegiatan != null ? namaKegiatan : judul;
    }

    /**
     * Mengubah nama kegiatan posyandu sekaligus menyelaraskan judul pada kelas induk.
     *
     * @param namaKegiatan nama kegiatan baru (wajib tidak kosong)
     */
    public void setNamaKegiatan(String namaKegiatan) {
        super.setJudul(namaKegiatan);
        this.namaKegiatan = this.judul;
    }

    /**
     * Mengubah judul jadwal posyandu sekaligus menyelaraskan {@code namaKegiatan}.
     *
     * @param judul judul baru (wajib tidak kosong)
     */
    @Override
    public void setJudul(String judul) {
        super.setJudul(judul);
        this.namaKegiatan = this.judul;
    }
}
