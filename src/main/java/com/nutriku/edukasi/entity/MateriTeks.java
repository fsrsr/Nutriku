package com.nutriku.edukasi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;

import java.util.Arrays;
import java.util.List;

/**
 * Materi berupa teks poin penting. Satu poin ditulis per baris.
 */
@Entity
@DiscriminatorValue("TEKS")
public class MateriTeks extends Materi {

    @Lob
    @Column(name = "isi")
    private String isi;

    /** Konstruktor kosong untuk JPA. */
    protected MateriTeks() {
    }

    /**
     * @param judul  judul materi, contoh "Poin Penting"
     * @param urutan nomor urutan tampil
     * @param isi    isi teks, satu poin per baris
     */
    public MateriTeks(String judul, int urutan, String isi) {
        super(judul, urutan);
        setIsi(isi);
    }

    /**
     * Memecah isi menjadi daftar poin. Baris kosong diabaikan.
     *
     * @return daftar poin sesuai urutan baris
     */
    public List<String> getPoin() {
        return Arrays.stream(isi.split("\\R"))
                .map(String::strip)
                .filter(baris -> !baris.isEmpty())
                .toList();
    }

    /** @return "Teks" */
    @Override
    public String getTipe() {
        return "Teks";
    }

    /** @return fragment "materiTeks" (daftar poin) */
    @Override
    public String tampilkan() {
        return "materiTeks";
    }

    /** @return isi teks asli */
    public String getIsi() {
        return isi;
    }

    /**
     * @param isi isi teks, tidak boleh kosong
     * @throws IllegalArgumentException jika isi kosong
     */
    public void setIsi(String isi) {
        if (isi == null || isi.isBlank()) {
            throw new IllegalArgumentException("Isi materi wajib diisi.");
        }
        this.isi = isi.strip();
    }
}
