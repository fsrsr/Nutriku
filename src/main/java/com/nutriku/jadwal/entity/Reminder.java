package com.nutriku.jadwal.entity;

import com.nutriku.anak.entity.Anak;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.common.entity.BaseEntity;
import com.nutriku.config.WaktuConfig;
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
     * @param judul    judul pengingat (wajib)
     * @param kategori kategori pengingat (wajib)
     * @param tanggal  tanggal mulai pengingat (wajib)
     * @param jam      jam pengingat (wajib)
     */
    protected Reminder(OrangTua pemilik, Anak anak, String judul, KategoriReminder kategori,
                       LocalDate tanggal, LocalTime jam) {
        setPemilik(pemilik);
        this.anak = anak;
        setJudul(judul);
        setKategori(kategori);
        setTanggal(tanggal);
        setJam(jam);
        this.aktif = true;
    }

    /**
     * Memeriksa apakah pengingat ini aktif dan sudah jatuh tempo pada waktu {@code sekarang}.
     * Sesuai rancangan class diagram {@code isJatuhTempo(sekarang: LocalDateTime): boolean}.
     * Di-override oleh {@link ReminderBerulang} untuk menyesuaikan pola pengulangan.
     *
     * @param sekarang waktu acuan pemeriksaan
     * @return true jika pengingat aktif dan sudah mencapai waktu jatuh tempo
     */
    public boolean isJatuhTempo(LocalDateTime sekarang) {
        if (!aktif || sekarang == null) {
            return false;
        }
        return !sekarang.isBefore(getWaktuAwal());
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
     * Menonaktifkan pengingat sehingga tidak lagi diproses atau muncul sebagai pengingat aktif.
     */
    public void nonaktifkan() {
        this.aktif = false;
    }

    /**
     * Mengaktifkan kembali pengingat.
     */
    public void aktifkan() {
        this.aktif = true;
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
     * Menghitung waktu pengingat berikutnya relatif terhadap waktu sekarang (zona Asia/Jakarta).
     * Overload tanpa parameter sesuai rancangan class diagram {@code hitungWaktuBerikutnya(): LocalDateTime}.
     *
     * @return waktu pengingat berikutnya, atau {@code null} jika nonaktif atau sudah lewat
     */
    public LocalDateTime hitungWaktuBerikutnya() {
        return hitungWaktuBerikutnya(LocalDateTime.now(WaktuConfig.ZONA_JAKARTA)).orElse(null);
    }

    /**
     * Menghitung waktu kejadian pengingat berikutnya mulai dari waktu acuan {@code dari}.
     * Diimplementasikan secara polimorfik oleh {@link ReminderSekali} dan {@link ReminderBerulang}.
     *
     * @param dari waktu acuan (inklusif)
     * @return waktu pengingat berikutnya, atau kosong jika sudah tidak aktif atau sudah lewat
     */
    public abstract Optional<LocalDateTime> hitungWaktuBerikutnya(LocalDateTime dari);

    /**
     * Mengembalikan waktu kejadian yang sedang jatuh tempo pada {@code sekarang},
     * digunakan oleh scheduler untuk mencegah pemrosesan ganda pada kejadian yang sama.
     *
     * @param sekarang waktu pemeriksaan scheduler
     * @return waktu kejadian jatuh tempo, atau kosong jika tidak sedang jatuh tempo
     */
    public abstract Optional<LocalDateTime> waktuJatuhTempoSaat(LocalDateTime sekarang);

    /** @return label ringkas pola pengingat, contoh "Sekali" atau "Berulang Harian" */
    public abstract String getKeteranganPola();

    /** @return orang tua pemilik pengingat */
    public OrangTua getPemilik() {
        return pemilik;
    }

    /** @param pemilik orang tua pemilik (wajib) */
    public void setPemilik(OrangTua pemilik) {
        if (pemilik == null) {
            throw new IllegalArgumentException("Pemilik pengingat wajib diisi.");
        }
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

    /** @param judul judul pengingat, spasi di awal dan akhir dibuang (wajib tidak kosong) */
    public void setJudul(String judul) {
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul pengingat wajib diisi.");
        }
        this.judul = judul.strip();
    }

    /** @return kategori pengingat */
    public KategoriReminder getKategori() {
        return kategori;
    }

    /** @param kategori kategori pengingat (wajib) */
    public void setKategori(KategoriReminder kategori) {
        if (kategori == null) {
            throw new IllegalArgumentException("Kategori pengingat wajib dipilih.");
        }
        this.kategori = kategori;
    }

    /** @return tanggal mulai pengingat */
    public LocalDate getTanggal() {
        return tanggal;
    }

    /** @param tanggal tanggal mulai pengingat (wajib) */
    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal pengingat wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    /** @return jam pengingat */
    public LocalTime getJam() {
        return jam;
    }

    /** @param jam jam pengingat (wajib) */
    public void setJam(LocalTime jam) {
        if (jam == null) {
            throw new IllegalArgumentException("Jam pengingat wajib diisi.");
        }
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
