package com.nutriku.auth.service;

import com.nutriku.auth.dto.AkunForm;
import com.nutriku.auth.dto.DataRegistrasi;
import com.nutriku.auth.dto.ProfilForm;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.OtpVerifikasi;
import com.nutriku.auth.repository.OtpVerifikasiRepository;
import com.nutriku.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Registrasi orang tua 3 langkah: akun, profil, lalu verifikasi OTP.
 * Akun baru dibuat setelah kode OTP benar.
 */
@Service
@Transactional(noRollbackFor = RegistrasiGagalException.class)
public class RegistrasiService {

    /** Lama kode OTP berlaku. */
    public static final Duration MASA_BERLAKU_OTP = Duration.ofMinutes(5);

    /** Jeda minimal sebelum kode boleh dikirim ulang, dalam detik. */
    public static final int DETIK_KIRIM_ULANG = 45;

    private static final Pattern POLA_RW = Pattern.compile("RW\\s*\\.?\\s*0*(\\d{1,3})", Pattern.CASE_INSENSITIVE);

    private final UserRepository userRepository;
    private final OtpVerifikasiRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final PengirimOtp pengirimOtp;
    private final Clock clock;
    private final SecureRandom acak = new SecureRandom();

    /**
     * @param userRepository  repository pengguna
     * @param otpRepository   repository OTP
     * @param passwordEncoder encoder BCrypt
     * @param pengirimOtp     pengirim kode OTP
     * @param clock           jam aplikasi (Asia/Jakarta)
     */
    public RegistrasiService(UserRepository userRepository, OtpVerifikasiRepository otpRepository,
                             PasswordEncoder passwordEncoder, PengirimOtp pengirimOtp, Clock clock) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.pengirimOtp = pengirimOtp;
        this.clock = clock;
    }

    /**
     * Langkah 1: cek kata sandi dan email, lalu buat data registrasi sementara.
     *
     * @param form isian akun
     * @return data registrasi untuk disimpan di session
     * @throws RegistrasiGagalException jika konfirmasi kata sandi berbeda atau email sudah terdaftar
     */
    @Transactional(readOnly = true, noRollbackFor = RegistrasiGagalException.class)
    public DataRegistrasi simpanLangkah1(AkunForm form) {
        if (!form.getKataSandi().equals(form.getKonfirmasiKataSandi())) {
            throw new RegistrasiGagalException("konfirmasiKataSandi", "Konfirmasi kata sandi tidak cocok.");
        }
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        pastikanEmailBelumTerdaftar(email);
        return new DataRegistrasi(form.getNama().trim(), email, passwordEncoder.encode(form.getKataSandi()));
    }

    /**
     * Langkah 2: simpan profil ke data registrasi.
     *
     * @param data data registrasi dari session
     * @param form isian profil
     */
    public void simpanLangkah2(DataRegistrasi data, ProfilForm form) {
        data.isiProfil(form.getStatusPengguna(), form.getNoHp().trim(), form.getAlamat().trim());
    }

    /**
     * Membuat kode OTP 6 digit acak, menyimpan hash-nya, lalu mengirim kode ke pengguna.
     * OTP lama untuk email yang sama dihapus.
     *
     * @param data data registrasi dari session (waktu kirim ikut diperbarui)
     * @throws RegistrasiGagalException jika belum lewat {@value #DETIK_KIRIM_ULANG} detik sejak kiriman terakhir
     */
    public void kirimOtp(DataRegistrasi data) {
        long sisa = sisaDetikKirimUlang(data);
        if (sisa > 0) {
            throw new RegistrasiGagalException(null, "Tunggu " + sisa + " detik sebelum mengirim ulang kode.");
        }
        LocalDateTime sekarang = LocalDateTime.now(clock);
        String kode = String.format("%06d", acak.nextInt(1_000_000));
        otpRepository.deleteByEmail(data.getEmail());
        otpRepository.save(new OtpVerifikasi(data.getEmail(), passwordEncoder.encode(kode),
                sekarang.plus(MASA_BERLAKU_OTP)));
        data.setOtpTerkirimPada(sekarang);
        pengirimOtp.kirim(data.getEmail(), kode);
    }

    /**
     * @param data data registrasi dari session
     * @return sisa detik sampai tombol kirim ulang boleh dipakai, 0 jika sudah boleh
     */
    @Transactional(readOnly = true)
    public long sisaDetikKirimUlang(DataRegistrasi data) {
        if (data.getOtpTerkirimPada() == null) {
            return 0;
        }
        long lewat = Duration.between(data.getOtpTerkirimPada(), LocalDateTime.now(clock)).getSeconds();
        return Math.max(0, DETIK_KIRIM_ULANG - lewat);
    }

    /**
     * Langkah 3: cek kode OTP. Jika benar, akun orang tua dibuat.
     * Percobaan yang salah tetap tersimpan walaupun method melempar exception.
     *
     * @param data data registrasi dari session
     * @param kode kode 6 digit yang diketik pengguna
     * @return akun orang tua yang baru dibuat
     * @throws RegistrasiGagalException jika kode salah, kedaluwarsa, terkunci, atau email sudah dipakai
     */
    public OrangTua verifikasiOtp(DataRegistrasi data, String kode) {
        if (!data.isProfilLengkap()) {
            throw new RegistrasiGagalException(null, "Lengkapi profil terlebih dahulu.");
        }
        OtpVerifikasi otp = otpRepository.findFirstByEmailOrderByIdDesc(data.getEmail())
                .filter(o -> !o.isTerpakai())
                .orElseThrow(() -> new RegistrasiGagalException(null, "Kode OTP belum dikirim. Silakan kirim ulang kode."));
        if (otp.isTerkunci()) {
            throw new RegistrasiGagalException(null, "Kode salah 5 kali. Silakan kirim ulang kode OTP.");
        }
        if (otp.isKedaluwarsa(LocalDateTime.now(clock))) {
            throw new RegistrasiGagalException(null, "Kode OTP sudah kedaluwarsa. Silakan kirim ulang kode.");
        }
        if (!otp.cocok(kode, passwordEncoder)) {
            if (otp.isTerkunci()) {
                throw new RegistrasiGagalException(null, "Kode salah 5 kali. Silakan kirim ulang kode OTP.");
            }
            throw new RegistrasiGagalException(null,
                    "Kode OTP salah. Sisa percobaan: " + otp.getSisaPercobaan() + ".");
        }
        otp.tandaiTerpakai();
        pastikanEmailBelumTerdaftar(data.getEmail());
        OrangTua orangTua = new OrangTua(data.getNama(), data.getEmail(), data.getPasswordHash(), data.getNoHp(),
                data.getStatusPengguna(), data.getAlamat(), ambilRw(data.getAlamat()));
        return userRepository.save(orangTua);
    }

    private void pastikanEmailBelumTerdaftar(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new RegistrasiGagalException("email", "Email sudah terdaftar. Silakan masuk.");
        }
    }

    /** Mengambil nomor RW dari teks alamat, contoh "Jl. Saturnus, RW 05" menjadi "05". */
    private String ambilRw(String alamat) {
        Matcher m = POLA_RW.matcher(alamat);
        return m.find() ? String.format("%02d", Integer.parseInt(m.group(1))) : null;
    }
}
