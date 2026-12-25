package com.nutriku.edukasi.dto;

import com.nutriku.edukasi.entity.Soal;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form tambah / edit soal quiz di halaman admin. Pilihan D boleh kosong (soal 3 pilihan).
 */
public class SoalForm {

    @NotNull(message = "Modul wajib dipilih.")
    private Long modulId;

    @NotBlank(message = "Pertanyaan wajib diisi.")
    @Size(max = 300, message = "Pertanyaan maksimal 300 karakter.")
    private String pertanyaan;

    @NotBlank(message = "Pilihan A wajib diisi.")
    @Size(max = 200, message = "Pilihan maksimal 200 karakter.")
    private String pilihanA;

    @NotBlank(message = "Pilihan B wajib diisi.")
    @Size(max = 200, message = "Pilihan maksimal 200 karakter.")
    private String pilihanB;

    @NotBlank(message = "Pilihan C wajib diisi.")
    @Size(max = 200, message = "Pilihan maksimal 200 karakter.")
    private String pilihanC;

    @Size(max = 200, message = "Pilihan maksimal 200 karakter.")
    private String pilihanD;

    @NotBlank(message = "Kunci jawaban wajib dipilih.")
    @Pattern(regexp = "[A-D]", message = "Kunci jawaban harus A, B, C, atau D.")
    private String kunci = "A";

    @NotBlank(message = "Pembahasan wajib diisi.")
    @Size(max = 500, message = "Pembahasan maksimal 500 karakter.")
    private String pembahasan;

    /**
     * @param soal soal yang diedit (quiz dan modulnya sudah dimuat)
     * @return form berisi data soal
     */
    public static SoalForm dari(Soal soal) {
        SoalForm form = new SoalForm();
        form.setModulId(soal.getQuiz().getModul().getId());
        form.setPertanyaan(soal.getPertanyaan());
        form.setPilihanA(soal.getPilihanA());
        form.setPilihanB(soal.getPilihanB());
        form.setPilihanC(soal.getPilihanC());
        form.setPilihanD(soal.getPilihanD());
        form.setKunci(String.valueOf(soal.getKunci()));
        form.setPembahasan(soal.getPembahasan());
        return form;
    }

    /**
     * Kunci D hanya boleh dipilih jika pilihan D diisi.
     *
     * @return true jika kunci sesuai dengan pilihan yang terisi
     */
    @AssertTrue(message = "Kunci D dipilih, tetapi pilihan D masih kosong.")
    public boolean isKunciSesuaiPilihan() {
        return !"D".equals(kunci) || (pilihanD != null && !pilihanD.isBlank());
    }

    /** @return huruf kunci sebagai char */
    public char getKunciHuruf() {
        return kunci.charAt(0);
    }

    /** @return id modul */
    public Long getModulId() {
        return modulId;
    }

    /** @param modulId id modul */
    public void setModulId(Long modulId) {
        this.modulId = modulId;
    }

    /** @return pertanyaan */
    public String getPertanyaan() {
        return pertanyaan;
    }

    /** @param pertanyaan pertanyaan */
    public void setPertanyaan(String pertanyaan) {
        this.pertanyaan = pertanyaan;
    }

    /** @return pilihan A */
    public String getPilihanA() {
        return pilihanA;
    }

    /** @param pilihanA pilihan A */
    public void setPilihanA(String pilihanA) {
        this.pilihanA = pilihanA;
    }

    /** @return pilihan B */
    public String getPilihanB() {
        return pilihanB;
    }

    /** @param pilihanB pilihan B */
    public void setPilihanB(String pilihanB) {
        this.pilihanB = pilihanB;
    }

    /** @return pilihan C */
    public String getPilihanC() {
        return pilihanC;
    }

    /** @param pilihanC pilihan C */
    public void setPilihanC(String pilihanC) {
        this.pilihanC = pilihanC;
    }

    /** @return pilihan D, boleh kosong */
    public String getPilihanD() {
        return pilihanD;
    }

    /** @param pilihanD pilihan D */
    public void setPilihanD(String pilihanD) {
        this.pilihanD = pilihanD;
    }

    /** @return huruf kunci (A sampai D) */
    public String getKunci() {
        return kunci;
    }

    /** @param kunci huruf kunci */
    public void setKunci(String kunci) {
        this.kunci = kunci;
    }

    /** @return pembahasan */
    public String getPembahasan() {
        return pembahasan;
    }

    /** @param pembahasan pembahasan */
    public void setPembahasan(String pembahasan) {
        this.pembahasan = pembahasan;
    }
}
