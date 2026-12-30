package com.nutriku.pengukuran.repository;

import com.nutriku.pengukuran.entity.Pengukuran;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Akses penyimpanan dan pencarian catatan pengukuran anak.
 */
public interface PengukuranRepository extends JpaRepository<Pengukuran, Long> {

    /**
     * Mengambil riwayat pengukuran berdasarkan anak,
     * dengan filter tanggal dan kata kunci catatan.
     *
     * @param anakId    ID anak yang dicari
     * @param tanggal   tanggal pengukuran, boleh null
     * @param kataKunci kata kunci catatan, boleh null
     * @return daftar pengukuran terbaru terlebih dahulu
     */
    @EntityGraph(attributePaths = {"anak", "penilaian"})
    @Query("""
            SELECT p
            FROM Pengukuran p
            WHERE p.anak.id = :anakId
              AND (:tanggal IS NULL OR p.tanggalUkur = :tanggal)
              AND (:kataKunci IS NULL OR LOWER(COALESCE(p.catatan, ''))
                   LIKE LOWER(CONCAT('%', :kataKunci, '%')))
            ORDER BY p.tanggalUkur DESC
            """)
    List<Pengukuran> cariRiwayat(
            @Param("anakId") Long anakId,
            @Param("tanggal") LocalDate tanggal,
            @Param("kataKunci") String kataKunci
    );

    /**
     * Memeriksa apakah anak sudah memiliki pengukuran pada tanggal tertentu.
     *
     * @param anakId ID anak
     * @param tanggalUkur tanggal pengukuran
     * @return true jika kombinasi anak dan tanggal sudah tersimpan
     */
    boolean existsByAnak_IdAndTanggalUkur(Long anakId, LocalDate tanggalUkur);
}
