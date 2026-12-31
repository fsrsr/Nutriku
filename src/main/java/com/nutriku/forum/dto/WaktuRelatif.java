package com.nutriku.forum.dto;

import com.nutriku.common.util.FormatUtil;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Mengubah waktu menjadi teks relatif seperti "5 menit lalu" atau "2 hari lalu".
 */
public final class WaktuRelatif {

    private static final int HARI_SEMINGGU = 7;
    private static final int BATAS_HARI = 30;

    private WaktuRelatif() {
    }

    /**
     * @param waktu    waktu kejadian
     * @param sekarang waktu saat ini
     * @return teks relatif, atau tanggal biasa jika sudah 30 hari atau lebih
     */
    public static String teks(LocalDateTime waktu, LocalDateTime sekarang) {
        Duration selisih = Duration.between(waktu, sekarang);
        if (selisih.toMinutes() < 1) {
            return "Baru saja";
        }
        if (selisih.toHours() < 1) {
            return selisih.toMinutes() + " menit lalu";
        }
        if (selisih.toDays() < 1) {
            return selisih.toHours() + " jam lalu";
        }
        long hari = selisih.toDays();
        if (hari < HARI_SEMINGGU) {
            return hari + " hari lalu";
        }
        if (hari < BATAS_HARI) {
            return hari / HARI_SEMINGGU + " minggu lalu";
        }
        return new FormatUtil().tanggal(waktu.toLocalDate());
    }
}
