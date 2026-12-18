package com.nutriku.nutrisi.dto;

import com.nutriku.nutrisi.entity.KomposisiBahan;
import com.nutriku.nutrisi.entity.Makanan;

import java.util.ArrayList;
import java.util.List;

/**
 * Isi form kalkulator Cek Nutrisi: nama makanan, jumlah porsi, dan daftar bahan beserta gramasi.
 * Seluruh keadaan kalkulator hidup di form ini (tidak disimpan di server), sehingga setiap
 * perubahan cukup dikirim ulang lalu dihitung oleh {@code NutrisiService}.
 * Setter mengoreksi nilai yang tidak valid agar perhitungan tidak pernah gagal.
 */
public class HitungNutrisiForm {

    /** Jumlah baris bahan maksimal. */
    public static final int BARIS_MAKS = 20;
    /** Panjang nama makanan maksimal. */
    public static final int NAMA_MAKS = 100;
    /** Nama yang dipakai jika pengguna mengosongkan nama makanan. */
    public static final String NAMA_BAWAAN = "Makanan Saya";

    private String namaMakanan = "";
    private int porsi = 1;
    private Long bahanBaru;
    private List<BarisBahanForm> bahan = new ArrayList<>();

    /** Konstruktor kosong untuk pengikatan data form. */
    public HitungNutrisiForm() {
    }

    /**
     * Membuat form dari preset makanan: nama, porsi, dan seluruh bahannya.
     *
     * @param makanan preset makanan (komposisi harus bisa dibaca)
     * @return form berisi data preset
     */
    public static HitungNutrisiForm dari(Makanan makanan) {
        HitungNutrisiForm form = new HitungNutrisiForm();
        form.setNamaMakanan(makanan.getNama());
        form.setPorsi(makanan.getJumlahPorsi());
        for (KomposisiBahan k : makanan.getKomposisiList()) {
            form.tambahBaris(k.getBahan().getId(), k.getGram());
        }
        return form;
    }

    /**
     * Menambah satu baris bahan di akhir daftar.
     *
     * @param bahanId id bahan makanan
     * @param gram    gramasi awal
     * @return true jika ditambahkan, false jika daftar sudah penuh
     */
    public boolean tambahBaris(Long bahanId, double gram) {
        if (bahan.size() >= BARIS_MAKS) {
            return false;
        }
        bahan.add(new BarisBahanForm(bahanId, gram));
        return true;
    }

    /**
     * Menghapus baris bahan pada urutan tertentu. Indeks di luar daftar diabaikan.
     *
     * @param indeks urutan baris, mulai dari 0
     */
    public void hapusBaris(int indeks) {
        if (indeks >= 0 && indeks < bahan.size()) {
            bahan.remove(indeks);
        }
    }

    /**
     * Membuang baris tanpa bahan (hasil pengikatan form yang tidak lengkap) dan baris berlebih.
     */
    public void bersihkan() {
        bahan.removeIf(b -> b == null || b.getBahanId() == null);
        while (bahan.size() > BARIS_MAKS) {
            bahan.remove(bahan.size() - 1);
        }
    }

    /** @return nama makanan untuk ditampilkan, {@link #NAMA_BAWAAN} jika kosong */
    public String getNamaTampil() {
        return namaMakanan.isBlank() ? NAMA_BAWAAN : namaMakanan;
    }

    /** @return nama makanan seperti diketik pengguna */
    public String getNamaMakanan() {
        return namaMakanan;
    }

    /** @param namaMakanan nama makanan, dipangkas spasi dan dibatasi {@link #NAMA_MAKS} karakter */
    public void setNamaMakanan(String namaMakanan) {
        String nama = namaMakanan == null ? "" : namaMakanan.trim();
        this.namaMakanan = nama.length() > NAMA_MAKS ? nama.substring(0, NAMA_MAKS) : nama;
    }

    /** @return jumlah porsi */
    public int getPorsi() {
        return porsi;
    }

    /** @param porsi jumlah porsi, dikoreksi ke rentang 1 sampai {@link Makanan#PORSI_MAKS} */
    public void setPorsi(int porsi) {
        this.porsi = Math.max(1, Math.min(Makanan.PORSI_MAKS, porsi));
    }

    /** @return id bahan yang dipilih di kotak "tambah bahan" */
    public Long getBahanBaru() {
        return bahanBaru;
    }

    /** @param bahanBaru id bahan yang akan ditambahkan */
    public void setBahanBaru(Long bahanBaru) {
        this.bahanBaru = bahanBaru;
    }

    /** @return daftar baris bahan */
    public List<BarisBahanForm> getBahan() {
        return bahan;
    }

    /** @param bahan daftar baris bahan baru */
    public void setBahan(List<BarisBahanForm> bahan) {
        this.bahan = bahan == null ? new ArrayList<>() : bahan;
    }
}
