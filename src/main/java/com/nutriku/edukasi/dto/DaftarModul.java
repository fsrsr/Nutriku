package com.nutriku.edukasi.dto;

import java.util.List;

/**
 * Isi halaman daftar modul.
 *
 * @param kartu         kartu modul setelah difilter tab dan pencarian
 * @param jumlahSelesai jumlah modul yang sudah selesai (semua modul, tanpa filter)
 * @param jumlahModul   jumlah semua modul
 */
public record DaftarModul(List<KartuModul> kartu, int jumlahSelesai, int jumlahModul) {
}
