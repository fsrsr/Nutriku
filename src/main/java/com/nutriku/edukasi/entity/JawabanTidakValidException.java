package com.nutriku.edukasi.entity;

/**
 * Exception yang dicek (checked) saat quiz tidak bisa dinilai, misalnya quiz belum punya soal
 * atau pengguna yang mengerjakan tidak diketahui. Pemanggil {@link Quiz#periksa} wajib menanganinya.
 */
public class JawabanTidakValidException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param pesan penjelasan kenapa quiz tidak bisa dinilai
     */
    public JawabanTidakValidException(String pesan) {
        super(pesan);
    }
}
