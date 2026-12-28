package com.nutriku.forum.dto;

import com.nutriku.auth.entity.User;
import com.nutriku.forum.entity.Komentar;

import java.time.LocalDateTime;

/**
 * Data satu komentar untuk ditampilkan kepada pengguna tertentu.
 *
 * @param id             id komentar
 * @param namaPenulis    nama penulis
 * @param inisialPenulis inisial untuk avatar
 * @param waktu          waktu relatif
 * @param isi            isi komentar
 * @param jumlahSuka     jumlah suka
 * @param disukai        true jika pengguna yang melihat sudah menyukai
 * @param bolehHapus     true jika pengguna yang melihat boleh menghapus
 */
public record KartuKomentar(Long id, String namaPenulis, String inisialPenulis, String waktu, String isi,
                            int jumlahSuka, boolean disukai, boolean bolehHapus) {

    /**
     * @param k        komentar
     * @param pembaca  pengguna yang melihat
     * @param sekarang waktu saat ini
     * @return data tampilan
     */
    public static KartuKomentar dari(Komentar k, User pembaca, LocalDateTime sekarang) {
        return new KartuKomentar(k.getId(), k.getPenulis().getNama(), k.getPenulis().getInisial(),
                WaktuRelatif.teks(k.getDibuatPada(), sekarang), k.getIsi(), k.getJumlahSuka(),
                k.isDisukaiOleh(pembaca), k.bolehDihapusOleh(pembaca));
    }
}
