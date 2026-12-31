package com.nutriku.admin.controller;

import com.nutriku.admin.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Dashboard kader posyandu (F-13).
 */
@Controller
public class AdminDashboardController {

    private final DashboardService dashboardService;

    /**
     * @param dashboardService penyusun angka dashboard
     */
    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * @param model model halaman
     * @return template admin/dashboard
     */
    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("judulHalaman", "Dashboard Kader");
        model.addAttribute("ringkasan", dashboardService.ringkasan());
        return "admin/dashboard";
    }
}
