package com.nutriku.auth.dto;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form data diri di halaman profil orang tua.
 */
public class ProfilEditForm {

    @NotBlank(message = "Nama lengkap wajib diisi.")
    @Size(max = 100, message = "Nama maksimal 100 karakter.")
    private String nama;

    @NotBlank(message = "Nomor HP wajib diisi.")
    @Pattern(regexp = "^(\\+62|0)8[0-9]{7,12}$", message = "Nomor HP tidak valid, contoh 081234567890.")
    private String noHp;

    @NotBlank(message = "Alamat / RW wajib diisi.")
    @Size(max = 200, message = "Alamat maksimal 200 karakter.")
    private String alamat;

    @NotNull(message = "Status pengguna wajib dipilih.")
    private StatusPengguna statusPengguna;

    @DecimalMin(value = "30", message = "Berat badan ibu antara 30 sampai 150 kg.")
    @DecimalMax(value = "150", message = "Berat badan ibu antara 30 sampai 150 kg.")
    private Double beratBadanIbu;

    /**
     * Mengisi form dengan data profil yang tersimpan.
     *
     * @param orangTua pengguna yang login
     * @return form berisi data saat ini
     */
    public static ProfilEditForm dari(OrangTua orangTua) {
        ProfilEditForm form = new ProfilEditForm();
        form.nama = orangTua.getNama();
        form.noHp = orangTua.getNoHp();
        form.alamat = orangTua.getAlamat();
        form.statusPengguna = orangTua.getStatusPengguna();
        form.beratBadanIbu = orangTua.getBeratBadanIbu();
        return form;
    }

    /** @return nama lengkap */
    public String getNama() {
        return nama;
    }

    /** @param nama nama lengkap */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return nomor HP */
    public String getNoHp() {
        return noHp;
    }

    /** @param noHp nomor HP */
    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    /** @return alamat */
    public String getAlamat() {
        return alamat;
    }

    /** @param alamat alamat */
    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    /** @return status pengguna */
    public StatusPengguna getStatusPengguna() {
        return statusPengguna;
    }

    /** @param statusPengguna status pengguna */
    public void setStatusPengguna(StatusPengguna statusPengguna) {
        this.statusPengguna = statusPengguna;
    }

    /** @return berat badan ibu dalam kg, boleh null */
    public Double getBeratBadanIbu() {
        return beratBadanIbu;
    }

    /** @param beratBadanIbu berat badan ibu dalam kg */
    public void setBeratBadanIbu(Double beratBadanIbu) {
        this.beratBadanIbu = beratBadanIbu;
    }
}
