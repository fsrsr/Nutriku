package com.nutriku.jadwal.dto;

import java.time.LocalDateTime;

/**
 * Representasi tampilan gabungan antara {@link com.nutriku.jadwal.entity.Jadwal}
 * dan {@link com.nutriku.jadwal.entity.Reminder} untuk daftar pengingat, beranda, dan lonceng.
 *
 * @param judul      nama kegiatan atau judul pengingat
 * @param kategori   label kategori tampilan (Posyandu, Imunisasi, Makan, Pengukuran, Lainnya)
 * @param waktu      waktu jadwal atau waktu kejadian berikutnya
 * @param namaAnak   nama anak terkait, boleh null untuk pengingat umum
 * @param id         id entity sumber
 * @param sumber     asal data ({@value #SUMBER_JADWAL} atau {@value #SUMBER_REMINDER})
 * @param keterangan ringkasan detail tambahan (lokasi, jenis imunisasi, atau pola pengulangan), boleh null
 * @param ikon       nama ikon Lucide
 * @param sudahLewat true jika waktu kejadian sudah berlalu
 * @param aktif      true jika item aktif (selalu true untuk Jadwal, mengikuti status aktif untuk Reminder)
 * @param jatuhTempo true jika pengingat sedang jatuh tempo pada waktu pemeriksaan saat ini
 */
public record ItemPengingat(
        String judul,
        String kategori,
        LocalDateTime waktu,
        String namaAnak,
        Long id,
        String sumber,
        String keterangan,
        String ikon,
        boolean sudahLewat,
        boolean aktif,
        boolean jatuhTempo
) {

    /** Penanda item berasal dari tabel jadwal. */
    public static final String SUMBER_JADWAL = "JADWAL";

    /** Penanda item berasal dari tabel reminder. */
    public static final String SUMBER_REMINDER = "REMINDER";

    /**
     * Konstruktor ringkas 6 argumen sesuai class design.
     *
     * @param judul    nama kegiatan
     * @param kategori label kategori
     * @param waktu    waktu kegiatan
     * @param namaAnak nama anak terkait, boleh null
     * @param id       id entity sumber
     * @param sumber   asal data
     */
    public ItemPengingat(String judul, String kategori, LocalDateTime waktu,
                         String namaAnak, Long id, String sumber) {
        this(judul, kategori, waktu, namaAnak, id, sumber, null, "calendar-days", false, true, false);
    }

    /**
     * Konstruktor 9 argumen untuk kompatibilitas pemanggil yang tidak membedakan status nonaktif/jatuh tempo.
     *
     * @param judul      nama kegiatan
     * @param kategori   label kategori
     * @param waktu      waktu kegiatan
     * @param namaAnak   nama anak terkait, boleh null
     * @param id         id entity sumber
     * @param sumber     asal data
     * @param keterangan ringkasan detail tambahan
     * @param ikon       nama ikon Lucide
     * @param sudahLewat true jika sudah lewat
     */
    public ItemPengingat(String judul, String kategori, LocalDateTime waktu,
                         String namaAnak, Long id, String sumber,
                         String keterangan, String ikon, boolean sudahLewat) {
        this(judul, kategori, waktu, namaAnak, id, sumber, keterangan, ikon, sudahLewat, true, false);
    }

    /** @return true jika item berasal dari hierarki Jadwal */
    public boolean isDariJadwal() {
        return SUMBER_JADWAL.equals(sumber);
    }

    /** @return true jika item berasal dari hierarki Reminder */
    public boolean isDariReminder() {
        return SUMBER_REMINDER.equals(sumber);
    }
}
