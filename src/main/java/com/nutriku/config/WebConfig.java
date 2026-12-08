package com.nutriku.config;

import com.nutriku.common.service.FileStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Konfigurasi Spring MVC: menyajikan berkas unggahan lewat URL /uploads/**.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final FileStorageService fileStorageService;

    /**
     * @param fileStorageService sumber lokasi folder upload
     */
    public WebConfig(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    /**
     * Memetakan /uploads/** ke folder upload di disk.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String lokasi = fileStorageService.getFolderUpload().toUri().toString();
        if (!lokasi.endsWith("/")) {
            lokasi = lokasi + "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(lokasi);
    }
}
