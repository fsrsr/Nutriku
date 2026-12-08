package com.nutriku.common.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Format tanggal dan angka gaya Indonesia untuk tampilan.
 * Terdaftar sebagai bean "formatUtil" sehingga bisa dipakai di Thymeleaf:
 * {@code ${@formatUtil.tanggal(anak.tanggalLahir)}}.
 */
@Component("formatUtil")
public class FormatUtil {

    /** Locale Indonesia. */
    public static final Locale LOCALE_ID = Locale.of("id", "ID");

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter FORMAT_TANGGAL_PANJANG = DateTimeFormatter.ofPattern("dd MMMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter FORMAT_TANGGAL_WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy, HH.mm", LOCALE_ID);
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH.mm", LOCALE_ID);

    /**
     * Memformat tanggal menjadi "15 Jan 2024".
     *
     * @param tanggal tanggal, boleh null
     * @return teks tanggal, atau "-" jika null
     */
    public String tanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(FORMAT_TANGGAL);
    }

    /**
     * Memformat tanggal menjadi "15 Januari 2024".
     *
     * @param tanggal tanggal, boleh null
     * @return teks tanggal panjang, atau "-" jika null
     */
    public String tanggalPanjang(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(FORMAT_TANGGAL_PANJANG);
    }

    /**
     * Memformat tanggal dan jam menjadi "15 Jan 2024, 08.30".
     *
     * @param waktu tanggal dan jam, boleh null
     * @return teks tanggal dan jam, atau "-" jika null
     */
    public String tanggalWaktu(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(FORMAT_TANGGAL_WAKTU);
    }

    /**
     * Memformat jam menjadi "08.30".
     *
     * @param waktu tanggal dan jam, boleh null
     * @return teks jam, atau "-" jika null
     */
    public String jam(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(FORMAT_JAM);
    }

    /**
     * Memformat angka desimal dengan koma, misalnya 86.5 menjadi "86,5".
     *
     * @param nilai       angka, boleh null
     * @param jumlahDesimal jumlah digit di belakang koma
     * @return teks angka, atau "-" jika null
     */
    public String angka(Double nilai, int jumlahDesimal) {
        if (nilai == null) {
            return "-";
        }
        String pola = jumlahDesimal <= 0 ? "#,##0" : "#,##0." + "0".repeat(jumlahDesimal);
        DecimalFormat df = new DecimalFormat(pola, DecimalFormatSymbols.getInstance(LOCALE_ID));
        df.setRoundingMode(RoundingMode.HALF_UP);
        return df.format(BigDecimal.valueOf(nilai));
    }

    /**
     * Memformat angka dengan satu digit desimal, misalnya 10.25 menjadi "10,3".
     *
     * @param nilai angka, boleh null
     * @return teks angka, atau "-" jika null
     */
    public String angka(Double nilai) {
        return angka(nilai, 1);
    }
}
