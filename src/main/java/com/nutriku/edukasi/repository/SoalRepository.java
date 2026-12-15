package com.nutriku.edukasi.repository;

import com.nutriku.edukasi.entity.Soal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Akses data soal quiz, dipakai halaman admin dan alur quiz.
 */
public interface SoalRepository extends JpaRepository<Soal, Long> {

    /**
     * @return semua soal beserta quiz dan modulnya, urut modul lalu soal
     */
    @Query("select s from Soal s join fetch s.quiz q join fetch q.modul m order by m.id asc, s.id asc")
    List<Soal> semuaDenganModul();
}
