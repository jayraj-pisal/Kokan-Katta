package com.kokankatta.report.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.report.dto.AdminDashboardResponse;
import com.kokankatta.report.service.ReportService;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard & Reports", description = "Role-restricted Mess Kaku administration APIs")
public class AdminDashboardController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get Admin dashboard overview (ADMIN role required)")
    public ApiResponse<AdminDashboardResponse> getDashboard(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Admin dashboard loaded", reportService.getAdminDashboard(principal.getUid()));
    }
}
