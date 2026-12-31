package com.nutriku.nutrisi.service;

import com.nutriku.common.exception.DataTidakDitemukanException;
import com.nutriku.nutrisi.dto.BahanForm;
import com.nutriku.nutrisi.dto.BarisBahanForm;
import com.nutriku.nutrisi.dto.HasilNutrisi;
import com.nutriku.nutrisi.dto.HitungNutrisiForm;
import com.nutriku.nutrisi.dto.PresetMakanan;
import com.nutriku.nutrisi.dto.RincianBahan;
import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.Makanan;
import com.nutriku.nutrisi.repository.BahanMakananRepository;
import com.nutriku.nutrisi.repository.KomposisiBahanRepository;
import com.nutriku.nutrisi.repository.MakananRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Logika Cek Nutrisi (F-09): menghitung gizi dari daftar bahan, memuat preset makanan,
 * dan pengelolaan data bahan oleh admin (F-14 tab Bahan &amp; Gizi).
 */
@Service
@Transactional(readOnly = true)
public class NutrisiService {

    /** Gramasi awal saat pengguna menambah bahan baru ke kalkulator. */
    public static final double GRAM_AWAL = 30;

    private static final int BATAS_HASIL_CARI = 10;
    private static final String AKSI_TAMBAH = "tambah";
    private static final String AKSI_MUAT = "muat";

    private final BahanMakananRepository bahanRepository;
    private final MakananRepository makananRepository;
    private final KomposisiBahanRepository komposisiRepository;

    /**
     * @param bahanRepository     repository bahan makanan
     * @param makananRepository   repository preset makanan
     * @param komposisiRepository repository komposisi bahan
     */
    public NutrisiService(BahanMakananRepository bahanRepository, MakananRepository makananRepository,
                          KomposisiBahanRepository komposisiRepository) {
        this.bahanRepository = bahanRepository;
        this.makananRepository = makananRepository;
        this.komposisiRepository = komposisiRepository;
    }

    // ==================== Kalkulator orang tua ====================

    /**
     * @return form awal halaman: preset makanan pertama, atau form kosong jika belum ada preset
     */
    public HitungNutrisiForm formAwal() {
        return makananRepository.findFirstByOrderByIdAsc()
                .map(HitungNutrisiForm::dari)
                .orElseGet(HitungNutrisiForm::new);
    }

    /**
     * Menerapkan aksi pengguna pada form: hapus satu baris, tambah bahan, atau muat preset
     * berdasarkan nama makanan. Tanpa aksi, form hanya dirapikan untuk dihitung ulang.
     *
     * @param form        isi form yang dikirim browser
     * @param aksi        "tambah", "muat", atau null
     * @param hapusIndeks urutan baris yang dihapus, null jika tidak ada
     * @return form hasil aksi (bisa objek baru jika preset dimuat)
     * @throws DataTidakDitemukanException jika bahan yang ditambahkan tidak ada
     */
    public HitungNutrisiForm terapkanAksi(HitungNutrisiForm form, String aksi, Integer hapusIndeks) {
        form.bersihkan();
        if (hapusIndeks != null) {
            form.hapusBaris(hapusIndeks);
            return form;
        }
        if (AKSI_TAMBAH.equals(aksi) && form.getBahanBaru() != null) {
            BahanMakanan bahan = cariBahan(form.getBahanBaru());
            form.tambahBaris(bahan.getId(), GRAM_AWAL);
            return form;
        }
        if (AKSI_MUAT.equals(aksi)) {
            return makananRepository.findByNamaIgnoreCase(form.getNamaMakanan())
                    .map(HitungNutrisiForm::dari)
                    .orElse(form);
        }
        return form;
    }

    /**
     * Menghitung gizi: membuat objek {@link Makanan} sementara (tidak disimpan) dari form,
     * lalu memanggil {@code hitungTotalGizi()}.
     *
     * @param form isi form kalkulator
     * @return hasil perhitungan
     * @throws DataTidakDitemukanException jika ada bahan di form yang sudah tidak ada
     */
    public HasilNutrisi hitung(HitungNutrisiForm form) {
        form.bersihkan();
        List<Long> idBahan = form.getBahan().stream().map(BarisBahanForm::getBahanId).distinct().toList();
        Map<Long, BahanMakanan> petaBahan = new HashMap<>();
        for (BahanMakanan b : bahanRepository.findAllById(idBahan)) {
            petaBahan.put(b.getId(), b);
        }

        Makanan makanan = new Makanan(form.getNamaTampil(), form.getPorsi());
        List<RincianBahan> rincian = new ArrayList<>();
        for (BarisBahanForm baris : form.getBahan()) {
            BahanMakanan bahan = petaBahan.get(baris.getBahanId());
            if (bahan == null) {
                throw new DataTidakDitemukanException("Bahan makanan", baris.getBahanId());
            }
            makanan.tambahBahan(bahan, baris.getGram());
            rincian.add(new RincianBahan(bahan.getNama(), baris.getGram()));
        }
        return new HasilNutrisi(makanan.getNama(), makanan.getJumlahPorsi(), makanan.hitungTotalBerat(),
                makanan.hitungBeratPerPorsi(), makanan.hitungTotalGizi(), rincian);
    }

    /**
     * Mencari preset makanan untuk autocomplete.
     *
     * @param nama potongan nama, kosong berarti semua preset (maksimal 10)
     * @return preset yang cocok beserta komposisinya
     */
    public List<PresetMakanan> cariPreset(String nama) {
        String kata = nama == null ? "" : nama.trim();
        return makananRepository.cariByNama(kata, PageRequest.of(0, BATAS_HASIL_CARI)).stream()
                .map(PresetMakanan::dari)
                .toList();
    }

    /**
     * @return semua bahan makanan urut nama
     */
    public List<BahanMakanan> semuaBahan() {
        return bahanRepository.findAllByOrderByNamaAsc();
    }

    // ==================== Kelola bahan (admin) ====================

    /**
     * @param id id bahan
     * @return bahan makanan
     * @throws DataTidakDitemukanException jika tidak ada
     */
    public BahanMakanan cariBahan(Long id) {
        return bahanRepository.findById(id).orElseThrow(() -> new DataTidakDitemukanException("Bahan makanan", id));
    }

    /**
     * Menambah bahan baru.
     *
     * @param form data bahan yang sudah valid
     * @return bahan yang tersimpan
     * @throws NamaBahanDuplikatException jika nama sudah dipakai
     */
    @Transactional
    public BahanMakanan tambahBahan(BahanForm form) {
        String nama = form.getNama().trim();
        periksaNamaUnik(nama, null);
        return bahanRepository.save(new BahanMakanan(nama, form.keKandunganGizi()));
    }

    /**
     * Mengubah nama dan gizi bahan.
     *
     * @param id   id bahan
     * @param form data baru yang sudah valid
     * @throws DataTidakDitemukanException jika bahan tidak ada
     * @throws NamaBahanDuplikatException  jika nama dipakai bahan lain
     */
    @Transactional
    public void ubahBahan(Long id, BahanForm form) {
        BahanMakanan bahan = cariBahan(id);
        String nama = form.getNama().trim();
        periksaNamaUnik(nama, id);
        bahan.setNama(nama);
        bahan.setGiziPer100g(form.keKandunganGizi());
    }

    /**
     * Menghapus bahan yang tidak dipakai makanan atau menu mana pun.
     *
     * @param id id bahan
     * @throws DataTidakDitemukanException jika bahan tidak ada
     * @throws BahanMasihDipakaiException  jika bahan masih dipakai
     */
    @Transactional
    public void hapusBahan(Long id) {
        BahanMakanan bahan = cariBahan(id);
        if (komposisiRepository.existsByBahanId(id)) {
            throw new BahanMasihDipakaiException(bahan.getNama());
        }
        try {
            bahanRepository.delete(bahan);
            bahanRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // Dipakai tabel lain (misalnya bahan menu) yang tidak dikenal paket ini
            throw new BahanMasihDipakaiException(bahan.getNama());
        }
    }

    private void periksaNamaUnik(String nama, Long idKecuali) {
        bahanRepository.findByNamaIgnoreCase(nama)
                .filter(b -> !b.getId().equals(idKecuali))
                .ifPresent(b -> {
                    throw new NamaBahanDuplikatException(nama);
                });
    }
}
