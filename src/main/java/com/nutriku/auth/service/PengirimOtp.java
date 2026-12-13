package com.nutriku.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Mengirim kode OTP ke pengguna. Profil dev: kode ditulis ke log.
 * Profil lain: dikirim lewat email jika spring.mail dikonfigurasi.
 */
@Component
public class PengirimOtp {

    private static final Logger LOG = LoggerFactory.getLogger(PengirimOtp.class);

    private final Environment environment;
    private final ObjectProvider<JavaMailSender> mailSender;

    /**
     * @param environment environment Spring untuk cek profil
     * @param mailSender  pengirim email, tersedia hanya jika spring.mail diisi
     */
    public PengirimOtp(Environment environment, ObjectProvider<JavaMailSender> mailSender) {
        this.environment = environment;
        this.mailSender = mailSender;
    }

    /**
     * @param email tujuan
     * @param kode  kode OTP 6 digit (teks biasa)
     */
    public void kirim(String email, String kode) {
        if (environment.acceptsProfiles(Profiles.of("dev"))) {
            LOG.info("[OTP] email={} kode={}", email, kode);
            return;
        }
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            LOG.warn("Kode OTP untuk {} tidak terkirim: spring.mail belum dikonfigurasi.", email);
            return;
        }
        SimpleMailMessage pesan = new SimpleMailMessage();
        pesan.setTo(email);
        pesan.setSubject("Kode verifikasi Nutriku");
        pesan.setText("Kode verifikasi Nutriku Anda: " + kode + "\nKode berlaku 5 menit. Jangan bagikan kode ini kepada siapa pun.");
        try {
            sender.send(pesan);
        } catch (MailException e) {
            LOG.warn("Gagal mengirim email OTP ke {}: {}", email, e.getMessage());
        }
    }
}
