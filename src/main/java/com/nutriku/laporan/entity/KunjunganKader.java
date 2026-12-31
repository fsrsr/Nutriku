package com.nutriku.laporan.entity;

import com.nutriku.anak.entity.Anak;
import com.nutriku.auth.entity.Admin;
import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

/**
 * Rencana kunjungan tindak lanjut kader ke rumah anak berisiko (F-15, tombol "Jadwalkan Kunjungan").
 */
@Entity
@Table(name = "kunjungan_kader")
public class KunjunganKader extends BaseEntity {

    /** Panjang maksimal catatan. */
    public static final int PANJANG_MAKS_CATATAN = 200;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "anak_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE) // ikut terhapus jika orang tua menghapus data anak
    private Anak anak;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private Admin admin;

    @Column(name = "tanggal_rencana", nullable = false)
    private LocalDate tanggalRencana;

    @Column(length = PANJANG_MAKS_CATATAN)
    private String catatan;

    /** Konstruktor kosong untuk JPA. */
    protected KunjunganKader() {
    }

    /**
     * @param anak           anak yang dikunjungi
     * @param admin          kader yang menjadwalkan
     * @param tanggalRencana tanggal rencana kunjungan
     * @param catatan        catatan, boleh null
     */
    public KunjunganKader(Anak anak, Admin admin, LocalDate tanggalRencana, String catatan) {
        this.anak = anak;
        this.admin = admin;
        this.tanggalRencana = tanggalRencana;
        this.catatan = catatan;
    }

    /** @return anak yang dikunjungi */
    public Anak getAnak() {
        return anak;
    }

    /** @return kader yang menjadwalkan */
    public Admin getAdmin() {
        return admin;
    }

    /** @return tanggal rencana kunjungan */
    public LocalDate getTanggalRencana() {
        return tanggalRencana;
    }

    /** @return catatan kunjungan */
    public String getCatatan() {
        return catatan;
    }
}
