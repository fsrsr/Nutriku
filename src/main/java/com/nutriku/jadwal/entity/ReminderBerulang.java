package com.nutriku.jadwal.entity;

import com.nutriku.anak.entity.Anak;
import com.nutriku.auth.entity.OrangTua;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Pengingat yang berjalan secara berkala (harian, mingguan, atau bulanan).
 * Turunan konkret dari {@link Reminder} dengan nilai diskriminator {@code BERULANG}.
 */
@Entity
@DiscriminatorValue("BERULANG")
public class ReminderBerulang extends Reminder {

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Pengulangan pengulangan;

    /** Konstruktor kosong untuk JPA. */
    protected ReminderBerulang() {
    }

    /**
     * @param pemilik     orang tua pemilik pengingat
     * @param anak        anak yang berkaitan, boleh null
     * @param judul       judul pengingat
     * @param kategori    kategori pengingat
     * @param tanggal     tanggal mulai pengingat
     * @param jam         jam pengingat
     * @param pengulangan pola pengulangan (HARIAN, MINGGUAN, atau BULANAN)
     */
    public ReminderBerulang(OrangTua pemilik, Anak anak, String judul, KategoriReminder kategori,
                            LocalDate tanggal, LocalTime jam, Pengulangan pengulangan) {
        super(pemilik, anak, judul, kategori, tanggal, jam);
        setPengulangan(pengulangan);
    }

    /**
     * Memeriksa apakah pengingat berulang ini aktif dan sudah jatuh tempo pada waktu {@code sekarang}.
     * Jatuh tempo bernilai true jika tanggal {@code sekarang} sesuai jadwal pengulangan
     * dan jam {@code sekarang} sudah mencapai atau melewati jam pengingat.
     *
     * @param sekarang waktu acuan pemeriksaan
     * @return true jika sedang jatuh tempo pada hari dan jam {@code sekarang}
     */
    @Override
    public boolean isJatuhTempo(LocalDateTime sekarang) {
        if (!aktif || sekarang == null || pengulangan == null) {
            return false;
        }
        return isJatuhTempoPada(sekarang.toLocalDate())
                && !sekarang.toLocalTime().isBefore(jam);
    }

    /**
     * Menghitung kejadian pengingat berikutnya mulai dari {@code dari} sesuai pola {@link Pengulangan}.
     * Untuk pola {@link Pengulangan#BULANAN}, perhitungan mengacu ke tanggal awal sehingga tanggal 31
     * otomatis menyesuaikan hari terakhir bulan yang lebih pendek (misalnya 28/29 Februari atau 30 April)
     * dan kembali ke tanggal 31 pada bulan yang memiliki 31 hari.
     *
     * @param dari waktu acuan (inklusif)
     * @return waktu kejadian berikutnya, atau kosong jika pengingat nonaktif
     */
    @Override
    public Optional<LocalDateTime> hitungWaktuBerikutnya(LocalDateTime dari) {
        if (!aktif || pengulangan == null) {
            return Optional.empty();
        }
        LocalDateTime awal = getWaktuAwal();
        if (dari == null || !awal.isBefore(dari)) {
            return Optional.of(awal);
        }
        return Optional.of(switch (pengulangan) {
            case HARIAN -> hitungHarian(dari);
            case MINGGUAN -> hitungMingguan(dari);
            case BULANAN -> hitungBulanan(dari);
        });
    }

    /**
     * Mengembalikan waktu kejadian yang sedang jatuh tempo pada tanggal {@code sekarang}.
     *
     * @param sekarang waktu pemeriksaan scheduler
     * @return waktu kejadian jatuh tempo pada tanggal tersebut, atau kosong jika tidak jatuh tempo
     */
    @Override
    public Optional<LocalDateTime> waktuJatuhTempoSaat(LocalDateTime sekarang) {
        if (!isJatuhTempo(sekarang)) {
            return Optional.empty();
        }
        return Optional.of(LocalDateTime.of(sekarang.toLocalDate(), jam));
    }

    private LocalDateTime hitungHarian(LocalDateTime dari) {
        long selisihHari = Math.max(0, ChronoUnit.DAYS.between(tanggal, dari.toLocalDate()));
        LocalDateTime kandidat = LocalDateTime.of(tanggal.plusDays(selisihHari), jam);
        return kandidat.isBefore(dari) ? kandidat.plusDays(1) : kandidat;
    }

    private LocalDateTime hitungMingguan(LocalDateTime dari) {
        long selisihMinggu = Math.max(0, ChronoUnit.WEEKS.between(tanggal, dari.toLocalDate()));
        LocalDateTime kandidat = LocalDateTime.of(tanggal.plusWeeks(selisihMinggu), jam);
        return kandidat.isBefore(dari) ? kandidat.plusWeeks(1) : kandidat;
    }

    private LocalDateTime hitungBulanan(LocalDateTime dari) {
        long selisihBulan = Math.max(0,
                ChronoUnit.MONTHS.between(YearMonth.from(tanggal), YearMonth.from(dari.toLocalDate())));
        LocalDateTime kandidat = LocalDateTime.of(tanggal.plusMonths(selisihBulan), jam);
        if (kandidat.isBefore(dari)) {
            kandidat = LocalDateTime.of(tanggal.plusMonths(selisihBulan + 1), jam);
        }
        return kandidat;
    }

    /** @return contoh "Berulang Harian", "Berulang Mingguan", atau "Berulang Bulanan" */
    @Override
    public String getKeteranganPola() {
        return pengulangan == null ? "Berulang" : "Berulang " + pengulangan.getLabel();
    }

    /** @return pola pengulangan */
    public Pengulangan getPengulangan() {
        return pengulangan;
    }

    /** @param pengulangan pola pengulangan baru (wajib) */
    public void setPengulangan(Pengulangan pengulangan) {
        if (pengulangan == null) {
            throw new IllegalArgumentException("Pola pengulangan wajib dipilih.");
        }
        this.pengulangan = pengulangan;
    }
}
