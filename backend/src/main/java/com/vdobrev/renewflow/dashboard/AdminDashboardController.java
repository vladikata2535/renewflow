package com.vdobrev.renewflow.dashboard;

import java.time.LocalDate;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AdminDashboardController {

    private final DashboardQueryService dashboardQueryService;

    AdminDashboardController(DashboardQueryService dashboardQueryService) {
        this.dashboardQueryService = dashboardQueryService;
    }

    @GetMapping("/api/v1/admin/dashboard")
    DashboardResponse dashboard(
            @RequestParam(required = false) @Nullable LocalDate from,
            @RequestParam(required = false) @Nullable LocalDate to) {
        return dashboardQueryService.dashboard(from, to);
    }
}
