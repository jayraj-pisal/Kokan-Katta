package com.kokankatta.attendance.service;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.kokankatta.attendance.dto.AttendanceDto;
import com.kokankatta.attendance.dto.ScanMealQrRequest;
import com.kokankatta.attendance.dto.SkipMealRequest;
import com.kokankatta.attendance.model.MealAttendance;
import com.kokankatta.attendance.repository.AttendanceRepository;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.common.exception.AppException;
import com.kokankatta.common.exception.ErrorCode;
import com.kokankatta.common.util.DateTimeUtils;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.subscription.model.Subscription;
import com.kokankatta.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final FirestoreService firestoreService;

    public List<AttendanceDto> getCustomerAttendance(String customerUid) {
        return attendanceRepository.findByCustomerUid(customerUid).stream()
                .map(this::toDto)
                .toList();
    }

    public AttendanceDto skipOrRestoreMeal(String customerUid, SkipMealRequest request) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        Subscription active = getActiveSubscriptionOrThrow(customerUid);
        String attendanceId = active.getId() + "_" + request.getMealDate() + "_" + request.getMealSlot();

        if (!request.isSkip()) {
            attendanceRepository.findById(attendanceId).ifPresent(existing -> {
                if ("SKIPPED".equalsIgnoreCase(existing.getStatus())) {
                    attendanceRepository.delete(attendanceId);
                }
            });
            return AttendanceDto.builder()
                    .id(attendanceId)
                    .mealDate(request.getMealDate())
                    .mealSlot(request.getMealSlot())
                    .status("UPCOMING")
                    .build();
        }

        MealAttendance existing = attendanceRepository.findById(attendanceId).orElse(null);
        if (existing != null && "CONSUMED".equalsIgnoreCase(existing.getStatus())) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Meal already consumed for this slot");
        }

        MealAttendance attendance = MealAttendance.builder()
                .id(attendanceId)
                .customerUid(customerUid)
                .subscriptionId(active.getId())
                .mealDate(request.getMealDate())
                .mealSlot(request.getMealSlot())
                .status("SKIPPED")
                .markedByUid(customerUid)
                .markedAt(Instant.now().toString())
                .build();

        attendanceRepository.save(attendance);
        return toDto(attendance);
    }

    public AttendanceDto scanMealQr(String customerUid, ScanMealQrRequest request) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        String payload = request.getQrPayload().trim();
        if (!payload.startsWith("KOKANKATTA")) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Invalid KokanKatta mess QR code");
        }

        String slot = request.getMealSlot();
        if (slot == null || slot.isBlank()) {
            if (payload.contains("DINNER")) {
                slot = "DINNER";
            } else if (payload.contains("LUNCH")) {
                slot = "LUNCH";
            } else {
                int hour = LocalTime.now(ZoneId.of("Asia/Kolkata")).getHour();
                slot = hour >= 16 ? "DINNER" : "LUNCH";
            }
        }
        final String resolvedSlot = slot;
        final String today = DateTimeUtils.todayIsoString();
        Subscription active = getActiveSubscriptionOrThrow(customerUid);
        String attendanceId = active.getId() + "_" + today + "_" + resolvedSlot;

        return firestoreService.runTransaction(transaction -> {
            DocumentReference subRef = firestoreService.document(FirestoreCollections.SUBSCRIPTIONS, active.getId());
            DocumentReference attRef = firestoreService.document(FirestoreCollections.MEAL_ATTENDANCE, attendanceId);

            DocumentSnapshot subSnap = firestoreService.await(transaction.get(subRef));
            DocumentSnapshot attSnap = firestoreService.await(transaction.get(attRef));

            if (!subSnap.exists()) {
                throw new AppException(ErrorCode.NOT_FOUND, "Active subscription not found");
            }
            Subscription sub = subSnap.toObject(Subscription.class);
            if (sub == null || sub.getRemainingMeals() <= 0) {
                throw new AppException(ErrorCode.BAD_REQUEST, "No remaining meals left in your pass");
            }
            if (attSnap.exists()) {
                MealAttendance existing = attSnap.toObject(MealAttendance.class);
                if (existing != null && "CONSUMED".equalsIgnoreCase(existing.getStatus())) {
                    throw new AppException(ErrorCode.BAD_REQUEST, "Meal already checked in for " + resolvedSlot + " today");
                }
            }

            String now = Instant.now().toString();
            MealAttendance marked = MealAttendance.builder()
                    .id(attendanceId)
                    .customerUid(customerUid)
                    .subscriptionId(sub.getId())
                    .mealDate(today)
                    .mealSlot(resolvedSlot)
                    .status("CONSUMED")
                    .markedByUid(customerUid)
                    .markedAt(now)
                    .build();

            sub.setRemainingMeals(sub.getRemainingMeals() - 1);
            sub.setUpdatedAt(now);

            transaction.set(attRef, marked);
            transaction.set(subRef, sub);
            return toDto(marked);
        });
    }

    private Subscription getActiveSubscriptionOrThrow(String customerUid) {
        return subscriptionRepository.findByCustomerUid(customerUid).stream()
                .filter(s -> "ACTIVE".equalsIgnoreCase(s.getStatus()))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND, "No active monthly subscription found"));
    }

    private AttendanceDto toDto(MealAttendance item) {
        return AttendanceDto.builder()
                .id(item.getId())
                .mealDate(item.getMealDate())
                .mealSlot(item.getMealSlot())
                .status(item.getStatus())
                .build();
    }
}
