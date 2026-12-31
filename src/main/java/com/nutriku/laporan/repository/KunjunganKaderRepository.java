package com.nutriku.laporan.repository;

import com.nutriku.laporan.entity.KunjunganKader;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository rencana kunjungan kader.
 */
public interface KunjunganKaderRepository extends JpaRepository<KunjunganKader, Long> {

    /**
     * @param anakId id anak
     * @return kunjungan anak tersebut, terbaru dulu, beserta kadernya
     */
    @EntityGraph(attributePaths = "admin")
    List<KunjunganKader> findByAnak_IdOrderByTanggalRencanaDesc(Long anakId);
}
