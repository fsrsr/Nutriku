package com.nutriku.auth.security;

import org.springframework.security.authentication.AccountStatusException;

/**
 * Dilempar saat peran yang dipilih di form login berbeda dengan peran akun.
 * Turunan AccountStatusException agar tidak dicoba ulang oleh provider lain.
 */
public class PeranTidakCocokException extends AccountStatusException {

    /**
     * @param pesan pesan untuk log
     */
    public PeranTidakCocokException(String pesan) {
        super(pesan);
    }
}
