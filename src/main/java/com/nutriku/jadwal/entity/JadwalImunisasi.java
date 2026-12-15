package com.nutriku.jadwal.entity;

import com.nutriku.anak.entity.Anak;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Jadwal imunisasi untuk anak, menyimpan jenis imunisasi dan urutan dosisnya.
 * Turunan konkret dari {@link Jadwal} dengan nilai diskriminator {@code IMUNISASI}.
 */
@Entity
@DiscriminatorValue("IMUNISASI")
public class JadwalImunisasi extends Jadwal {

    @Column(name = "jenis_imunisasi", length = 100)
    private String jenisImunisasi;

    @Column(name = "dosis_ke")
    private Integer dosisKe;

    /** Konstruktor kosong untuk JPA. */
    protected JadwalImunisasi() {
    }

    /**
     * @param anak           anak yang dijadwalkan
     * @param judul          nama jadwal imunisasi
     * @param tanggal        tanggal pelaksanaan
     * @param jam            jam pelaksanaan
     * @param lokasi         lokasi imunisasi, boleh null
     * @param catatan        catatan tambahan, boleh null
     * @param jenisImunisasi jenis vaksin atau imunisasi, boleh null
     * @param dosisKe        urutan dosis (misalnya 1, 2), boleh null
     */
    public JadwalImunisasi(Anak anak, String judul, LocalDate tanggal, LocalTime jam,
                           String lokasi, String catatan, String jenisImunisasi, Integer dosisKe) {
        super(anak, judul, tanggal, jam, lokasi, catatan);
        setJenisImunisasi(jenisImunisasi);
        setDosisKe(dosisKe);
    }

    /** @return "Imunisasi" */
    @Override
    public String getJenis() {
        return "Imunisasi";
    }

    /** @return "syringe" */
    @Override
    public String getIkon() {
        return "syringe";
    }

    /** @return jenis imunisasi, boleh null */
    public String getJenisImunisasi() {
        return jenisImunisasi;
    }

    /** @param jenisImunisasi jenis imunisasi, teks kosong diubah menjadi null */
    public void setJenisImunisasi(String jenisImunisasi) {
        this.jenisImunisasi = (jenisImunisasi == null || jenisImunisasi.isBlank())
                ? null : jenisImunisasi.strip();
    }

    /** @return urutan dosis imunisasi, boleh null (wrapper Integer karena strategi SINGLE_TABLE) */
    public Integer getDosisKe() {
        return dosisKe;
    }

    /** @param dosisKe urutan dosis imunisasi, bila diisi minimal 1 */
    public void setDosisKe(Integer dosisKe) {
        if (dosisKe != null && dosisKe < 1) {
            throw new IllegalArgumentException("Urutan dosis imunisasi minimal 1.");
        }
        this.dosisKe = dosisKe;
    }
}
