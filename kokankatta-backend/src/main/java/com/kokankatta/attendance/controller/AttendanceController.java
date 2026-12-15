package com.kokankatta.attendance.controller;

import com.kokankatta.attendance.dto.AttendanceDto;
import com.kokankatta.attendance.service.AttendanceService;
import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Meal Attendance", description = "Subscription meal attendance endpoints (scaffold)")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/me")
    @Operation(summary = "List meal attendance records for the authenticated customer")
    public ApiResponse<List<AttendanceDto>> getMyAttendance(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Meal attendance fetched", attendanceService.getCustomerAttendance(principal.getUid()));
    }
}
