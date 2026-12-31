package com.nutriku.jadwal.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Penjadwal berkala berbasis Spring Scheduler yang memeriksa pengingat jatuh tempo
 * setiap interval tertentu (bawaan setiap 60 detik) dan mendelegasikan pemrosesannya
 * ke {@link JadwalService#prosesReminderJatuhTempo()}.
 */
@Component
public class ReminderScheduler {

    private static final Logger LOG = LoggerFactory.getLogger(ReminderScheduler.class);

    private final JadwalService jadwalService;

    /**
     * @param jadwalService layanan jadwal dan pengingat
     */
    public ReminderScheduler(JadwalService jadwalService) {
        this.jadwalService = jadwalService;
    }

    /**
     * Memeriksa dan memproses seluruh pengingat yang sudah jatuh tempo.
     * Dijalankan otomatis pada profil non-test oleh Spring Scheduler.
     */
    @Scheduled(fixedRateString = "${nutriku.reminder.interval-ms:60000}")
    public void jalankanPemeriksaan() {
        int jumlah = jadwalService.prosesReminderJatuhTempo();
        if (jumlah > 0) {
            LOG.info("ReminderScheduler: {} pengingat jatuh tempo selesai diproses.", jumlah);
        }
    }
}
