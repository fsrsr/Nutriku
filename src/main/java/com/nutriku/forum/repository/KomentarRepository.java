package com.nutriku.forum.repository;

import com.nutriku.forum.entity.Komentar;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Akses data komentar forum.
 */
public interface KomentarRepository extends JpaRepository<Komentar, Long> {

    /**
     * @param postinganId id postingan
     * @return komentar postingan tersebut beserta penulisnya, terlama di depan
     */
    @EntityGraph(attributePaths = "penulis")
    List<Komentar> findByPostinganIdOrderByIdAsc(Long postinganId);
}
