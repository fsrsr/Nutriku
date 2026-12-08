package com.nutriku;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Memastikan konteks Spring bisa dimuat dengan profil test (H2).
 */
@SpringBootTest
@ActiveProfiles("test")
class NutrikuApplicationTests {

    @Test
    void konteksBerhasilDimuat() {
        // Gagal otomatis jika ada bean atau konfigurasi yang rusak
    }
}
