package com.nutriku.jadwal.repository;

import com.nutriku.jadwal.entity.LogPengingat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository JPA untuk {@link LogPengingat} (riwayat pemrosesan reminder jatuh tempo
 * dan notifikasi in-app bagi orang tua).
 */
public interface LogPengingatRepository extends JpaRepository<LogPengingat, Long> {

    /**
     * Memeriksa apakah suatu kejadian pengingat pada waktu jatuh tempo tertentu sudah pernah diproses.
     *
     * @param reminderId      id pengingat
     * @param waktuJatuhTempo waktu kejadian jatuh tempo
     * @return true jika sudah pernah diproses
     */
    boolean existsByReminderIdAndWaktuJatuhTempo(Long reminderId, LocalDateTime waktuJatuhTempo);

    /**
     * Mengambil seluruh notifikasi pengingat yang belum dibaca milik seorang orang tua.
     *
     * @param pemilikId id orang tua pemilik
     * @return daftar log pengingat belum dibaca berurutan terbaru
     */
    @Query("select l from LogPengingat l join fetch l.reminder r left join fetch r.anak "
            + "where r.pemilik.id = :pemilikId and l.dibaca = false "
            + "order by l.waktuJatuhTempo desc, l.id desc")
    List<LogPengingat> findBelumDibacaByPemilikId(@Param("pemilikId") Long pemilikId);

    /**
     * Mengambil riwayat pemrosesan untuk satu pengingat, berurutan paling baru.
     *
     * @param reminderId id pengingat
     * @return daftar riwayat pemrosesan
     */
    @Query("select l from LogPengingat l where l.reminder.id = :reminderId "
            + "order by l.waktuJatuhTempo desc, l.id desc")
    List<LogPengingat> findTerbaruByReminderId(@Param("reminderId") Long reminderId);

    /**
     * Mengambil satu log pengingat beserta reminder dan pemiliknya untuk pemeriksaan kepemilikan.
     *
     * @param id id log pengingat
     * @return log pengingat jika ditemukan
     */
    @Query("select l from LogPengingat l join fetch l.reminder r join fetch r.pemilik where l.id = :id")
    Optional<LogPengingat> findDetailById(@Param("id") Long id);
}
