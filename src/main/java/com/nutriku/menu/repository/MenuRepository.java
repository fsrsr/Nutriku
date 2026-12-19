package com.nutriku.menu.repository;

import com.nutriku.menu.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Akses data menu (balita dan ibu menyusui) lewat Spring Data JPA.
 */
public interface MenuRepository extends JpaRepository<Menu, Long> {

    /**
     * Mengambil semua menu beserta daftar bahan dan data bahan makanannya
     * dalam satu query, supaya detail bahan bisa dibaca di luar transaksi.
     *
     * @return semua menu urut id
     */
    @Query("select distinct m from Menu m "
            + "left join fetch m.bahanList b "
            + "left join fetch b.bahan "
            + "order by m.id")
    List<Menu> cariSemuaDenganBahan();
}