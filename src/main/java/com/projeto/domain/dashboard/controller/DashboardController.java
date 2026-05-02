package com.projeto.domain.dashboard.controller;

import com.projeto.domain.dashboard.dto.DashboardDTO;
import com.projeto.domain.dashboard.dto.MonthlyTotalDTO;
import com.projeto.domain.dashboard.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) List<String> extractIds
    ) {
        return ResponseEntity.ok(
                dashboardService.buildDashboard(userDetails, extractIds)
        );
    }

    @GetMapping("/monthly")
    public ResponseEntity<List<MonthlyTotalDTO>> getMonthlyByYear(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Integer year,
            @RequestParam(required = false) List<String> extractIds
    ) {
        return ResponseEntity.ok(
                dashboardService.getMonthlyByYear(userDetails, year, extractIds)
        );
    }


}

