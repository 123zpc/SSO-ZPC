package com.zpc.sso.server.controller;

import com.zpc.sso.server.service.AdminDashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminConsoleController {

    private final AdminDashboardService adminDashboardService;

    public AdminConsoleController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/dashboard")
    public AdminDashboardService.DashboardResponse dashboard() {
        return adminDashboardService.loadDashboard();
    }
}
