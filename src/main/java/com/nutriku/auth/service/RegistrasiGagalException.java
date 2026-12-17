package com.nutriku.auth.service;

/**
 * Kegagalan registrasi yang ditampilkan ke pengguna, misalnya email sudah terdaftar atau kode OTP salah.
 */
public class RegistrasiGagalException extends RuntimeException {

    private final String field;

    /**
     * @param field nama field form yang salah, atau null untuk pesan umum
     * @param pesan pesan untuk pengguna
     */
    public RegistrasiGagalException(String field, String pesan) {
        super(pesan);
        this.field = field;
    }

    /**
     * @return nama field form yang salah, atau null untuk pesan umum
     */
    public String getField() {
        return field;
    }
}
