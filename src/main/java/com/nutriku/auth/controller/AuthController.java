package com.nutriku.auth.controller;

import com.nutriku.auth.dto.AkunForm;
import com.nutriku.auth.dto.DataRegistrasi;
import com.nutriku.auth.dto.ProfilForm;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.Role;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.service.RegistrasiGagalException;
import com.nutriku.auth.service.RegistrasiService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Halaman login dan registrasi orang tua 3 langkah (akun, profil, OTP).
 * Proses POST /login ditangani Spring Security (lihat SecurityConfig).
 */
@Controller
public class AuthController {

    /** Nama atribut session untuk data registrasi sementara. */
    static final String SESSION_REGISTRASI = "dataRegistrasi";

    private final RegistrasiService registrasiService;
    private final Environment environment;

    /**
     * @param registrasiService layanan registrasi
     * @param environment       environment Spring untuk cek profil dev
     */
    public AuthController(RegistrasiService registrasiService, Environment environment) {
        this.registrasiService = registrasiService;
        this.environment = environment;
    }

    /**
     * Halaman login.
     *
     * @param peran peran yang dipilih ("admin" atau "ORANG_TUA"), default orang tua
     * @param error kode error dari Spring Security: kosong, "peran", atau "nonaktif"
     * @param model model halaman
     * @return template auth/login
     */
    @GetMapping("/login")
    public String login(@RequestParam(required = false) String peran,
                        @RequestParam(required = false) String error,
                        Model model) {
        Role dipilih = Role.dariTeks(peran);
        model.addAttribute("peranDipilih", dipilih != null ? dipilih : Role.ORANG_TUA);
        if (error != null) {
            model.addAttribute("pesanError", pesanErrorLogin(error, dipilih));
        }
        model.addAttribute("tampilDemo", environment.acceptsProfiles(Profiles.of("dev")));
        return "auth/login";
    }

    /**
     * Registrasi langkah 1: form akun.
     *
     * @param model   model halaman
     * @param session session untuk mengisi ulang nama dan email
     * @return template auth/register
     */
    @GetMapping("/register")
    public String formAkun(Model model, HttpSession session) {
        AkunForm form = new AkunForm();
        DataRegistrasi data = ambilData(session);
        if (data != null) {
            form.setNama(data.getNama());
            form.setEmail(data.getEmail());
        }
        model.addAttribute("akunForm", form);
        return tampilLangkah(model, 1);
    }

    /**
     * Menyimpan langkah 1 ke session lalu lanjut ke profil.
     *
     * @param form    isian akun
     * @param hasil   hasil validasi
     * @param model   model halaman
     * @param session session tempat data disimpan
     * @return redirect ke langkah 2, atau form yang sama jika ada error
     */
    @PostMapping("/register")
    public String simpanAkun(@Valid @ModelAttribute("akunForm") AkunForm form, BindingResult hasil,
                             Model model, HttpSession session) {
        if (!hasil.hasErrors()) {
            try {
                session.setAttribute(SESSION_REGISTRASI, registrasiService.simpanLangkah1(form));
                return "redirect:/register/profil";
            } catch (RegistrasiGagalException e) {
                hasil.rejectValue(e.getField(), "registrasi", e.getMessage());
            }
        }
        return tampilLangkah(model, 1);
    }

    /**
     * Registrasi langkah 2: form profil.
     *
     * @param model   model halaman
     * @param session session berisi data langkah 1
     * @return template auth/register, atau kembali ke langkah 1 jika belum diisi
     */
    @GetMapping("/register/profil")
    public String formProfil(Model model, HttpSession session) {
        DataRegistrasi data = ambilData(session);
        if (data == null) {
            return "redirect:/register";
        }
        ProfilForm form = new ProfilForm();
        if (data.isProfilLengkap()) {
            form.setStatusPengguna(data.getStatusPengguna());
            form.setNoHp(data.getNoHp());
            form.setAlamat(data.getAlamat());
        }
        model.addAttribute("profilForm", form);
        return tampilLangkah(model, 2);
    }

    /**
     * Menyimpan profil, mengirim kode OTP, lalu lanjut ke langkah 3.
     *
     * @param form    isian profil
     * @param hasil   hasil validasi
     * @param model   model halaman
     * @param session session berisi data registrasi
     * @return redirect ke langkah 3, atau form yang sama jika ada error
     */
    @PostMapping("/register/profil")
    public String simpanProfil(@Valid @ModelAttribute("profilForm") ProfilForm form, BindingResult hasil,
                               Model model, HttpSession session) {
        DataRegistrasi data = ambilData(session);
        if (data == null) {
            return "redirect:/register";
        }
        if (hasil.hasErrors()) {
            return tampilLangkah(model, 2);
        }
        registrasiService.simpanLangkah2(data, form);
        if (registrasiService.sisaDetikKirimUlang(data) == 0) {
            registrasiService.kirimOtp(data);
        }
        session.setAttribute(SESSION_REGISTRASI, data);
        return "redirect:/register/otp";
    }

    /**
     * Registrasi langkah 3: form OTP.
     *
     * @param model   model halaman
     * @param session session berisi data registrasi
     * @return template auth/register, atau langkah sebelumnya jika belum lengkap
     */
    @GetMapping("/register/otp")
    public String formOtp(Model model, HttpSession session) {
        DataRegistrasi data = ambilData(session);
        if (data == null) {
            return "redirect:/register";
        }
        if (!data.isProfilLengkap()) {
            return "redirect:/register/profil";
        }
        model.addAttribute("emailTujuan", data.getEmail());
        model.addAttribute("sisaDetik", registrasiService.sisaDetikKirimUlang(data));
        return tampilLangkah(model, 3);
    }

    /**
     * Memeriksa kode OTP. Jika benar, akun dibuat dan data session dihapus.
     *
     * @param kode     kode 6 digit
     * @param session  session berisi data registrasi
     * @param redirect flash attribute untuk pesan
     * @return redirect ke halaman berhasil, atau kembali ke form OTP dengan pesan error
     */
    @PostMapping("/register/otp")
    public String verifikasiOtp(@RequestParam(defaultValue = "") String kode, HttpSession session,
                                RedirectAttributes redirect) {
        DataRegistrasi data = ambilData(session);
        if (data == null) {
            return "redirect:/register";
        }
        try {
            OrangTua baru = registrasiService.verifikasiOtp(data, kode.trim());
            session.removeAttribute(SESSION_REGISTRASI);
            redirect.addFlashAttribute("namaTerdaftar", baru.getNama());
            redirect.addFlashAttribute("emailTerdaftar", baru.getEmail());
            return "redirect:/register/berhasil";
        } catch (RegistrasiGagalException e) {
            redirect.addFlashAttribute("errorOtp", e.getMessage());
            return "redirect:/register/otp";
        }
    }

    /**
     * Mengirim ulang kode OTP (boleh setelah 45 detik).
     *
     * @param session  session berisi data registrasi
     * @param redirect flash attribute untuk toast
     * @return redirect ke form OTP
     */
    @PostMapping("/register/otp/kirim-ulang")
    public String kirimUlangOtp(HttpSession session, RedirectAttributes redirect) {
        DataRegistrasi data = ambilData(session);
        if (data == null || !data.isProfilLengkap()) {
            return "redirect:/register";
        }
        try {
            registrasiService.kirimOtp(data);
            session.setAttribute(SESSION_REGISTRASI, data);
            redirect.addFlashAttribute("pesanSukses", "Kode OTP baru telah dikirim.");
        } catch (RegistrasiGagalException e) {
            redirect.addFlashAttribute("pesanGagal", e.getMessage());
        }
        return "redirect:/register/otp";
    }

    /**
     * Halaman registrasi berhasil. Hanya tampil tepat setelah verifikasi OTP.
     *
     * @param model model halaman (berisi flash namaTerdaftar)
     * @return template auth/register langkah selesai, atau redirect ke login
     */
    @GetMapping("/register/berhasil")
    public String berhasil(Model model) {
        if (!model.containsAttribute("namaTerdaftar")) {
            return "redirect:/login";
        }
        return tampilLangkah(model, 4);
    }

    private String tampilLangkah(Model model, int langkah) {
        model.addAttribute("langkah", langkah);
        model.addAttribute("daftarStatus", StatusPengguna.values());
        model.addAttribute("detikKirimUlang", RegistrasiService.DETIK_KIRIM_ULANG);
        return "auth/register";
    }

    private DataRegistrasi ambilData(HttpSession session) {
        return (DataRegistrasi) session.getAttribute(SESSION_REGISTRASI);
    }

    private String pesanErrorLogin(String error, Role dipilih) {
        return switch (error) {
            case "peran" -> "Akun ini bukan akun " + (dipilih != null ? dipilih.getLabel() : "dengan peran tersebut")
                    + ". Pilih peran yang sesuai lalu coba lagi.";
            case "nonaktif" -> "Akun Anda dinonaktifkan. Hubungi kader posyandu.";
            default -> "Email atau kata sandi salah.";
        };
    }
}
