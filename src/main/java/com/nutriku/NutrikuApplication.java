package com.nutriku;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Titik masuk aplikasi Nutriku.
 */
@SpringBootApplication
public class NutrikuApplication {

    /**
     * Menjalankan aplikasi Spring Boot.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        SpringApplication.run(NutrikuApplication.class, args);
    }
}
