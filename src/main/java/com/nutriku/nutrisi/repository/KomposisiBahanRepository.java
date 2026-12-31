package com.nutriku.nutrisi.repository;

import com.nutriku.nutrisi.entity.KomposisiBahan;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Akses data komposisi bahan.
 */
public interface KomposisiBahanRepository extends JpaRepository<KomposisiBahan, Long> {

    /**
     * @param bahanId id bahan makanan
     * @return true jika bahan dipakai oleh minimal satu preset makanan
     */
    boolean existsByBahanId(Long bahanId);
}
