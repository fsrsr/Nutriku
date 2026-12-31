package com.nutriku.auth.controller;

import com.nutriku.auth.dto.GantiEmailForm;
import com.nutriku.auth.dto.GantiSandiForm;
import com.nutriku.auth.dto.ProfilEditForm;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.service.PenggunaService;
import com.nutriku.auth.service.ProfilGagalException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Halaman profil orang tua: data diri (termasuk berat badan ibu), ganti kata sandi,
 * dan ganti email dengan verifikasi OTP ke email baru.
 */
@Controller
@RequestMapping("/app/profil")
public class ProfilController {

    /** Atribut session berisi email baru yang menunggu verifikasi OTP. */
    static final String SESSION_EMAIL_BARU = "emailBaruTertunda";

    private static final String KE_PROFIL = "redirect:/app/profil";

    private final PenggunaService penggunaService;
    private final UserDetailsService userDetailsService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    /**
     * @param penggunaService    layanan data pengguna
     * @param userDetailsService pemuat akun untuk memperbarui sesi login setelah email berganti
     */
    public ProfilController(PenggunaService penggunaService, UserDetailsService userDetailsService) {
        this.penggunaService = penggunaService;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Menampilkan halaman profil.
     *
     * @param auth    pengguna yang login
     * @param session session (email baru yang menunggu OTP)
     * @param model   model halaman
     * @return template app/profil
     */
    @GetMapping
    public String tampil(Authentication auth, HttpSession session, Model model) {
        return tampilkan(auth.getName(), session, model);
    }

    /**
     * Menyimpan data diri.
     *
     * @param form    isian data diri
     * @param hasil   hasil validasi
     * @param auth    pengguna yang login
     * @param session session
     * @param model   model halaman
     * @param ra      flash attribute untuk toast
     * @return redirect ke profil, atau halaman yang sama jika ada error
     */
    @PostMapping
    public String simpanProfil(@Valid @ModelAttribute("profilEditForm") ProfilEditForm form, BindingResult hasil,
                               Authentication auth, HttpSession session, Model model, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            return tampilkan(auth.getName(), session, model);
        }
        penggunaService.ubahProfil(auth.getName(), form);
        ra.addFlashAttribute("pesanSukses", "Profil berhasil diperbarui.");
        return KE_PROFIL;
    }

    /**
     * Mengganti kata sandi.
     *
     * @param form    isian ganti kata sandi
     * @param hasil   hasil validasi
     * @param auth    pengguna yang login
     * @param session session
     * @param model   model halaman
     * @param ra      flash attribute untuk toast
     * @return redirect ke profil, atau halaman yang sama jika ada error
     */
    @PostMapping("/sandi")
    public String gantiSandi(@Valid @ModelAttribute("gantiSandiForm") GantiSandiForm form, BindingResult hasil,
                             Authentication auth, HttpSession session, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                penggunaService.gantiSandi(auth.getName(), form);
                ra.addFlashAttribute("pesanSukses", "Kata sandi berhasil diganti.");
                return KE_PROFIL;
            } catch (ProfilGagalException e) {
                hasil.rejectValue(e.getField(), "profil", e.getMessage());
            }
        }
        return tampilkan(auth.getName(), session, model);
    }

    /**
     * Langkah 1 ganti email: cek kata sandi lalu kirim OTP ke email baru.
     *
     * @param form    isian email baru
     * @param hasil   hasil validasi
     * @param auth    pengguna yang login
     * @param session session tempat email baru disimpan sementara
     * @param model   model halaman
     * @param ra      flash attribute untuk toast
     * @return redirect ke profil (form OTP tampil), atau halaman yang sama jika ada error
     */
    @PostMapping("/email")
    public String mintaGantiEmail(@Valid @ModelAttribute("gantiEmailForm") GantiEmailForm form, BindingResult hasil,
                                  Authentication auth, HttpSession session, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                String emailBaru = penggunaService.mintaGantiEmail(auth.getName(), form);
                session.setAttribute(SESSION_EMAIL_BARU, emailBaru);
                ra.addFlashAttribute("pesanSukses", "Kode OTP dikirim ke " + emailBaru + ".");
                return KE_PROFIL;
            } catch (ProfilGagalException e) {
                hasil.rejectValue(e.getField(), "profil", e.getMessage());
            }
        }
        return tampilkan(auth.getName(), session, model);
    }

    /**
     * Langkah 2 ganti email: cek kode OTP, simpan email baru, lalu perbarui sesi login.
     *
     * @param kode     kode 6 digit
     * @param auth     pengguna yang login
     * @param session  session berisi email baru
     * @param request  request saat ini
     * @param response response saat ini
     * @param ra       flash attribute untuk pesan
     * @return redirect ke profil
     */
    @PostMapping("/email/verifikasi")
    public String verifikasiEmail(@RequestParam(defaultValue = "") String kode, Authentication auth,
                                  HttpSession session, HttpServletRequest request, HttpServletResponse response,
                                  RedirectAttributes ra) {
        String emailBaru = (String) session.getAttribute(SESSION_EMAIL_BARU);
        if (emailBaru == null) {
            return KE_PROFIL;
        }
        try {
            penggunaService.verifikasiGantiEmail(auth.getName(), emailBaru, kode.trim());
        } catch (ProfilGagalException e) {
            ra.addFlashAttribute("errorOtp", e.getMessage());
            return KE_PROFIL;
        }
        session.removeAttribute(SESSION_EMAIL_BARU);
        perbaruiSesiLogin(emailBaru, request, response);
        ra.addFlashAttribute("pesanSukses", "Email berhasil diganti. Gunakan " + emailBaru + " untuk masuk.");
        return KE_PROFIL;
    }

    /**
     * Membatalkan ganti email yang menunggu OTP.
     *
     * @param session session berisi email baru
     * @return redirect ke profil
     */
    @PostMapping("/email/batal")
    public String batalGantiEmail(HttpSession session) {
        session.removeAttribute(SESSION_EMAIL_BARU);
        return KE_PROFIL;
    }

    /** Mengganti principal di sesi dengan email baru, agar halaman berikutnya memakai akun yang benar. */
    private void perbaruiSesiLogin(String emailBaru, HttpServletRequest request, HttpServletResponse response) {
        UserDetails akun = userDetailsService.loadUserByUsername(emailBaru);
        SecurityContext konteks = SecurityContextHolder.createEmptyContext();
        konteks.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(akun, null, akun.getAuthorities()));
        SecurityContextHolder.setContext(konteks);
        securityContextRepository.saveContext(konteks, request, response);
    }

    /** Mengisi model halaman; form yang sedang berisi error tidak ditimpa. */
    private String tampilkan(String email, HttpSession session, Model model) {
        if (!model.containsAttribute("profilEditForm")) {
            model.addAttribute("profilEditForm", ProfilEditForm.dari(penggunaService.cariOrangTua(email)));
        }
        if (!model.containsAttribute("gantiSandiForm")) {
            model.addAttribute("gantiSandiForm", new GantiSandiForm());
        }
        if (!model.containsAttribute("gantiEmailForm")) {
            model.addAttribute("gantiEmailForm", new GantiEmailForm());
        }
        model.addAttribute("emailSaatIni", email);
        model.addAttribute("emailBaruTertunda", session.getAttribute(SESSION_EMAIL_BARU));
        model.addAttribute("daftarStatus", StatusPengguna.values());
        model.addAttribute("activePage", "profil");
        model.addAttribute("judulHalaman", "Profil Saya");
        return "app/profil";
    }
}
