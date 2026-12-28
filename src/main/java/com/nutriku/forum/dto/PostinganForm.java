package com.nutriku.forum.dto;

import com.nutriku.forum.entity.KategoriForum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form buat diskusi baru.
 */
public class PostinganForm {

    @NotBlank(message = "Judul wajib diisi.")
    @Size(max = 150, message = "Judul maksimal 150 karakter.")
    private String judul;

    @NotNull(message = "Kategori wajib dipilih.")
    private KategoriForum kategori = KategoriForum.MPASI;

    @NotBlank(message = "Isi diskusi wajib diisi.")
    @Size(max = 2000, message = "Isi diskusi maksimal 2000 karakter.")
    private String isi;

    /** @return judul topik */
    public String getJudul() {
        return judul;
    }

    /** @param judul judul topik */
    public void setJudul(String judul) {
        this.judul = judul;
    }

    /** @return kategori topik */
    public KategoriForum getKategori() {
        return kategori;
    }

    /** @param kategori kategori topik */
    public void setKategori(KategoriForum kategori) {
        this.kategori = kategori;
    }

    /** @return isi diskusi */
    public String getIsi() {
        return isi;
    }

    /** @param isi isi diskusi; baris baru disamakan agar hitungan karakter sama dengan di browser */
    public void setIsi(String isi) {
        this.isi = isi == null ? null : isi.replace("\r\n", "\n");
    }
}
