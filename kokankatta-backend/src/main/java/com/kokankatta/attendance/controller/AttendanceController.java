package com.kokankatta.attendance.controller;

import com.kokankatta.attendance.dto.AttendanceDto;
import com.kokankatta.attendance.dto.ScanMealQrRequest;
import com.kokankatta.attendance.dto.SkipMealRequest;
import com.kokankatta.attendance.service.AttendanceService;
import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Meal Attendance", description = "Subscription meal attendance, skip, and QR check-in endpoints")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/me")
    @Operation(summary = "List meal attendance records for the authenticated customer")
    public ApiResponse<List<AttendanceDto>> getMyAttendance(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Meal attendance fetched", attendanceService.getCustomerAttendance(principal.getUid()));
    }

    @PostMapping("/skip")
    @Operation(summary = "Skip or restore an upcoming meal slot on the attendance calendar")
    public ApiResponse<AttendanceDto> skipMeal(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @Valid @RequestBody SkipMealRequest request
    ) {
        return ApiResponse.ok("Attendance updated", attendanceService.skipOrRestoreMeal(principal.getUid(), request));
    }

    @PostMapping("/scan")
    @Operation(summary = "Verify Mess Kaku QR code and mark today's meal as consumed")
    public ApiResponse<AttendanceDto> scanMealQr(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @Valid @RequestBody ScanMealQrRequest request
    ) {
        return ApiResponse.ok("Meal check-in recorded", attendanceService.scanMealQr(principal.getUid(), request));
    }
}
