package com.kokankatta.attendance.service;

import com.kokankatta.attendance.dto.AttendanceDto;
import com.kokankatta.attendance.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public List<AttendanceDto> getCustomerAttendance(String customerUid) {
        return attendanceRepository.findByCustomerUid(customerUid).stream()
                .map(item -> AttendanceDto.builder()
                        .id(item.getId())
                        .mealDate(item.getMealDate())
                        .mealSlot(item.getMealSlot())
                        .status(item.getStatus())
                        .build())
                .toList();
    }
}
