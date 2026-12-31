package com.nutriku.jadwal.dto;

/**
 * Ringkasan angka statistik untuk kartu KPI pada halaman Jadwal &amp; Pengingat.
 *
 * @param totalJadwal        jumlah seluruh jadwal anak (Posyandu &amp; Imunisasi)
 * @param reminderAktif      jumlah pengingat yang sedang aktif
 * @param jatuhTempoHariIni  jumlah jadwal dan pengingat aktif yang jatuh tempo hari ini
 * @param sudahLewatAtauNonaktif jumlah jadwal yang sudah lewat ditambah pengingat nonaktif/selesai
 */
public record RingkasanJadwal(
        int totalJadwal,
        int reminderAktif,
        int jatuhTempoHariIni,
        int sudahLewatAtauNonaktif
) {
}
