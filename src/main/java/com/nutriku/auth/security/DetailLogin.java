package com.nutriku.auth.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

/**
 * Detail tambahan saat login: peran yang dipilih di form ("Masuk sebagai").
 */
public class DetailLogin extends WebAuthenticationDetails {

    private final String peran;

    /**
     * @param request request POST /login yang berisi parameter "peran"
     */
    public DetailLogin(HttpServletRequest request) {
        super(request);
        this.peran = request.getParameter("peran");
    }

    /**
     * @return peran yang dipilih di form, contoh "ORANG_TUA", atau null jika tidak dikirim
     */
    public String getPeran() {
        return peran;
    }
}
