package com.nutriku.auth.service;

import com.nutriku.auth.dto.GantiEmailForm;
import com.nutriku.auth.dto.GantiSandiForm;
import com.nutriku.auth.dto.ProfilEditForm;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.OtpVerifikasi;
import com.nutriku.auth.entity.User;
import com.nutriku.auth.repository.OtpVerifikasiRepository;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Layanan data pengguna yang sedang login: baca data, ubah profil, ganti kata sandi, dan ganti email.
 */
@Service
@Transactional(readOnly = true)
public class PenggunaService {

    private final UserRepository userRepository;
    private final OtpVerifikasiRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final PengirimOtp pengirimOtp;
    private final Clock clock;
    private final SecureRandom acak = new SecureRandom();

    /**
     * @param userRepository  repository pengguna
     * @param otpRepository   repository OTP (dipakai untuk ganti email)
     * @param passwordEncoder encoder BCrypt
     * @param pengirimOtp     pengirim kode OTP
     * @param clock           jam aplikasi (Asia/Jakarta)
     */
    public PenggunaService(UserRepository userRepository, OtpVerifikasiRepository otpRepository,
                           PasswordEncoder passwordEncoder, PengirimOtp pengirimOtp, Clock clock) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.pengirimOtp = pengirimOtp;
        this.clock = clock;
    }

    /**
     * @param email email login (nama principal Spring Security)
     * @return pengguna dengan email tersebut
     * @throws DataTidakDitemukanException jika tidak ada
     */
    public User cariDenganEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new DataTidakDitemukanException("Pengguna tidak ditemukan."));
    }

    /**
     * @param email email login
     * @return URL halaman pertama setelah login
     */
    public String halamanAwal(String email) {
        return userRepository.findByEmail(email).map(User::getHalamanAwal).orElse("/");
    }

    /**
     * @param email email login
     * @return orang tua yang sedang login
     * @throws AksesDitolakException jika akun bukan orang tua
     */
    public OrangTua cariOrangTua(String email) {
        if (cariDenganEmail(email) instanceof OrangTua orangTua) {
            return orangTua;
        }
        throw new AksesDitolakException("Halaman profil hanya untuk orang tua.");
    }

    /**
     * Menyimpan perubahan data diri orang tua.
     *
     * @param email email login
     * @param form  isian data diri
     */
    @Transactional
    public void ubahProfil(String email, ProfilEditForm form) {
        cariOrangTua(email).perbaruiProfil(form.getNama(), form.getNoHp().trim(), form.getStatusPengguna(),
                form.getAlamat().trim(), form.getBeratBadanIbu());
    }

    /**
     * Mengganti kata sandi setelah kata sandi saat ini dicek.
     *
     * @param email email login
     * @param form  isian ganti kata sandi
     * @throws ProfilGagalException jika ulangan tidak sama atau kata sandi saat ini salah
     */
    @Transactional
    public void gantiSandi(String email, GantiSandiForm form) {
        if (!form.getSandiBaru().equals(form.getUlangiSandiBaru())) {
            throw new ProfilGagalException("ulangiSandiBaru", "Ulangan kata sandi baru tidak sama.");
        }
        try {
            cariOrangTua(email).gantiPassword(form.getSandiSaatIni(), form.getSandiBaru(), passwordEncoder);
        } catch (IllegalArgumentException e) {
            throw new ProfilGagalException("sandiSaatIni", e.getMessage());
        }
    }

    /**
     * Langkah 1 ganti email: cek kata sandi dan email baru, lalu kirim kode OTP ke email baru.
     *
     * @param email email login saat ini
     * @param form  isian email baru dan kata sandi
     * @return email baru dalam huruf kecil, disimpan controller di session sampai OTP benar
     * @throws ProfilGagalException jika kata sandi salah, email sama, atau email sudah dipakai
     */
    @Transactional
    public String mintaGantiEmail(String email, GantiEmailForm form) {
        OrangTua orangTua = cariOrangTua(email);
        if (!passwordEncoder.matches(form.getSandiSaatIni(), orangTua.getPasswordHash())) {
            throw new ProfilGagalException("sandiSaatIni", "Kata sandi salah.");
        }
        String emailBaru = form.getEmailBaru().trim().toLowerCase(Locale.ROOT);
        if (emailBaru.equals(orangTua.getEmail())) {
            throw new ProfilGagalException("emailBaru", "Email baru sama dengan email saat ini.");
        }
        pastikanEmailBelumDipakai(emailBaru);
        // shortcut: tanpa jeda kirim ulang seperti registrasi, karena setiap permintaan wajib kata sandi
        String kode = String.format("%06d", acak.nextInt(1_000_000));
        otpRepository.deleteByEmail(emailBaru);
        otpRepository.save(new OtpVerifikasi(emailBaru, passwordEncoder.encode(kode),
                LocalDateTime.now(clock).plus(RegistrasiService.MASA_BERLAKU_OTP)));
        pengirimOtp.kirim(emailBaru, kode);
        return emailBaru;
    }

    /**
     * Langkah 2 ganti email: cek kode OTP, lalu simpan email baru.
     * Percobaan yang salah tetap tersimpan walaupun method melempar exception.
     *
     * @param email     email login saat ini
     * @param emailBaru email baru dari session
     * @param kode      kode 6 digit yang diketik pengguna
     * @throws ProfilGagalException jika kode salah, kedaluwarsa, terkunci, atau email sudah dipakai
     */
    @Transactional(noRollbackFor = ProfilGagalException.class)
    public void verifikasiGantiEmail(String email, String emailBaru, String kode) {
        OrangTua orangTua = cariOrangTua(email);
        OtpVerifikasi otp = otpRepository.findFirstByEmailOrderByIdDesc(emailBaru)
                .filter(o -> !o.isTerpakai())
                .orElseThrow(() -> new ProfilGagalException("kode", "Kode OTP belum dikirim. Silakan minta kode lagi."));
        otp.periksa(kode, LocalDateTime.now(clock), passwordEncoder).ifPresent(pesan -> {
            throw new ProfilGagalException("kode", pesan);
        });
        pastikanEmailBelumDipakai(emailBaru);
        orangTua.setEmail(emailBaru);
    }

    private void pastikanEmailBelumDipakai(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ProfilGagalException("emailBaru", "Email sudah dipakai akun lain.");
        }
    }
}
