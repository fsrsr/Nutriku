package com.nutriku.menu;

import com.nutriku.menu.entity.MenuBalita;
import com.nutriku.menu.entity.MenuIbuMenyusui;
import com.nutriku.menu.entity.WaktuMakan;
import com.nutriku.menu.repository.MenuRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Mengisi 6 menu contoh (3 balita, 3 ibu menyusui) untuk profil dev jika tabel menu kosong.
 * Data berasal dari prototype tim, bukan data resmi TKPI. Daftar bahan menyusul
 * setelah data BahanMakanan tersedia.
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "nutriku.seed", havingValue = "true")
public class MenuSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(MenuSeeder.class);
    private static final String DESKRIPSI = "Data contoh dari prototype tim.";

    private final MenuRepository menuRepository;

    /**
     * @param menuRepository akses data menu
     */
    public MenuSeeder(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    /**
     * Membuat 6 menu contoh jika tabel menu kosong.
     *
     * @param args argumen aplikasi (tidak dipakai)
     */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (menuRepository.count() > 0) {
            return;
        }
        menuRepository.saveAll(List.of(
                new MenuBalita("Bubur Ayam Sayur", DESKRIPSI, WaktuMakan.SARAPAN, 285,
                        "Protein Hewani, Zat Besi", 12, 36),
                new MenuBalita("Nasi Tim Ikan & Wortel", DESKRIPSI, WaktuMakan.MAKAN_SIANG, 340,
                        "Omega-3, Vitamin A", 12, 36),
                new MenuBalita("Sup Ayam Kentang & Telur Kukus", DESKRIPSI, WaktuMakan.MAKAN_MALAM, 310,
                        "Protein Lengkap, Energi", 12, 36),
                new MenuIbuMenyusui("Nasi Hangat, Telur Kukus & Sayur Bayam", DESKRIPSI,
                        WaktuMakan.SARAPAN, 480, "Zat Besi, Folat", 0, 24, 40.0, 90.0),
                new MenuIbuMenyusui("Pepes Ikan Kembung & Sayur Bening", DESKRIPSI,
                        WaktuMakan.MAKAN_SIANG, 560, "Tinggi Protein, Kalsium", 0, 24, 40.0, 90.0),
                new MenuIbuMenyusui("Sup Ayam Kentang & Kacang Hijau", DESKRIPSI,
                        WaktuMakan.MAKAN_MALAM, 510, "ASI Booster, Vitamin B", 0, 24, 40.0, 90.0)));
        LOG.info("MenuSeeder: 6 menu contoh dibuat.");
    }
}