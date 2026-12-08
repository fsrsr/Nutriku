package com.nutriku.common.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Menampilkan halaman publik (landing).
 */
@Controller
public class HomeController {

    /**
     * Halaman landing Nutriku.
     *
     * @return template public/landing
     */
    @GetMapping("/")
    public String landing() {
        return "public/landing";
    }
}
