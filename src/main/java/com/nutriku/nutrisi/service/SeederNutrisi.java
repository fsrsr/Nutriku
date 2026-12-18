package com.nutriku.nutrisi.service;

import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.KandunganGizi;
import com.nutriku.nutrisi.entity.Makanan;
import com.nutriku.nutrisi.repository.BahanMakananRepository;
import com.nutriku.nutrisi.repository.MakananRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Data awal fitur Cek Nutrisi untuk profil dev: 9 bahan makanan dan 4 preset makanan sesuai prototype
 * (acuan TKPI). Bahan diisi jika tabel bahan kosong, preset diisi jika tabel makanan kosong.
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "nutriku.seed", havingValue = "true")
public class SeederNutrisi {

    private static final Logger LOG = LoggerFactory.getLogger(SeederNutrisi.class);

    private final BahanMakananRepository bahanRepository;
    private final MakananRepository makananRepository;

    /**
     * @param bahanRepository   repository bahan makanan
     * @param makananRepository repository preset makanan
     */
    public SeederNutrisi(BahanMakananRepository bahanRepository, MakananRepository makananRepository) {
        this.bahanRepository = bahanRepository;
        this.makananRepository = makananRepository;
    }

    /**
     * Mengisi bahan dan preset makanan jika tabelnya masih kosong.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void isi() {
        if (bahanRepository.count() == 0) {
            isiBahan();
        }
        if (makananRepository.count() == 0) {
            isiPreset();
        }
    }

    /** Urutan sama dengan state.ingredientsDB di prototype. Parameter: protein, karbo, lemak, vit A, vit C, Ca, Fe. */
    private void isiBahan() {
        bahan("Beras Putih", 6.8, 78.9, 0.7, 0, 0, 6, 0.8);
        bahan("Daging Ayam", 27.0, 0, 3.6, 24, 0, 14, 1.5);
        bahan("Ikan Kembung", 21.4, 0, 2.3, 30, 0, 20, 1.0);
        bahan("Telur Ayam", 12.6, 0.7, 10.6, 160, 0, 54, 2.7);
        bahan("Wortel", 0.9, 9.6, 0.2, 835, 5.9, 33, 0.3);
        bahan("Bayam", 2.9, 3.6, 0.4, 469, 28, 99, 2.7);
        bahan("Kacang Hijau", 22.2, 62.9, 1.2, 15, 4.8, 125, 6.7);
        bahan("Tahu Putih", 8.1, 1.9, 4.8, 0, 0, 105, 1.6);
        bahan("Kentang", 2.0, 17.5, 0.1, 0, 19.7, 12, 0.8);
        LOG.info("SeederNutrisi: {} bahan makanan dibuat.", bahanRepository.count());
    }

    /** Sama dengan state.foodPresets di prototype. */
    private void isiPreset() {
        preset("Nasi Tim Ayam", urut("Beras Putih", 50, "Daging Ayam", 40, "Wortel", 25));
        preset("Bubur Kacang Hijau", urut("Kacang Hijau", 60, "Beras Putih", 20));
        preset("Sup Ayam Wortel", urut("Daging Ayam", 50, "Wortel", 40, "Kentang", 60));
        preset("Pepes Ikan", urut("Ikan Kembung", 80, "Tahu Putih", 40, "Bayam", 30));
        LOG.info("SeederNutrisi: {} preset makanan dibuat.", makananRepository.count());
    }

    private void bahan(String nama, double protein, double karbo, double lemak, double vitA, double vitC,
                       double kalsium, double zatBesi) {
        bahanRepository.save(new BahanMakanan(nama, new KandunganGizi(protein, karbo, lemak, vitA, vitC, kalsium, zatBesi)));
    }

    private void preset(String nama, Map<String, Double> komposisi) {
        Makanan makanan = new Makanan(nama, 1);
        komposisi.forEach((namaBahan, gram) -> makanan.tambahBahan(
                bahanRepository.findByNamaIgnoreCase(namaBahan).orElseThrow(), gram));
        makananRepository.save(makanan);
    }

    private static Map<String, Double> urut(Object... pasangan) {
        Map<String, Double> hasil = new LinkedHashMap<>();
        for (int i = 0; i < pasangan.length; i += 2) {
            hasil.put((String) pasangan[i], ((Number) pasangan[i + 1]).doubleValue());
        }
        return hasil;
    }
}
