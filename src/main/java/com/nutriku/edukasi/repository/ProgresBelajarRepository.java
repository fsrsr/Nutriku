package com.nutriku.edukasi.repository;

import com.nutriku.edukasi.entity.Modul;
import com.nutriku.edukasi.entity.ProgresBelajar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Akses data progres belajar per orang tua.
 */
public interface ProgresBelajarRepository extends JpaRepository<ProgresBelajar, Long> {

    /**
     * @param penggunaId id orang tua
     * @param modulId    id modul
     * @return progres pasangan tersebut, kosong jika belum pernah dibuat
     */
    Optional<ProgresBelajar> findByPenggunaIdAndModulId(Long penggunaId, Long modulId);

    /**
     * @param email email orang tua
     * @return id modul yang sudah diselesaikan orang tua tersebut
     */
    @Query("select p.modul.id from ProgresBelajar p where p.pengguna.email = :email and p.selesai = true")
    List<Long> idModulSelesai(@Param("email") String email);

    /**
     * @param modul modul yang dilacak
     * @return semua progres untuk modul tersebut, dipakai sebelum modulnya dihapus admin
     */
    List<ProgresBelajar> findByModul(Modul modul);
}
