package com.kokankatta.attendance.repository;

import com.google.cloud.firestore.Query;
import com.kokankatta.attendance.model.MealAttendance;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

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
        return firestoreService.query(query, MealAttendance.class);
    }
}
