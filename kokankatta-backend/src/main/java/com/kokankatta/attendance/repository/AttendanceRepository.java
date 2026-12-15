package com.kokankatta.attendance.repository;

import com.kokankatta.attendance.model.MealAttendance;

import java.util.List;

public interface AttendanceRepository {

    List<MealAttendance> findByCustomerUid(String customerUid);
}
