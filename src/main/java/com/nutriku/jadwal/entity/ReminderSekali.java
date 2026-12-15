package com.nutriku.jadwal.entity;

import com.nutriku.anak.entity.Anak;
import com.nutriku.auth.entity.OrangTua;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Pengingat yang hanya dijadwalkan satu kali.
 * Turunan konkret dari {@link Reminder} dengan nilai diskriminator {@code SEKALI}.
 */
@Entity
@DiscriminatorValue("SEKALI")
public class ReminderSekali extends Reminder {

    /** Konstruktor kosong untuk JPA. */
    protected ReminderSekali() {
    }

    /**
     * @param pemilik  orang tua pemilik pengingat
     * @param anak     anak yang berkaitan, boleh null
     * @param judul    judul pengingat
     * @param kategori kategori pengingat
     * @param tanggal  tanggal pengingat
     * @param jam      jam pengingat
     */
    public ReminderSekali(OrangTua pemilik, Anak anak, String judul, KategoriReminder kategori,
                          LocalDate tanggal, LocalTime jam) {
        super(pemilik, anak, judul, kategori, tanggal, jam);
    }

    /**
     * Mengembalikan waktu pengingat jika masih aktif dan belum melewati {@code dari}.
     *
     * @param dari waktu acuan (inklusif)
     * @return waktu pengingat jika belum lewat, atau kosong jika sudah lewat atau nonaktif
     */
    @Override
    public Optional<LocalDateTime> hitungWaktuBerikutnya(LocalDateTime dari) {
        if (!aktif) {
            return Optional.empty();
        }
        LocalDateTime waktu = getWaktuAwal();
        if (dari != null && waktu.isBefore(dari)) {
            return Optional.empty();
        }
        return Optional.of(waktu);
    }

    /** @return "Sekali" */
    @Override
    public String getKeteranganPola() {
        return "Sekali";
    }
}
