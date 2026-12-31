package com.nutriku.edukasi.repository;

import com.nutriku.edukasi.entity.Modul;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Akses data modul edukasi. Materi dan quiz ikut tersimpan lewat cascade dari modul.
 */
public interface ModulRepository extends JpaRepository<Modul, Long> {

    /**
     * @return semua modul urut id (modul pertama dibuat tampil di depan)
     */
    List<Modul> findAllByOrderByIdAsc();
}
