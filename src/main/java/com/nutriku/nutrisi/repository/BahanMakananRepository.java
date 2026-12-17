package com.nutriku.nutrisi.repository;

import com.nutriku.nutrisi.entity.BahanMakanan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Akses data bahan makanan.
 */
public interface BahanMakananRepository extends JpaRepository<BahanMakanan, Long> {

    /**
     * @param nama nama bahan, tanpa membedakan huruf besar/kecil
     * @return bahan dengan nama tersebut
     */
    Optional<BahanMakanan> findByNamaIgnoreCase(String nama);

    /**
     * @return semua bahan urut nama
     */
    List<BahanMakanan> findAllByOrderByNamaAsc();
}
