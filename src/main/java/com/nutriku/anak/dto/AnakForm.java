package com.nutriku.anak.dto;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Form tambah / edit data anak.
 */
public class AnakForm {

    @NotBlank(message = "Nama anak wajib diisi.")
    @Size(max = 100, message = "Nama anak maksimal 100 karakter.")
    private String nama;

    @NotNull(message = "Tanggal lahir wajib diisi.")
    @TanggalLahirBalita
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tanggalLahir;

    @NotNull(message = "Jenis kelamin wajib dipilih.")
    private JenisKelamin jenisKelamin = JenisKelamin.PEREMPUAN;

    /**
     * @param anak anak yang diedit
     * @return form berisi data anak tersebut
     */
    public static AnakForm dari(Anak anak) {
        AnakForm form = new AnakForm();
        form.setNama(anak.getNama());
        form.setTanggalLahir(anak.getTanggalLahir());
        form.setJenisKelamin(anak.getJenisKelamin());
        return form;
    }

    /** @return nama anak */
    public String getNama() {
        return nama;
    }

    /** @param nama nama anak */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return tanggal lahir */
    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    /** @param tanggalLahir tanggal lahir */
    public void setTanggalLahir(LocalDate tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    /** @return jenis kelamin */
    public JenisKelamin getJenisKelamin() {
        return jenisKelamin;
    }

    /** @param jenisKelamin jenis kelamin */
    public void setJenisKelamin(JenisKelamin jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }
}
