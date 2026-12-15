package com.nutriku.jadwal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO form terpadu untuk menambah jadwal (Posyandu/Imunisasi) atau pengingat (Makan/Pengukuran/Lainnya).
 */
public class JadwalForm {

    /** Nilai kategori Posyandu. */
    public static final String KATEGORI_POSYANDU = "POSYANDU";

    /** Nilai kategori Imunisasi. */
    public static final String KATEGORI_IMUNISASI = "IMUNISASI";

    /** Nilai pengulangan sekali (non-berulang). */
    public static final String PENGULANGAN_SEKALI = "SEKALI";

    @NotBlank(message = "Nama kegiatan wajib diisi.")
    @Size(max = 150, message = "Nama kegiatan maksimal 150 karakter.")
    private String judul;

    @NotBlank(message = "Kategori wajib dipilih.")
    private String kategori = KATEGORI_POSYANDU;

    @NotNull(message = "Tanggal wajib diisi.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tanggal;

    @NotNull(message = "Jam wajib diisi.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime jam;

    private Long anakId;

    @Size(max = 150, message = "Lokasi maksimal 150 karakter.")
    private String lokasi;

    @Size(max = 300, message = "Catatan maksimal 300 karakter.")
    private String catatan;

    @Size(max = 100, message = "Jenis imunisasi maksimal 100 karakter.")
    private String jenisImunisasi;

    @Min(value = 1, message = "Urutan dosis minimal 1.")
    @Max(value = 20, message = "Urutan dosis maksimal 20.")
    private Integer dosisKe;

    private String pengulangan = PENGULANGAN_SEKALI;

    /**
     * Membuat form default dengan tanggal hari ini, jam 08:30, dan anak aktif (jika ada).
     *
     * @param tanggalDefault tanggal bawaan
     * @param anakAktifId    id anak aktif, boleh null
     * @return form baru dengan nilai awal
     */
    public static JadwalForm bawaan(LocalDate tanggalDefault, Long anakAktifId) {
        JadwalForm form = new JadwalForm();
        form.setTanggal(tanggalDefault);
        form.setJam(LocalTime.of(8, 30));
        form.setAnakId(anakAktifId);
        return form;
    }

    /** @return true jika kategori adalah Posyandu atau Imunisasi (disimpan sebagai Jadwal) */
    public boolean isKategoriJadwal() {
        return KATEGORI_POSYANDU.equalsIgnoreCase(kategori)
                || KATEGORI_IMUNISASI.equalsIgnoreCase(kategori);
    }

    /** @return nama kegiatan */
    public String getJudul() {
        return judul;
    }

    /** @param judul nama kegiatan */
    public void setJudul(String judul) {
        this.judul = judul;
    }

    /** @return kode kategori */
    public String getKategori() {
        return kategori;
    }

    /** @param kategori kode kategori */
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /** @return tanggal kegiatan */
    public LocalDate getTanggal() {
        return tanggal;
    }

    /** @param tanggal tanggal kegiatan */
    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    /** @return jam kegiatan */
    public LocalTime getJam() {
        return jam;
    }

    /** @param jam jam kegiatan */
    public void setJam(LocalTime jam) {
        this.jam = jam;
    }

    /** @return id anak terkait, opsional untuk Reminder */
    public Long getAnakId() {
        return anakId;
    }

    /** @param anakId id anak terkait */
    public void setAnakId(Long anakId) {
        this.anakId = anakId;
    }

    /** @return lokasi kegiatan */
    public String getLokasi() {
        return lokasi;
    }

    /** @param lokasi lokasi kegiatan */
    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    /** @return catatan tambahan */
    public String getCatatan() {
        return catatan;
    }

    /** @param catatan catatan tambahan */
    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    /** @return jenis imunisasi */
    public String getJenisImunisasi() {
        return jenisImunisasi;
    }

    /** @param jenisImunisasi jenis imunisasi */
    public void setJenisImunisasi(String jenisImunisasi) {
        this.jenisImunisasi = jenisImunisasi;
    }

    /** @return urutan dosis imunisasi */
    public Integer getDosisKe() {
        return dosisKe;
    }

    /** @param dosisKe urutan dosis imunisasi */
    public void setDosisKe(Integer dosisKe) {
        this.dosisKe = dosisKe;
    }

    /** @return pola pengulangan (SEKALI, HARIAN, MINGGUAN, BULANAN) */
    public String getPengulangan() {
        return pengulangan;
    }

    /** @param pengulangan pola pengulangan */
    public void setPengulangan(String pengulangan) {
        this.pengulangan = pengulangan;
    }
}
