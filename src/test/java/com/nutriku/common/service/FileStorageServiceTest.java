package com.nutriku.common.service;

import com.nutriku.common.exception.BerkasTidakValidException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test penyimpanan berkas unggahan.
 */
class FileStorageServiceTest {

    @TempDir
    Path folder;

    private FileStorageService service;

    @BeforeEach
    void siapkan() {
        service = new FileStorageService(folder.toString());
    }

    @Test
    void simpanGambarValid() throws Exception {
        MockMultipartFile f = new MockMultipartFile("foto", "bubur.PNG", "image/png", new byte[]{1, 2, 3});
        String path = service.simpan(f, "menu");
        assertTrue(path.startsWith("menu/") && path.endsWith(".png"));
        assertTrue(Files.exists(folder.resolve(path)));
        assertTrue(service.hapus(path));
        assertFalse(Files.exists(folder.resolve(path)));
    }

    @Test
    void tolakBerkasKosong() {
        MockMultipartFile f = new MockMultipartFile("foto", "a.jpg", "image/jpeg", new byte[0]);
        assertThrows(BerkasTidakValidException.class, () -> service.simpan(f, "menu"));
    }

    @Test
    void tolakTipeTidakDiizinkan() {
        MockMultipartFile pdf = new MockMultipartFile("foto", "a.pdf", "application/pdf", new byte[]{1});
        assertThrows(BerkasTidakValidException.class, () -> service.simpan(pdf, "menu"));
        MockMultipartFile palsu = new MockMultipartFile("foto", "skrip.html", "image/png", new byte[]{1});
        assertThrows(BerkasTidakValidException.class, () -> service.simpan(palsu, "menu"));
    }

    @Test
    void tolakBerkasLebihDari2Mb() {
        byte[] besar = new byte[(int) FileStorageService.UKURAN_MAKS + 1];
        MockMultipartFile f = new MockMultipartFile("foto", "a.jpg", "image/jpeg", besar);
        assertThrows(BerkasTidakValidException.class, () -> service.simpan(f, "menu"));
    }

    @Test
    void subFolderDibersihkanDariPathTraversal() {
        MockMultipartFile f = new MockMultipartFile("foto", "a.webp", "image/webp", new byte[]{1});
        String path = service.simpan(f, "../../rahasia");
        assertTrue(path.startsWith("rahasia/"));
        assertTrue(Files.exists(folder.resolve(path)));
    }

    @Test
    void hapusPathDiLuarFolderDiabaikan() {
        assertFalse(service.hapus("../luar.txt"));
        assertFalse(service.hapus(null));
    }
}
