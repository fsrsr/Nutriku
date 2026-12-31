package com.nutriku.jadwal.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * Catatan pemrosesan pengingat yang telah jatuh tempo (notifikasi in-app).
 * Constraint unik {@code (reminder_id, waktu_jatuh_tempo)} menjamin satu kejadian
 * pengingat tidak pernah diproses ganda oleh scheduler.
 */
@Entity
@Table(name = "log_pengingat",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_log_pengingat_kejadian",
                columnNames = {"reminder_id", "waktu_jatuh_tempo"}))
public class LogPengingat extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reminder_id", nullable = false)
    private Reminder reminder;

    @Column(name = "waktu_jatuh_tempo", nullable = false)
    private LocalDateTime waktuJatuhTempo;

    @Column(name = "diproses_pada", nullable = false)
    private LocalDateTime diprosesPada;

    @Column(nullable = false, length = 300)
    private String pesan;

    @Column(nullable = false)
    private boolean dibaca = false;

    /** Konstruktor kosong untuk JPA. */
    protected LogPengingat() {
    }

    /**
     * @param reminder        pengingat yang diproses
     * @param waktuJatuhTempo waktu jadwal kejadian yang jatuh tempo
     * @param diprosesPada    waktu aktual saat scheduler memproses pengingat
     * @param pesan           ringkasan pesan pengingat in-app
     */
    public LogPengingat(Reminder reminder, LocalDateTime waktuJatuhTempo,
                        LocalDateTime diprosesPada, String pesan) {
        if (reminder == null) {
            throw new IllegalArgumentException("Reminder wajib diisi pada log pengingat.");
        }
        if (waktuJatuhTempo == null) {
            throw new IllegalArgumentException("Waktu jatuh tempo wajib diisi.");
        }
        if (diprosesPada == null) {
            throw new IllegalArgumentException("Waktu pemrosesan wajib diisi.");
        }
        if (pesan == null || pesan.isBlank()) {
            throw new IllegalArgumentException("Pesan pengingat wajib diisi.");
        }
        this.reminder = reminder;
        this.waktuJatuhTempo = waktuJatuhTempo;
        this.diprosesPada = diprosesPada;
        this.pesan = pesan.strip();
        this.dibaca = false;
    }

    /**
     * Menandai notifikasi pengingat ini sudah dibaca oleh orang tua.
     */
    public void tandaiDibaca() {
        this.dibaca = true;
    }

    /** @return pengingat yang terkait */
    public Reminder getReminder() {
        return reminder;
    }

    /** @return waktu jadwal kejadian yang jatuh tempo */
    public LocalDateTime getWaktuJatuhTempo() {
        return waktuJatuhTempo;
    }

    /** @return waktu aktual saat pengingat diproses */
    public LocalDateTime getDiprosesPada() {
        return diprosesPada;
    }

    /** @return pesan ringkasan pengingat dalam aplikasi */
    public String getPesan() {
        return pesan;
    }

    /** @return true jika notifikasi sudah dibaca oleh pengguna */
    public boolean isDibaca() {
        return dibaca;
    }
}
