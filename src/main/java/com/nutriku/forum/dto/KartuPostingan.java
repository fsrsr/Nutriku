package com.nutriku.forum.dto;

import com.nutriku.auth.entity.User;
import com.nutriku.forum.entity.Postingan;

import java.time.LocalDateTime;

/**
 * Data satu postingan untuk ditampilkan kepada pengguna tertentu.
 *
 * @param id             id postingan
 * @param namaPenulis    nama penulis
 * @param inisialPenulis inisial untuk avatar
 * @param waktu          waktu relatif, contoh "2 hari lalu"
 * @param kategori       label kategori
 * @param judul          judul topik
 * @param isi            isi lengkap
 * @param ringkasan      cuplikan isi
 * @param jumlahSuka     jumlah suka
 * @param jumlahKomentar jumlah komentar
 * @param disukai        true jika pengguna yang melihat sudah menyukai
 * @param bolehHapus     true jika pengguna yang melihat boleh menghapus
 */
public record KartuPostingan(Long id, String namaPenulis, String inisialPenulis, String waktu, String kategori,
                             String judul, String isi, String ringkasan, int jumlahSuka, int jumlahKomentar,
                             boolean disukai, boolean bolehHapus) {

    /**
     * @param p        postingan
     * @param pembaca  pengguna yang melihat
     * @param sekarang waktu saat ini
     * @return data tampilan
     */
    public static KartuPostingan dari(Postingan p, User pembaca, LocalDateTime sekarang) {
        return new KartuPostingan(p.getId(), p.getPenulis().getNama(), p.getPenulis().getInisial(),
                WaktuRelatif.teks(p.getDibuatPada(), sekarang), p.getKategori().getLabel(), p.getJudul(),
                p.getIsi(), p.getRingkasan(), p.getJumlahSuka(), p.getJumlahKomentar(),
                p.isDisukaiOleh(pembaca), p.bolehDihapusOleh(pembaca));
    }
}
