package com.nutriku.jadwal.repository;

import com.nutriku.jadwal.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository JPA untuk hierarki {@link Reminder} ({@code ReminderSekali} dan {@code ReminderBerulang}).
 */
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    /**
     * Mengambil semua pengingat aktif milik seorang orang tua beserta data anak (jika ada).
     *
     * @param pemilikId id orang tua pemilik
     * @return daftar pengingat aktif berurutan tanggal mulai dan jam
     */
    @Query("select r from Reminder r left join fetch r.anak "
            + "where r.pemilik.id = :pemilikId and r.aktif = true order by r.tanggal asc, r.jam asc")
    List<Reminder> findAktifByPemilikId(@Param("pemilikId") Long pemilikId);

    /**
     * Mengambil seluruh pengingat milik seorang orang tua (baik aktif maupun nonaktif)
     * agar pengguna dapat mengelola, mengaktifkan kembali, atau menghapusnya.
     *
     * @param pemilikId id orang tua pemilik
     * @return daftar seluruh pengingat berurutan status aktif, tanggal, dan jam
     */
    @Query("select r from Reminder r left join fetch r.anak "
            + "where r.pemilik.id = :pemilikId order by r.aktif desc, r.tanggal asc, r.jam asc")
    List<Reminder> findAllByPemilikIdOrderByWaktuAsc(@Param("pemilikId") Long pemilikId);

    /**
     * Mengambil seluruh pengingat aktif lintas pengguna beserta pemilik dan anaknya
     * untuk diperiksa oleh scheduler pemrosesan reminder jatuh tempo.
     *
     * @return daftar seluruh pengingat aktif
     */
    @Query("select r from Reminder r join fetch r.pemilik left join fetch r.anak "
            + "where r.aktif = true order by r.tanggal asc, r.jam asc")
    List<Reminder> findAllAktif();

    /**
     * Mengambil satu pengingat lengkap dengan pemilik dan anak (jika ada) untuk pemeriksaan kepemilikan.
     *
     * @param id id pengingat
     * @return pengingat jika ditemukan
     */
    @Query("select r from Reminder r join fetch r.pemilik left join fetch r.anak where r.id = :id")
    Optional<Reminder> findDetailById(@Param("id") Long id);
}
