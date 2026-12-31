package com.nutriku.auth.service;

/**
 * Kesalahan saat mengubah profil, kata sandi, atau email yang ditampilkan ke pengguna.
 * Membawa nama field form agar pesan muncul di bawah input yang tepat.
 */
public class ProfilGagalException extends RuntimeException {

    private final String field;

    /**
     * @param field nama field form yang salah, atau null untuk pesan umum
     * @param pesan pesan untuk pengguna
     */
    public ProfilGagalException(String field, String pesan) {
        super(pesan);
        this.field = field;
    }

    /** @return nama field form yang salah, atau null */
    public String getField() {
        return field;
    }
}
