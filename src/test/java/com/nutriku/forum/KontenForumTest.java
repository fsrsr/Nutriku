package com.nutriku.forum;

import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.forum.dto.WaktuRelatif;
import com.nutriku.forum.entity.KategoriForum;
import com.nutriku.forum.entity.Komentar;
import com.nutriku.forum.entity.KontenForum;
import com.nutriku.forum.entity.Postingan;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test domain forum: suka, ringkasan, hak hapus, komentar, dan waktu relatif.
 */
class KontenForumTest {

    private final OrangTua siti = new OrangTua("Siti Rahma", "siti@nutriku.id", "x", "0812",
            StatusPengguna.KEDUANYA, "RW 05", "05");
    private final OrangTua dewi = new OrangTua("Ibu Dewi", "dewi@nutriku.id", "x", "0813",
            StatusPengguna.ORANG_TUA_BALITA, "RW 07", "07");
    private final Admin kader = new Admin("Kader", "kader@nutriku.id", "x", "0814", "Margasari");

    private Postingan postingan(String isi) {
        return new Postingan(siti, "Judul", KategoriForum.MPASI, isi);
    }

    @Test
    void sukaiOlehBerupaToggleDanTidakDobel() {
        Postingan p = postingan("isi");
        p.sukaiOleh(dewi);
        p.sukaiOleh(siti);
        assertEquals(2, p.getJumlahSuka());
        assertTrue(p.isDisukaiOleh(dewi));

        p.sukaiOleh(dewi);
        assertEquals(1, p.getJumlahSuka());
        assertFalse(p.isDisukaiOleh(dewi));
        assertTrue(p.isDisukaiOleh(siti));
    }

    @Test
    void ringkasanPostinganDanKomentarBerbedaPanjang() {
        String panjang = "a".repeat(200);
        KontenForum p = postingan(panjang);
        KontenForum k = new Komentar(dewi, panjang);
        assertEquals("a".repeat(140) + "...", p.getRingkasan());
        assertEquals("a".repeat(60) + "...", k.getRingkasan());
    }

    @Test
    void ringkasanPendekTidakDipotongDanBarisDigabung() {
        assertEquals("baris satu baris dua", postingan("baris satu\n\nbaris dua").getRingkasan());
    }

    @Test
    void hanyaPenulisDanAdminBolehMenghapus() {
        Postingan p = postingan("isi");
        assertTrue(p.bolehDihapusOleh(siti));
        assertTrue(p.bolehDihapusOleh(kader));
        assertFalse(p.bolehDihapusOleh(dewi));
        assertFalse(p.bolehDihapusOleh(null));
    }

    @Test
    void tambahKomentarMemasangPostinganInduk() {
        Postingan p = postingan("isi");
        Komentar k = new Komentar(dewi, "komentar");
        p.tambahKomentar(k);
        assertEquals(1, p.getJumlahKomentar());
        assertEquals(p, k.getPostingan());
    }

    @Test
    void kategoriDariTeks() {
        assertEquals(KategoriForum.RESEP, KategoriForum.dariTeks("resep"));
        assertNull(KategoriForum.dariTeks(""));
        assertNull(KategoriForum.dariTeks("lain"));
    }

    @Test
    void waktuRelatif() {
        LocalDateTime sekarang = LocalDateTime.of(2026, 12, 25, 12, 0);
        assertEquals("Baru saja", WaktuRelatif.teks(sekarang.minusSeconds(30), sekarang));
        assertEquals("5 menit lalu", WaktuRelatif.teks(sekarang.minusMinutes(5), sekarang));
        assertEquals("3 jam lalu", WaktuRelatif.teks(sekarang.minusHours(3), sekarang));
        assertEquals("2 hari lalu", WaktuRelatif.teks(sekarang.minusDays(2), sekarang));
        assertEquals("1 minggu lalu", WaktuRelatif.teks(sekarang.minusDays(8), sekarang));
        assertEquals("25 Okt 2026", WaktuRelatif.teks(sekarang.minusDays(61), sekarang));
    }
}
