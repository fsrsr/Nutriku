package com.nutriku.nutrisi;

import com.nutriku.nutrisi.entity.BahanMakanan;
import com.nutriku.nutrisi.entity.KandunganGizi;
import com.nutriku.nutrisi.entity.Makanan;
import com.nutriku.nutrisi.repository.BahanMakananRepository;
import com.nutriku.nutrisi.repository.MakananRepository;
import com.nutriku.nutrisi.service.SeederNutrisi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeederNutrisiTest {

    @Mock
    private BahanMakananRepository bahanRepository;

    @Mock
    private MakananRepository makananRepository;

    private final Map<String, BahanMakanan> bahanTersimpan = new HashMap<>();
    private final Map<String, Makanan> makananTersimpan = new HashMap<>();
    private SeederNutrisi seeder;

    @BeforeEach
    void setUp() {
        seeder = new SeederNutrisi(bahanRepository, makananRepository);

        when(bahanRepository.findByNamaIgnoreCase(anyString()))
                .thenAnswer(invocation -> Optional.ofNullable(
                        bahanTersimpan.get(key(invocation.getArgument(0, String.class)))));
        when(bahanRepository.save(any(BahanMakanan.class)))
                .thenAnswer(invocation -> {
                    BahanMakanan bahan = invocation.getArgument(0);
                    bahanTersimpan.put(key(bahan.getNama()), bahan);
                    return bahan;
                });

        when(makananRepository.findByNamaIgnoreCase(anyString()))
                .thenAnswer(invocation -> Optional.ofNullable(
                        makananTersimpan.get(key(invocation.getArgument(0, String.class)))));
        when(makananRepository.save(any(Makanan.class)))
                .thenAnswer(invocation -> {
                    Makanan makanan = invocation.getArgument(0);
                    makananTersimpan.put(key(makanan.getNama()), makanan);
                    return makanan;
                });
    }

    @Test
    void mengisiSembilanBahanDanEmpatPresetSaatDatabaseKosong() {
        seeder.run(null);
        assertEquals(9, bahanTersimpan.size());
        assertEquals(4, makananTersimpan.size());
    }

    @Test
    void melengkapiBahanYangSudahAdaTanpaMenimpaAtauMenduplikasi() {
        BahanMakanan beras = new BahanMakanan(
                "Beras Putih", new KandunganGizi(6.8, 78.9, 0.7, 0, 0, 6, 0.8));
        bahanTersimpan.put(key("Beras Putih"), beras);

        seeder.run(null);

        assertEquals(9, bahanTersimpan.size());
        assertEquals(4, makananTersimpan.size());
        assertSame(beras, bahanTersimpan.get(key("Beras Putih")));
        verify(bahanRepository, times(8)).save(any(BahanMakanan.class));
    }

    @Test
    void dijalankanBerulangTidakMembuatDuplikasi() {
        seeder.run(null);
        seeder.run(null);

        assertEquals(9, bahanTersimpan.size());
        assertEquals(4, makananTersimpan.size());
        verify(bahanRepository, times(9)).save(any(BahanMakanan.class));
        verify(makananRepository, times(4)).save(any(Makanan.class));
    }

    private static String key(String value) {
        return value.toLowerCase(java.util.Locale.ROOT);
    }
}
