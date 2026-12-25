package com.nutriku.edukasi.dto;

import com.nutriku.edukasi.entity.MateriVideo;
import com.nutriku.edukasi.entity.Modul;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form tambah / edit modul edukasi di halaman admin.
 */
public class ModulForm {

    @NotBlank(message = "Judul wajib diisi.")
    @Size(max = 150, message = "Judul maksimal 150 karakter.")
    private String judul;

    @NotBlank(message = "Kategori wajib diisi.")
    @Size(max = 50, message = "Kategori maksimal 50 karakter.")
    private String kategori;

    @NotBlank(message = "Ringkasan wajib diisi.")
    @Size(max = 300, message = "Ringkasan maksimal 300 karakter.")
    private String ringkasan;

    @NotNull(message = "Durasi wajib diisi.")
    @Min(value = 1, message = "Durasi minimal 1 menit.")
    @Max(value = Modul.DURASI_MAKS_MENIT, message = "Durasi maksimal 120 menit.")
    private Integer durasiMenit = 4;

    @Size(max = 255, message = "Link YouTube terlalu panjang.")
    private String urlYoutube;

    @NotBlank(message = "Poin penting wajib diisi.")
    private String poin;

    /**
     * @param modul modul yang diedit (materi dan quiz sudah dimuat)
     * @return form berisi data modul
     */
    public static ModulForm dari(Modul modul) {
        ModulForm form = new ModulForm();
        form.setJudul(modul.getJudul());
        form.setKategori(modul.getKategori());
        form.setRingkasan(modul.getRingkasan());
        form.setDurasiMenit(modul.getDurasiMenit());
        modul.getVideo().ifPresent(v -> form.setUrlYoutube(v.getUrlYoutube()));
        modul.getTeks().ifPresent(t -> form.setPoin(t.getIsi()));
        return form;
    }

    /**
     * Link YouTube boleh kosong, tetapi jika diisi harus link video YouTube yang dikenali.
     *
     * @return true jika kosong atau valid
     */
    @AssertTrue(message = "Link YouTube tidak dikenali. Contoh: https://www.youtube.com/watch?v=xxxxxxxxxxx")
    public boolean isUrlYoutubeValid() {
        return urlYoutube == null || urlYoutube.isBlank() || MateriVideo.isUrlValid(urlYoutube);
    }

    /** @return judul */
    public String getJudul() {
        return judul;
    }

    /** @param judul judul */
    public void setJudul(String judul) {
        this.judul = judul;
    }

    /** @return kategori */
    public String getKategori() {
        return kategori;
    }

    /** @param kategori kategori */
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /** @return ringkasan */
    public String getRingkasan() {
        return ringkasan;
    }

    /** @param ringkasan ringkasan */
    public void setRingkasan(String ringkasan) {
        this.ringkasan = ringkasan;
    }

    /** @return durasi dalam menit */
    public Integer getDurasiMenit() {
        return durasiMenit;
    }

    /** @param durasiMenit durasi dalam menit */
    public void setDurasiMenit(Integer durasiMenit) {
        this.durasiMenit = durasiMenit;
    }

    /** @return link YouTube, boleh kosong */
    public String getUrlYoutube() {
        return urlYoutube;
    }

    /** @param urlYoutube link YouTube */
    public void setUrlYoutube(String urlYoutube) {
        this.urlYoutube = urlYoutube;
    }

    /** @return poin penting, satu per baris */
    public String getPoin() {
        return poin;
    }

    /** @param poin poin penting, satu per baris */
    public void setPoin(String poin) {
        this.poin = poin;
    }
}
