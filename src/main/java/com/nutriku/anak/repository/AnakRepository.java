package com.nutriku.anak.repository;

import com.nutriku.anak.entity.Anak;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Akses data anak.
 */
public interface AnakRepository extends JpaRepository<Anak, Long> {

    /**
     * @param email email orang tua (huruf kecil)
     * @return anak milik orang tua tersebut beserta pengukurannya, urut id (anak pertama di depan)
     */
    @EntityGraph(attributePaths = "pengukuranList")
    List<Anak> findByOrangTuaEmailOrderByIdAsc(String email);
}
