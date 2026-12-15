package com.nutriku.edukasi;

import com.nutriku.edukasi.entity.Materi;
import com.nutriku.edukasi.entity.MateriTeks;
import com.nutriku.edukasi.entity.MateriVideo;
import com.nutriku.edukasi.entity.Modul;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test turunan {@link Materi}: link embed YouTube, pemecahan poin, dan urutan materi di modul.
 */
class MateriTest {

    private static final String EMBED = "https://www.youtube.com/embed/dQw4w9WgXcQ";

    @Test
    void getEmbedUrlDariTigaFormatLink() {
        assertEquals(EMBED, new MateriVideo("V", 1, "https://www.youtube.com/watch?v=dQw4w9WgXcQ").getEmbedUrl());
        assertEquals(EMBED, new MateriVideo("V", 1, "https://youtu.be/dQw4w9WgXcQ?si=abc").getEmbedUrl());
        assertEquals(EMBED, new MateriVideo("V", 1, "https://www.youtube.com/shorts/dQw4w9WgXcQ").getEmbedUrl());
        assertEquals(EMBED, new MateriVideo("V", 1, "https://www.youtube.com/watch?t=30&v=dQw4w9WgXcQ").getEmbedUrl());
    }

    @Test
    void linkBukanYoutubeDitolak() {
        assertFalse(MateriVideo.isUrlValid("https://google.com"));
        assertFalse(MateriVideo.isUrlValid(""));
        assertThrows(IllegalArgumentException.class, () -> new MateriVideo("V", 1, "https://vimeo.com/123"));
    }

    @Test
    void getPoinMemecahPerBarisDanMembuangBarisKosong() {
        MateriTeks teks = new MateriTeks("Poin Penting", 1, "Poin satu\r\n\n  Poin dua  \nPoin tiga\n");
        assertEquals(List.of("Poin satu", "Poin dua", "Poin tiga"), teks.getPoin());
    }

    @Test
    void tampilkanBerbedaUntukSetiapJenisMateri() {
        Materi video = new MateriVideo("V", 1, "https://youtu.be/dQw4w9WgXcQ");
        Materi teks = new MateriTeks("T", 2, "Isi");
        assertEquals("materiVideo", video.tampilkan());
        assertEquals("materiTeks", teks.tampilkan());
        assertEquals("Video", video.getTipe());
        assertEquals("Teks", teks.getTipe());
    }

    @Test
    void materiDiModulSelaluUrutDanUrutanTidakBolehDobel() {
        Modul modul = new Modul("Modul", "Uji", "Ringkasan", 4);
        modul.tambahMateri(new MateriTeks("Kedua", 2, "Isi"));
        modul.tambahMateri(new MateriVideo("Pertama", 1, "https://youtu.be/dQw4w9WgXcQ"));
        assertEquals("Pertama", modul.getMateriList().get(0).getJudul());
        assertThrows(IllegalArgumentException.class, () -> modul.tambahMateri(new MateriTeks("Dobel", 2, "Isi")));
    }

    @Test
    void perbaruiMateriTanpaVideoHanyaMembuatPoin() {
        Modul modul = new Modul("Modul", "Uji", "Ringkasan", 4);
        modul.perbaruiMateri("https://youtu.be/dQw4w9WgXcQ", "Satu\nDua");
        assertEquals(2, modul.getJumlahMateri());
        modul.perbaruiMateri("", "Satu");
        assertEquals(1, modul.getJumlahMateri());
        assertTrue(modul.getVideo().isEmpty());
        assertEquals(List.of("Satu"), modul.getTeks().orElseThrow().getPoin());
    }

    @Test
    void cocokDenganMencariJudulDanKategori() {
        Modul modul = new Modul("MPASI yang Bergizi", "MPASI", "Ringkasan", 5);
        assertTrue(modul.cocokDengan("bergizi"));
        assertTrue(modul.cocokDengan("mpasi"));
        assertTrue(modul.cocokDengan(""));
        assertFalse(modul.cocokDengan("stunting"));
    }
}
