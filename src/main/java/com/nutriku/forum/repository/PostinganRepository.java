package com.nutriku.forum.repository;

import com.nutriku.forum.entity.KategoriForum;
import com.nutriku.forum.entity.Postingan;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Akses data postingan forum. Penulis diambil sekaligus agar daftar tidak memicu query per kartu.
 */
public interface PostinganRepository extends JpaRepository<Postingan, Long> {

    /**
     * @param judul potongan judul, string kosong berarti semua
     * @return postingan terbaru di depan
     */
    @EntityGraph(attributePaths = "penulis")
    List<Postingan> findByJudulContainingIgnoreCaseOrderByIdDesc(String judul);

    /**
     * @param kategori kategori topik
     * @param judul    potongan judul, string kosong berarti semua
     * @return postingan kategori tersebut, terbaru di depan
     */
    @EntityGraph(attributePaths = "penulis")
    List<Postingan> findByKategoriAndJudulContainingIgnoreCaseOrderByIdDesc(KategoriForum kategori, String judul);
}
