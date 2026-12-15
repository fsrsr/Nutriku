package com.nutriku.jadwal.entity;

import com.nutriku.anak.entity.Anak;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Jadwal kunjungan posyandu untuk anak.
 * Turunan konkret dari {@link Jadwal} dengan nilai diskriminator {@code POSYANDU}.
 */
@Entity
@DiscriminatorValue("POSYANDU")
public class JadwalPosyandu extends Jadwal {

    /** Konstruktor kosong untuk JPA. */
    protected JadwalPosyandu() {
    }

    /**
     * @param anak    anak yang dijadwalkan
     * @param judul   nama kegiatan posyandu
     * @param tanggal tanggal kunjungan
     * @param jam     jam kunjungan
     * @param lokasi  lokasi posyandu, boleh null
     * @param catatan catatan tambahan, boleh null
     */
    public JadwalPosyandu(Anak anak, String judul, LocalDate tanggal, LocalTime jam,
                          String lokasi, String catatan) {
        super(anak, judul, tanggal, jam, lokasi, catatan);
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

    /** @return nama kegiatan posyandu (alias untuk {@link #getJudul()}) */
    public String getNamaKegiatan() {
        return judul;
    }
}
