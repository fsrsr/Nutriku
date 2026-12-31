package com.nutriku.admin.repository;

import com.nutriku.pengukuran.entity.Pengukuran;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * Query baca untuk dashboard kader.
 */
public interface DashboardRepository extends Repository<Pengukuran, Long> {

    /** @return jumlah akun orang tua */
    @Query("SELECT COUNT(o) FROM OrangTua o")
    long hitungOrangTua();

    /** @return jumlah anak terdaftar */
    @Query("SELECT COUNT(a) FROM Anak a")
    long hitungAnak();

    /**
     * @param halaman batas jumlah baris
     * @return pengukuran terbaru beserta anak, orang tua, dan penilaian
     */
    @Query("""
            SELECT p FROM Pengukuran p
              JOIN FETCH p.anak a
              JOIN FETCH a.orangTua
              LEFT JOIN FETCH p.penilaian
            ORDER BY p.tanggalUkur DESC, p.id DESC
            """)
    List<Pengukuran> pengukuranTerbaru(Pageable halaman);
}
