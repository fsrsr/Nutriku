package com.nutriku.laporan.repository;

import com.nutriku.pengukuran.entity.Pengukuran;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Query baca untuk pemantauan kader: pengukuran terakhir setiap anak dalam satu query (tanpa N+1).
 * Dipakai halaman Pantau dan dashboard admin.
 */
public interface PemantauanRepository extends Repository<Pengukuran, Long> {

    /**
     * @return pengukuran terakhir tiap anak beserta anak, orang tua, dan penilaiannya
     */
    @Query("""
            SELECT p FROM Pengukuran p
              JOIN FETCH p.anak a
              JOIN FETCH a.orangTua
              LEFT JOIN FETCH p.penilaian
            WHERE p.tanggalUkur = (SELECT MAX(p2.tanggalUkur) FROM Pengukuran p2 WHERE p2.anak = a)
            """)
    List<Pengukuran> pengukuranTerakhirTiapAnak();
}
