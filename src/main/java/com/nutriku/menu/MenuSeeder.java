package com.nutriku.menu;

import com.nutriku.menu.entity.MenuBalita;
import com.nutriku.menu.entity.MenuIbuMenyusui;
import com.nutriku.menu.entity.WaktuMakan;
import com.nutriku.menu.repository.MenuRepository;
import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.KandunganGizi;
import com.nutriku.nutrisi.repository.BahanMakananRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Profile("dev")
@ConditionalOnProperty(name = "nutriku.seed", havingValue = "true")
public class MenuSeeder implements ApplicationRunner {

    private final MenuRepository menuRepository;
    private final BahanMakananRepository bahanMakananRepository;

    public MenuSeeder(MenuRepository menuRepository,
                      BahanMakananRepository bahanMakananRepository) {
        this.menuRepository = menuRepository;
        this.bahanMakananRepository = bahanMakananRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        BahanMakanan beras = simpanBahan("Beras Putih / Nasi",
                new KandunganGizi(2.7, 28.0, 0.3, 0, 0, 10, 0.4));

        BahanMakanan ayam = simpanBahan("Dada Ayam",
                new KandunganGizi(27.0, 0, 3.6, 12, 0, 15, 1.0));

        BahanMakanan ikan = simpanBahan("Ikan Kembung",
                new KandunganGizi(21.3, 0, 3.4, 30, 0, 136, 1.6));

        BahanMakanan telur = simpanBahan("Telur Ayam",
                new KandunganGizi(12.6, 1.1, 10.6, 140, 0, 50, 1.8));

        BahanMakanan wortel = simpanBahan("Wortel",
                new KandunganGizi(0.9, 9.6, 0.2, 835, 5.9, 33, 0.3));

        BahanMakanan bayam = simpanBahan("Bayam",
                new KandunganGizi(2.9, 3.6, 0.4, 469, 28.1, 99, 2.7));

        BahanMakanan kacangHijau = simpanBahan("Kacang Hijau",
                new KandunganGizi(22.9, 56.8, 1.5, 15, 4.8, 132, 6.7));

        BahanMakanan tempe = simpanBahan("Tempe",
                new KandunganGizi(19.0, 9.4, 10.8, 0, 0, 111, 2.7));

        menuRepository.deleteAll();

        // MENU BALITA - SARAPAN

        MenuBalita buburAyam = new MenuBalita(
                "Bubur Ayam Sayur Wortel",
                "/img/bubur-ayam.jpg",
                WaktuMakan.SARAPAN, 285,
                "Protein Hewani, Zat Besi", 12, 23);
        buburAyam.tambahBahan(beras, 40);
        buburAyam.tambahBahan(ayam, 35);
        buburAyam.tambahBahan(wortel, 20);

        MenuBalita nasiTelur = new MenuBalita(
                "Nasi Tim Telur Bayam",
                "/img/nasi-telur.jpg",
                WaktuMakan.SARAPAN, 310,
                "Protein, Zat Besi", 24, 35);
        nasiTelur.tambahBahan(beras, 45);
        nasiTelur.tambahBahan(telur, 30);
        nasiTelur.tambahBahan(bayam, 15);

        MenuBalita buburKacang = new MenuBalita(
                "Bubur Kacang Hijau Telur",
                "/img/bubur-kacang.jpg",
                WaktuMakan.SARAPAN, 320,
                "Protein, Serat", 36, 59);
        buburKacang.tambahBahan(kacangHijau, 25);
        buburKacang.tambahBahan(telur, 25);

        // MENU BALITA - MAKAN SIANG

        MenuBalita nasiIkan = new MenuBalita(
                "Nasi Tim Ikan & Wortel",
                "/img/nasi-ikan.jpg",
                WaktuMakan.MAKAN_SIANG, 340,
                "Omega-3, Vitamin A", 12, 23);
        nasiIkan.tambahBahan(beras, 60);
        nasiIkan.tambahBahan(ikan, 45);
        nasiIkan.tambahBahan(wortel, 25);

        MenuBalita nasiAyam = new MenuBalita(
                "Nasi Ayam Wortel",
                "/img/nasi-ayam.jpg",
                WaktuMakan.MAKAN_SIANG, 320,
                "Protein, Vitamin A", 24, 35);
        nasiAyam.tambahBahan(beras, 75);
        nasiAyam.tambahBahan(ayam, 40);
        nasiAyam.tambahBahan(wortel, 25);

        MenuBalita nasiTempe = new MenuBalita(
                "Nasi Tim Tempe Telur",
                "/img/nasi-tempe.jpg",
                WaktuMakan.MAKAN_SIANG, 330,
                "Protein Nabati, Protein Hewani", 36, 59);
        nasiTempe.tambahBahan(beras, 70);
        nasiTempe.tambahBahan(tempe, 30);
        nasiTempe.tambahBahan(telur, 25);

        // MENU BALITA - MAKAN MALAM

        MenuBalita supAyam = new MenuBalita(
                "Sup Ayam Kentang & Telur Kukus",
                "/img/sup-ayam.jpg",
                WaktuMakan.MAKAN_MALAM, 310,
                "Protein Hewani, Energi", 12, 23);
        supAyam.tambahBahan(telur, 50);
        supAyam.tambahBahan(ayam, 30);

        MenuBalita supIkan = new MenuBalita(
                "Sup Ikan Wortel Bayam",
                "/img/sup-ikan.jpg",
                WaktuMakan.MAKAN_MALAM, 300,
                "Protein, Vitamin A", 24, 35);
        supIkan.tambahBahan(ikan, 35);
        supIkan.tambahBahan(wortel, 20);
        supIkan.tambahBahan(bayam, 15);

        MenuBalita nasiTempeMalam = new MenuBalita(
                "Nasi Tim Tempe Bayam",
                "/img/nasi-tempe-malam.jpg",
                WaktuMakan.MAKAN_MALAM, 320,
                "Protein Nabati, Zat Besi", 36, 59);
        nasiTempeMalam.tambahBahan(beras, 60);
        nasiTempeMalam.tambahBahan(tempe, 30);
        nasiTempeMalam.tambahBahan(bayam, 20);

        // MENU IBU MENYUSUI

        MenuIbuMenyusui oatmeal = new MenuIbuMenyusui(
                "Nasi Hangat, Telur Kukus & Sayur Bayam",
                "",
                WaktuMakan.SARAPAN, 480,
                "Zat Besi, Folat", 0, 24, 40.0, 90.0);
        oatmeal.tambahBahan(beras, 120);
        oatmeal.tambahBahan(telur, 55);
        oatmeal.tambahBahan(bayam, 75);
        oatmeal.tambahBahan(tempe, 40);

        MenuIbuMenyusui pepesIkan = new MenuIbuMenyusui(
                "Pepes Ikan Kembung & Sayur Bening",
                "",
                WaktuMakan.MAKAN_SIANG, 560,
                "Omega-3, Protein", 0, 24, 40.0, 90.0);
        pepesIkan.tambahBahan(beras, 150);
        pepesIkan.tambahBahan(ikan, 100);
        pepesIkan.tambahBahan(bayam, 50);

        MenuIbuMenyusui supAyamIbu = new MenuIbuMenyusui(
                "Sup Ayam Kentang & Kacang Hijau",
                "",
                WaktuMakan.MAKAN_MALAM, 510,
                "Protein, Serat", 0, 24, 40.0, 90.0);
        supAyamIbu.tambahBahan(beras, 120);
        supAyamIbu.tambahBahan(ayam, 80);
        supAyamIbu.tambahBahan(kacangHijau, 40);

        menuRepository.saveAll(List.of(
                buburAyam, nasiTelur, buburKacang,
                nasiIkan, nasiAyam, nasiTempe,
                supAyam, supIkan, nasiTempeMalam,
                oatmeal, pepesIkan, supAyamIbu
        ));
    }

    private BahanMakanan simpanBahan(String nama, KandunganGizi gizi) {
        return bahanMakananRepository.findByNamaIgnoreCase(nama)
                .orElseGet(() -> bahanMakananRepository.save(
                        new BahanMakanan(nama, gizi)
                ));
    }
}
