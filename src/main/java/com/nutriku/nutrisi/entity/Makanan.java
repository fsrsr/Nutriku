package com.nutriku.nutrisi.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Makanan yang tersusun dari beberapa bahan beserta gramasinya.
 * Dipakai sebagai preset di fitur Cek Nutrisi (disimpan, dibuat seeder), dan sebagai objek
 * sementara (tidak disimpan) saat pengguna menghitung gizi dari daftar bahan buatannya sendiri.
 * Gramasi di {@link #getKomposisiList()} adalah gramasi untuk SATU porsi.
 */
@Entity
@Table(name = "makanan")
public class Makanan extends BaseEntity {

    /** Batas jumlah porsi yang masuk akal untuk kalkulator. */
    public static final int PORSI_MAKS = 50;

    @Column(nullable = false, unique = true, length = 100)
    private String nama;

    @Column(name = "jumlah_porsi", nullable = false)
    private int jumlahPorsi = 1;

    @OneToMany(mappedBy = "makanan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<KomposisiBahan> komposisiList = new ArrayList<>();

    /** Konstruktor kosong untuk JPA. */
    protected Makanan() {
    }

    /**
     * @param nama         nama makanan, contoh "Nasi Tim Ayam"
     * @param jumlahPorsi  jumlah porsi, minimal 1
     */
    public Makanan(String nama, int jumlahPorsi) {
        this.nama = nama;
        setJumlahPorsi(jumlahPorsi);
    }

    /**
     * Menambah satu baris bahan di akhir daftar.
     *
     * @param bahan bahan makanan
     * @param gram  berat bahan (gram) untuk satu porsi
     */
    public void tambahBahan(BahanMakanan bahan, double gram) {
        komposisiList.add(new KomposisiBahan(this, bahan, gram));
    }

    /**
     * Mengubah gramasi baris bahan pada urutan tertentu.
     *
     * @param indeks urutan baris, mulai dari 0
     * @param gram   gramasi baru
     * @throws IllegalArgumentException jika indeks di luar daftar
     */
    public void ubahGramasi(int indeks, double gram) {
        periksaIndeks(indeks);
        komposisiList.get(indeks).setGram(gram);
    }

    /**
     * Mengubah gramasi baris pertama yang memakai bahan tertentu (sesuai class diagram proposal).
     *
     * @param bahan bahan yang gramasinya diubah
     * @param gram  gramasi baru
     * @throws IllegalArgumentException jika bahan tidak ada di komposisi
     */
    public void ubahGramasi(BahanMakanan bahan, double gram) {
        ubahGramasi(cariIndeks(bahan), gram);
    }

    /**
     * Menghapus baris bahan pada urutan tertentu.
     *
     * @param indeks urutan baris, mulai dari 0
     * @throws IllegalArgumentException jika indeks di luar daftar
     */
    public void hapusBahan(int indeks) {
        periksaIndeks(indeks);
        komposisiList.remove(indeks);
    }

    /**
     * Menghapus baris pertama yang memakai bahan tertentu (sesuai class diagram proposal).
     *
     * @param bahan bahan yang dihapus
     * @throws IllegalArgumentException jika bahan tidak ada di komposisi
     */
    public void hapusBahan(BahanMakanan bahan) {
        hapusBahan(cariIndeks(bahan));
    }

    /**
     * @return total berat seluruh bahan untuk semua porsi (gram): jumlah gramasi dikali porsi
     */
    public double hitungTotalBerat() {
        return hitungBeratPerPorsi() * jumlahPorsi;
    }

    /**
     * @return berat seluruh bahan untuk satu porsi (gram)
     */
    public double hitungBeratPerPorsi() {
        double total = 0;
        for (KomposisiBahan k : komposisiList) {
            total += k.getGram();
        }
        return total;
    }

    /**
     * Menjumlahkan gizi semua bahan (satu porsi) lalu mengalikannya dengan jumlah porsi.
     *
     * @return total kandungan gizi untuk semua porsi, {@link KandunganGizi#nol()} jika belum ada bahan
     */
    public KandunganGizi hitungTotalGizi() {
        KandunganGizi total = KandunganGizi.nol();
        for (KomposisiBahan k : komposisiList) {
            total = total.tambah(k.hitungGizi());
        }
        return total.kali(jumlahPorsi);
    }

    private int cariIndeks(BahanMakanan bahan) {
        for (int i = 0; i < komposisiList.size(); i++) {
            if (komposisiList.get(i).getBahan().equals(bahan)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Bahan tidak ada di komposisi makanan.");
    }

    private void periksaIndeks(int indeks) {
        if (indeks < 0 || indeks >= komposisiList.size()) {
            throw new IllegalArgumentException("Baris bahan ke-" + indeks + " tidak ada.");
        }
    }

    /** @return nama makanan */
    public String getNama() {
        return nama;
    }

    /** @param nama nama makanan baru */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return jumlah porsi */
    public int getJumlahPorsi() {
        return jumlahPorsi;
    }

    /**
     * @param jumlahPorsi jumlah porsi, 1 sampai {@link #PORSI_MAKS}
     * @throws IllegalArgumentException jika di luar rentang
     */
    public void setJumlahPorsi(int jumlahPorsi) {
        if (jumlahPorsi < 1 || jumlahPorsi > PORSI_MAKS) {
            throw new IllegalArgumentException("Jumlah porsi harus 1 sampai " + PORSI_MAKS + ".");
        }
        this.jumlahPorsi = jumlahPorsi;
    }

    /** @return daftar bahan yang tidak bisa diubah langsung, ubah lewat method tambah/ubah/hapus */
    public List<KomposisiBahan> getKomposisiList() {
        return Collections.unmodifiableList(komposisiList);
    }
}
