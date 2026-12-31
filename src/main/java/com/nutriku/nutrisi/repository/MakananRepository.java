package com.nutriku.nutrisi.repository;

import com.nutriku.nutrisi.entity.Makanan;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Akses data preset makanan untuk Cek Nutrisi.
 */
public interface MakananRepository extends JpaRepository<Makanan, Long> {

    /**
     * @param nama nama makanan, tanpa membedakan huruf besar/kecil
     * @return makanan dengan nama tersebut
     */
    Optional<Makanan> findByNamaIgnoreCase(String nama);

    /**
     * @return makanan yang pertama kali dibuat, dipakai sebagai isi awal halaman
     */
    Optional<Makanan> findFirstByOrderByIdAsc();

    /**
     * @param kata     potongan nama makanan, tanpa membedakan huruf besar/kecil
     * @param pageable batas jumlah hasil
     * @return makanan yang namanya memuat kata tersebut, urut nama
     */
    @Query("select m from Makanan m where lower(m.nama) like lower(concat('%', :kata, '%')) order by m.nama asc")
    List<Makanan> cariByNama(@Param("kata") String kata, Pageable pageable);
}
