package com.nutriku.anak.service;

import com.nutriku.anak.entity.Anak;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * Menentukan anak aktif yang disimpan di session. Jika belum dipilih atau tidak valid lagi,
 * anak pertama yang dipakai.
 */
@Component
public class AnakAktifResolver {

    /** Kunci atribut session untuk id anak aktif. */
    public static final String KUNCI_SESSION = "anakAktifId";

    private final AnakService anakService;

    /**
     * @param anakService layanan data anak
     */
    public AnakAktifResolver(AnakService anakService) {
        this.anakService = anakService;
    }

    /**
     * @param email   email orang tua yang login
     * @param session session pengguna
     * @return anak aktif, null jika belum punya anak
     */
    public Anak cari(String email, HttpSession session) {
        return tentukan(anakService.daftarAnak(email), session);
    }

    /**
     * Memilih anak aktif dari daftar anak milik orang tua (kepemilikan terjamin).
     *
     * @param daftarAnak anak milik orang tua yang login
     * @param session    session pengguna
     * @return anak aktif, null jika daftar kosong
     */
    public Anak tentukan(List<Anak> daftarAnak, HttpSession session) {
        if (daftarAnak.isEmpty()) {
            session.removeAttribute(KUNCI_SESSION);
            return null;
        }
        Object idTersimpan = session.getAttribute(KUNCI_SESSION);
        return daftarAnak.stream()
                .filter(a -> Objects.equals(a.getId(), idTersimpan))
                .findFirst()
                .orElseGet(() -> {
                    Anak pertama = daftarAnak.get(0);
                    session.setAttribute(KUNCI_SESSION, pertama.getId());
                    return pertama;
                });
    }

    /**
     * @param session session pengguna
     * @param anak    anak yang sudah dicek kepemilikannya lewat {@link AnakService#cariMilik}
     */
    public void pilih(HttpSession session, Anak anak) {
        session.setAttribute(KUNCI_SESSION, anak.getId());
    }
}
