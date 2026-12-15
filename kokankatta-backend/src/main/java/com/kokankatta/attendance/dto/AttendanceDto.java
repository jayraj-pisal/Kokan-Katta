package com.kokankatta.attendance.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AttendanceDto {

    private final String id;
    private final String mealDate;
    private final String mealSlot;
    private final String status;
}
