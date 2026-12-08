package com.nutriku.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Mengubah exception domain menjadi halaman error yang ramah pengguna.
 * Error lain (500, URL tidak ada) ditangani Spring Boot memakai templates/error/*.html.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Menampilkan halaman 404 saat data tidak ditemukan.
     *
     * @param ex exception yang dilempar Service
     * @return halaman error/404
     */
    @ExceptionHandler(DataTidakDitemukanException.class)
    public ModelAndView tanganiTidakDitemukan(DataTidakDitemukanException ex) {
        log.debug("Data tidak ditemukan: {}", ex.getMessage());
        return buatHalaman("error/404", HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Menampilkan halaman 403 saat pengguna mengakses data milik orang lain.
     *
     * @param ex exception yang dilempar Service
     * @return halaman error/403
     */
    @ExceptionHandler(AksesDitolakException.class)
    public ModelAndView tanganiAksesDitolak(AksesDitolakException ex) {
        log.warn("Akses ditolak: {}", ex.getMessage());
        return buatHalaman("error/403", HttpStatus.FORBIDDEN, ex.getMessage());
    }

    private ModelAndView buatHalaman(String template, HttpStatus status, String pesan) {
        ModelAndView mav = new ModelAndView(template);
        mav.setStatus(status);
        mav.addObject("pesan", pesan);
        return mav;
    }
}
