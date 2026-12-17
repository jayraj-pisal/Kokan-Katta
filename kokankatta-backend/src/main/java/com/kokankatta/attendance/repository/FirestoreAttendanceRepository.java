package com.kokankatta.attendance.repository;

import com.google.cloud.firestore.Query;
import com.kokankatta.attendance.model.MealAttendance;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FirestoreAttendanceRepository implements AttendanceRepository {

    private final FirestoreService firestoreService;

    @Override
    public List<MealAttendance> findByCustomerUid(String customerUid) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.MEAL_ATTENDANCE)
                .whereEqualTo("customerUid", customerUid);
        return firestoreService.query(query, MealAttendance.class).stream()
                .sorted(Comparator.comparing(MealAttendance::getMealDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public Optional<MealAttendance> findById(String attendanceId) {
        if (!firestoreService.isAvailable()) {
            return Optional.empty();
        }
        return firestoreService.findById(FirestoreCollections.MEAL_ATTENDANCE, attendanceId, MealAttendance.class);
    }

    @Override
    public void save(MealAttendance attendance) {
        firestoreService.save(FirestoreCollections.MEAL_ATTENDANCE, attendance.getId(), attendance);
    }

    @Override
    public void delete(String attendanceId) {
        firestoreService.delete(FirestoreCollections.MEAL_ATTENDANCE, attendanceId);
    }
}
