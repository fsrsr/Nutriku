package com.nutriku.menu.service;

import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.menu.entity.Menu;
import com.nutriku.menu.entity.WaktuMakan;
import com.nutriku.menu.repository.MenuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Memilih menu yang cocok untuk pengguna dan mengelompokkannya per waktu makan.
 * Kecocokan ditentukan oleh tiap menu lewat {@link Menu#cocokUntuk(KriteriaMenu)} (polymorphism).
 */
@Service
public class RekomendasiMenuService {

    private final MenuRepository menuRepository;

    /**
     * @param menuRepository akses data menu
     */
    public RekomendasiMenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    /**
     * Menyusun rekomendasi menu untuk kriteria pengguna.
     *
     * @param k kriteria pengguna
     * @return menu yang cocok per waktu makan; ketiga waktu makan selalu ada, daftarnya kosong jika tidak ada yang cocok
     */
    @Transactional(readOnly = true)
    public Map<WaktuMakan, List<Menu>> rekomendasikan(KriteriaMenu k) {
        return kelompokkan(menuRepository.cariSemuaDenganBahan(), k);
    }

    /**
     * Menyaring daftar menu dengan kriteria lalu mengelompokkannya per waktu makan.
     * Dibuat static dan tanpa database supaya mudah diuji.
     *
     * @param daftar daftar menu yang disaring
     * @param k      kriteria pengguna
     * @return menu yang cocok per waktu makan (urut sarapan, makan siang, makan malam)
     */
    public static Map<WaktuMakan, List<Menu>> kelompokkan(List<Menu> daftar, KriteriaMenu k) {
        Map<WaktuMakan, List<Menu>> hasil = new EnumMap<>(WaktuMakan.class);
        for (WaktuMakan waktu : WaktuMakan.values()) {
            hasil.put(waktu, new ArrayList<>());
        }
        for (Menu menu : daftar) {
            if (menu.cocokUntuk(k)) {
                hasil.get(menu.getWaktuMakan()).add(menu);
            }
        }
        return hasil;
    }

    /**
     * @param hasil hasil rekomendasi
     * @return true jika tidak ada satu pun menu yang cocok (untuk menampilkan pesan kosong)
     */
    public static boolean semuaKosong(Map<WaktuMakan, List<Menu>> hasil) {
        return hasil.values().stream().allMatch(List::isEmpty);
    }
}