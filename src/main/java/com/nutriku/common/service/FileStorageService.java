package com.nutriku.common.service;

import com.nutriku.common.exception.BerkasTidakValidException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Menyimpan dan menghapus berkas gambar unggahan di folder upload.
 * Hanya menerima JPG, PNG, dan WEBP dengan ukuran maksimal 2 MB.
 * Path yang dikembalikan relatif terhadap folder upload dan disajikan lewat URL /uploads/**.
 */
@Service
public class FileStorageService {

    /** Ukuran maksimal berkas dalam byte (2 MB). */
    public static final long UKURAN_MAKS = 2L * 1024 * 1024;

    /** Tipe konten yang diizinkan beserta ekstensi berkasnya. */
    private static final Map<String, String> TIPE_DIIZINKAN = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    private final Path folderUpload;

    /**
     * Membuat service dengan folder upload dari konfigurasi.
     *
     * @param uploadDir lokasi folder upload (nutriku.upload-dir)
     */
    public FileStorageService(@Value("${nutriku.upload-dir:uploads}") String uploadDir) {
        this.folderUpload = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    /**
     * Memvalidasi lalu menyimpan berkas gambar ke sub-folder tertentu dengan nama acak.
     *
     * @param berkas    berkas dari form multipart
     * @param subFolder sub-folder tujuan, misalnya "menu" atau "modul"
     * @return path relatif, misalnya "menu/3f2a....jpg"
     * @throws BerkasTidakValidException jika berkas kosong, tipe tidak diizinkan, terlalu besar, atau gagal disimpan
     */
    public String simpan(MultipartFile berkas, String subFolder) {
        String ekstensi = validasi(berkas);
        String namaFolder = bersihkanNamaFolder(subFolder);
        String namaBerkas = UUID.randomUUID() + "." + ekstensi;
        Path folderTujuan = folderUpload.resolve(namaFolder).normalize();
        Path tujuan = folderTujuan.resolve(namaBerkas).normalize();
        if (!tujuan.startsWith(folderUpload)) {
            throw new BerkasTidakValidException("Lokasi penyimpanan berkas tidak valid");
        }
        try (InputStream in = berkas.getInputStream()) {
            Files.createDirectories(folderTujuan);
            Files.copy(in, tujuan, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BerkasTidakValidException("Gagal menyimpan berkas", e);
        }
        return namaFolder + "/" + namaBerkas;
    }

    /**
     * Menghapus berkas berdasarkan path relatif. Path di luar folder upload diabaikan.
     *
     * @param pathRelatif path yang sebelumnya dikembalikan {@link #simpan}
     * @return true jika berkas ada dan terhapus
     */
    public boolean hapus(String pathRelatif) {
        if (pathRelatif == null || pathRelatif.isBlank()) {
            return false;
        }
        Path target = folderUpload.resolve(pathRelatif).normalize();
        if (!target.startsWith(folderUpload)) {
            return false;
        }
        try {
            return Files.deleteIfExists(target);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * @return lokasi absolut folder upload
     */
    public Path getFolderUpload() {
        return folderUpload;
    }

    /**
     * Memeriksa berkas dan mengembalikan ekstensi yang sesuai tipenya.
     */
    private String validasi(MultipartFile berkas) {
        if (berkas == null || berkas.isEmpty()) {
            throw new BerkasTidakValidException("Berkas belum dipilih");
        }
        if (berkas.getSize() > UKURAN_MAKS) {
            throw new BerkasTidakValidException("Ukuran berkas maksimal 2 MB");
        }
        String tipe = berkas.getContentType() == null ? "" : berkas.getContentType().toLowerCase(Locale.ROOT);
        String ekstensi = TIPE_DIIZINKAN.get(tipe);
        if (ekstensi == null) {
            throw new BerkasTidakValidException("Format berkas harus JPG, PNG, atau WEBP");
        }
        String namaAsli = berkas.getOriginalFilename() == null ? "" : berkas.getOriginalFilename().toLowerCase(Locale.ROOT);
        boolean ekstensiCocok = namaAsli.endsWith(".jpg") || namaAsli.endsWith(".jpeg")
                || namaAsli.endsWith(".png") || namaAsli.endsWith(".webp");
        if (!ekstensiCocok) {
            throw new BerkasTidakValidException("Format berkas harus JPG, PNG, atau WEBP");
        }
        return ekstensi;
    }

    private String bersihkanNamaFolder(String subFolder) {
        String bersih = subFolder == null ? "" : subFolder.replaceAll("[^a-zA-Z0-9_-]", "");
        return bersih.isEmpty() ? "umum" : bersih;
    }
}
