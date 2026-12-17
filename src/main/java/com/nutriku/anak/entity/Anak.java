package com.nutriku.anak.entity;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.common.entity.BaseEntity;
import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.pengukuran.entity.Pengukuran;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Data anak (balita) milik satu orang tua. Komposisi: anak hanya ada selama orang tuanya ada,
 * dan pengukuran anak ikut terhapus saat anak dihapus.
 */
@Entity
@Table(name = "anak")
public class Anak extends BaseEntity {

    /** Batas usia anak yang dipantau (bulan). */
    public static final int USIA_MAKS_BULAN = 60;

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(name = "tanggal_lahir", nullable = false)
    private LocalDate tanggalLahir;

    @Enumerated(EnumType.STRING)
    @Column(name = "jenis_kelamin", nullable = false, length = 20)
    private JenisKelamin jenisKelamin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orang_tua_id", nullable = false)
    private OrangTua orangTua;

    @OneToMany(mappedBy = "anak", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("tanggalUkur ASC")
    private List<Pengukuran> pengukuranList = new ArrayList<>();

    /** Konstruktor kosong untuk JPA. */
    protected Anak() {
    }

    /**
     * @param nama         nama anak
     * @param tanggalLahir tanggal lahir
     * @param jenisKelamin jenis kelamin
     */
    public Anak(String nama, LocalDate tanggalLahir, JenisKelamin jenisKelamin) {
        this.nama = nama;
        this.tanggalLahir = tanggalLahir;
        this.jenisKelamin = jenisKelamin;
    }

    /**
     * Memeriksa tanggal lahir: tidak boleh di masa depan dan usia maksimal {@value #USIA_MAKS_BULAN} bulan.
     *
     * @param tanggalLahir tanggal lahir yang diperiksa
     * @param hariIni      tanggal hari ini
     * @return pesan kesalahan, atau kosong jika valid
     */
    public static Optional<String> periksaTanggalLahir(LocalDate tanggalLahir, LocalDate hariIni) {
        if (tanggalLahir.isAfter(hariIni)) {
            return Optional.of("Tanggal lahir tidak boleh di masa depan.");
        }
        if (Period.between(tanggalLahir, hariIni).toTotalMonths() > USIA_MAKS_BULAN) {
            return Optional.of("Usia anak maksimal " + USIA_MAKS_BULAN + " bulan (5 tahun).");
        }
        return Optional.empty();
    }

    /**
     * Menghitung usia dalam bulan penuh.
     *
     * @param pada tanggal acuan
     * @return usia dalam bulan, minimal 0
     */
    public int hitungUsiaBulan(LocalDate pada) {
        return (int) Math.max(0, Period.between(tanggalLahir, pada).toTotalMonths());
    }

    /**
     * @param pada tanggal acuan
     * @return usia dalam teks, contoh "2 thn 10 bln" atau "8 bln"
     */
    public String getUsiaTeks(LocalDate pada) {
        int bulan = hitungUsiaBulan(pada);
        return bulan < 12 ? bulan + " bln" : (bulan / 12) + " thn " + (bulan % 12) + " bln";
    }

    /** @return dua huruf pertama nama dalam huruf besar, contoh "AI" */
    public String getInisial() {
        String bersih = nama == null ? "" : nama.strip();
        return bersih.isEmpty() ? "?" : bersih.substring(0, Math.min(2, bersih.length())).toUpperCase(Locale.ROOT);
    }

    /**
     * Menambahkan pengukuran ke anak ini.
     *
     * @param p pengukuran baru
     */
    public void tambahPengukuran(Pengukuran p) {
        p.setAnak(this);
        pengukuranList.add(p);
    }

    /** @return pengukuran dengan tanggal paling akhir, kosong jika belum pernah diukur */
    public Optional<Pengukuran> getPengukuranTerakhir() {
        return pengukuranList.stream().max(Comparator.comparing(Pengukuran::getTanggalUkur));
    }

    /** @return status gizi dari pengukuran terakhir yang sudah dinilai */
    public Optional<StatusGizi> getStatusTerakhir() {
        return getPengukuranTerakhir().map(Pengukuran::getPenilaian).map(PenilaianRisiko::getStatus);
    }

    /** @return nama anak */
    public String getNama() {
        return nama;
    }

    /** @param nama nama baru */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return tanggal lahir */
    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    /** @param tanggalLahir tanggal lahir baru */
    public void setTanggalLahir(LocalDate tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    /** @return jenis kelamin */
    public JenisKelamin getJenisKelamin() {
        return jenisKelamin;
    }

    /** @param jenisKelamin jenis kelamin baru */
    public void setJenisKelamin(JenisKelamin jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    /** @return orang tua pemilik */
    public OrangTua getOrangTua() {
        return orangTua;
    }

    /**
     * Dipanggil oleh {@link OrangTua#tambahAnak(Anak)}, jangan dipanggil langsung.
     *
     * @param orangTua orang tua pemilik
     */
    public void setOrangTua(OrangTua orangTua) {
        this.orangTua = orangTua;
    }

    /** @return daftar pengukuran urut tanggal (tidak bisa diubah langsung) */
    public List<Pengukuran> getPengukuranList() {
        return Collections.unmodifiableList(pengukuranList);
    }
}
