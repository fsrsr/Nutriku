package com.nutriku.jadwal.repository;

import com.nutriku.jadwal.entity.Jadwal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository JPA untuk hierarki {@link Jadwal} ({@code JadwalPosyandu} dan {@code JadwalImunisasi}).
 */
public interface JadwalRepository extends JpaRepository<Jadwal, Long> {

    /**
     * Mengambil semua jadwal anak milik satu orang tua, beserta data anaknya agar tidak terjadi query N+1.
     *
     * @param orangTuaId id orang tua
     * @return daftar jadwal berurutan tanggal dan jam
     */
    @Query("select j from Jadwal j join fetch j.anak a "
            + "where a.orangTua.id = :orangTuaId order by j.tanggal asc, j.jam asc")
    List<Jadwal> findByOrangTuaIdOrderByWaktuAsc(@Param("orangTuaId") Long orangTuaId);

    /**
     * Mengambil satu jadwal lengkap dengan anak dan orang tuanya untuk pemeriksaan kepemilikan.
     *
     * @param id id jadwal
     * @return jadwal jika ditemukan
     */
    @Query("select j from Jadwal j join fetch j.anak a join fetch a.orangTua where j.id = :id")
    Optional<Jadwal> findDetailById(@Param("id") Long id);
}
