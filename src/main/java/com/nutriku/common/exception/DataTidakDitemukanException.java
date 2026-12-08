package com.nutriku.common.exception;

/**
 * Dilempar saat data yang diminta tidak ada di database. Ditampilkan sebagai halaman 404.
 */
public class DataTidakDitemukanException extends RuntimeException {

    /**
     * Membuat exception dengan pesan.
     *
     * @param pesan penjelasan data yang tidak ditemukan
     */
    public DataTidakDitemukanException(String pesan) {
        super(pesan);
    }

    /**
     * Membuat exception untuk entity dan id tertentu.
     *
     * @param namaData nama data, misalnya "Anak"
     * @param id       id yang dicari
     */
    public DataTidakDitemukanException(String namaData, Object id) {
        super(namaData + " dengan id " + id + " tidak ditemukan");
    }
}
