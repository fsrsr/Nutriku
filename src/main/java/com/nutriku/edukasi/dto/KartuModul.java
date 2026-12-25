package com.nutriku.edukasi.dto;

import com.nutriku.edukasi.entity.Modul;

/**
 * Satu kartu di halaman daftar modul: modul beserta status selesai untuk orang tua yang login.
 *
 * @param modul   modul edukasi
 * @param selesai true jika quiz modul ini sudah diselesaikan
 */
public record KartuModul(Modul modul, boolean selesai) {
}
