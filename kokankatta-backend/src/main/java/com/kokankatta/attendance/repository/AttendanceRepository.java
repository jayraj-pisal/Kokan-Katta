package com.kokankatta.attendance.repository;

import com.kokankatta.attendance.model.MealAttendance;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository {

    List<MealAttendance> findByCustomerUid(String customerUid);

    Optional<MealAttendance> findById(String attendanceId);

    void save(MealAttendance attendance);

    void delete(String attendanceId);
}
