package com.kokankatta.subscription.service;

import com.kokankatta.common.constants.AppConstants;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.common.exception.AppException;
import com.kokankatta.common.exception.ErrorCode;
import com.kokankatta.common.exception.ResourceNotFoundException;
import com.kokankatta.common.util.DateTimeUtils;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.notification.service.NotificationService;
import com.kokankatta.payment.model.CashPayment;
import com.kokankatta.security.FirebaseUserPrincipal;
import com.kokankatta.subscription.dto.CreateSubscriptionRequest;
import com.kokankatta.subscription.dto.SubscriptionDto;
import com.kokankatta.subscription.dto.SubscriptionPlanDto;
import com.kokankatta.subscription.model.Subscription;
import com.kokankatta.subscription.model.SubscriptionPlan;
import com.kokankatta.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final FirestoreService firestoreService;
    private final NotificationService notificationService;

    public List<SubscriptionPlanDto> getActivePlans() {
        List<SubscriptionPlan> plans = subscriptionRepository.findActivePlans();
        if (plans.isEmpty() && firestoreService.isAvailable()) {
            plans = seedDefaultPlans();
        }
        return plans.stream().map(this::toPlanDto).toList();
    }

    public SubscriptionDto getMySubscription(String customerUid) {
        List<Subscription> subs = subscriptionRepository.findByCustomerUid(customerUid);
        if (subs.isEmpty()) {
            return null;
        }
        Subscription active = subs.stream()
                .filter(s -> "ACTIVE".equalsIgnoreCase(s.getStatus()))
                .findFirst()
                .orElse(subs.get(0));
        return toSubscriptionDto(active);
    }

    public SubscriptionDto subscribe(FirebaseUserPrincipal principal, CreateSubscriptionRequest request) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        if (subscriptionRepository.findActivePlans().isEmpty()) {
            seedDefaultPlans();
        }
        SubscriptionPlan plan = subscriptionRepository.findPlanById(request.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found: " + request.getPlanId()));

        LocalDate start = (request.getStartDate() != null && !request.getStartDate().isBlank())
                ? LocalDate.parse(request.getStartDate())
                : DateTimeUtils.todayIst();
        LocalDate end = start.plusDays(Math.max(1, plan.getDurationDays()) - 1L);
        String now = Instant.now().toString();
        String subId = "sub-" + UUID.randomUUID().toString().substring(0, 8);

        Subscription subscription = Subscription.builder()
                .id(subId)
                .customerUid(principal.getUid())
                .planId(plan.getId())
                .planName(plan.getName())
                .mealCoverage(plan.getMealCoverage())
                .startDate(start.toString())
                .endDate(end.toString())
                .totalMeals(plan.getTotalMeals())
                .remainingMeals(plan.getTotalMeals())
                .priceInr(plan.getPriceInr())
                .status("ACTIVE")
                .paymentMode(AppConstants.PAYMENT_MODE_CASH)
                .paymentStatus("PENDING")
                .updatedAt(now)
                .build();

        subscriptionRepository.saveSubscriptionWithProfileLink(subscription, principal.getUid());

        notificationService.notifyUser(
                principal.getUid(),
                "Subscription Requested",
                plan.getName() + " (₹" + (int) plan.getPriceInr() + " Cash) is ready. Pay cash to Mess Kaku at the counter.",
                "SUBSCRIPTION",
                Map.of("subscriptionId", subId)
        );

        return toSubscriptionDto(subscription);
    }

    public SubscriptionDto markCashPaid(String subscriptionId, String adminUid) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + subscriptionId));

        if ("PAID".equalsIgnoreCase(sub.getPaymentStatus())) {
            return toSubscriptionDto(sub);
        }

        String now = Instant.now().toString();
        sub.setPaymentStatus("PAID");
        sub.setStatus("ACTIVE");
        sub.setUpdatedAt(now);

        String paymentId = "pay-" + UUID.randomUUID().toString().substring(0, 8);
        String receiptNumber = "RCP-" + (1000 + Math.abs(paymentId.hashCode()) % 9000);

        CashPayment payment = CashPayment.builder()
                .id(paymentId)
                .receiptNumber(receiptNumber)
                .customerUid(sub.getCustomerUid())
                .referenceType("SUBSCRIPTION")
                .referenceId(sub.getId())
                .title(sub.getPlanName())
                .paymentLocation("Cash at Mess")
                .amountInr(sub.getPriceInr())
                .paymentMode(AppConstants.PAYMENT_MODE_CASH)
                .status("PAID")
                .collectedByUid(adminUid)
                .paidAt(now)
                .build();

        firestoreService.runBatch(batch -> {
            batch.set(firestoreService.document(FirestoreCollections.SUBSCRIPTIONS, sub.getId()), sub);
            batch.set(firestoreService.document(FirestoreCollections.PAYMENTS, payment.getId()), payment);
        });

        notificationService.notifyUser(
                sub.getCustomerUid(),
                "Cash Receipt " + receiptNumber,
                "₹" + (int) sub.getPriceInr() + " cash received for " + sub.getPlanName() + ".",
                "SUBSCRIPTION",
                Map.of("subscriptionId", sub.getId(), "receiptNumber", receiptNumber)
        );

        return toSubscriptionDto(sub);
    }

    private List<SubscriptionPlan> seedDefaultPlans() {
        List<SubscriptionPlan> plans = List.of(
                SubscriptionPlan.builder()
                        .id("plan-lunch-dinner")
                        .name("Lunch + Dinner Plan")
                        .mealCoverage("LUNCH_AND_DINNER")
                        .durationDays(30)
                        .totalMeals(60)
                        .priceInr(3200)
                        .badge("Most Popular")
                        .description("Save ₹640/month with Mess Kaku's complete lunch & dinner monthly dabba pass.")
                        .features(List.of(
                                "30 Homemade Lunch + 30 Dinner Thalis",
                                "Sunday Konkan Special Sweet included",
                                "Carry forward up to 4 skipped meals"
                        ))
                        .active(true)
                        .build(),
                SubscriptionPlan.builder()
                        .id("plan-lunch-only")
                        .name("Lunch-Only Plan")
                        .mealCoverage("LUNCH_ONLY")
                        .durationDays(30)
                        .totalMeals(30)
                        .priceInr(1750)
                        .description("Daily afternoon thali (12:00 PM – 2:00 PM) with bhakri, rice, bhaji & solkadhi.")
                        .features(List.of(
                                "30 Homemade Lunch Thalis",
                                "Valid 12:00 PM – 2:00 PM daily"
                        ))
                        .active(true)
                        .build(),
                SubscriptionPlan.builder()
                        .id("plan-dinner-only")
                        .name("Dinner-Only Plan")
                        .mealCoverage("DINNER_ONLY")
                        .durationDays(30)
                        .totalMeals(30)
                        .priceInr(1750)
                        .description("Light, homely evening meal (7:30 PM – 9:30 PM) with varan bhaat, chapati & sabzi.")
                        .features(List.of(
                                "30 Homemade Dinner Thalis",
                                "Valid 7:30 PM – 9:30 PM daily"
                        ))
                        .active(true)
                        .build()
        );
        plans.forEach(subscriptionRepository::savePlan);
        return plans;
    }

    private SubscriptionPlanDto toPlanDto(SubscriptionPlan plan) {
        return SubscriptionPlanDto.builder()
                .id(plan.getId())
                .name(plan.getName())
                .mealCoverage(plan.getMealCoverage())
                .durationDays(plan.getDurationDays())
                .totalMeals(plan.getTotalMeals())
                .priceInr(plan.getPriceInr())
                .badge(plan.getBadge())
                .description(plan.getDescription())
                .features(plan.getFeatures() != null ? plan.getFeatures() : List.of())
                .build();
    }

    private SubscriptionDto toSubscriptionDto(Subscription sub) {
        return SubscriptionDto.builder()
                .id(sub.getId())
                .customerUid(sub.getCustomerUid())
                .planId(sub.getPlanId())
                .planName(sub.getPlanName())
                .mealCoverage(sub.getMealCoverage())
                .startDate(sub.getStartDate())
                .endDate(sub.getEndDate())
                .totalMeals(sub.getTotalMeals())
                .remainingMeals(sub.getRemainingMeals())
                .priceInr(sub.getPriceInr())
                .status(sub.getStatus())
                .paymentMode(sub.getPaymentMode())
                .paymentStatus(sub.getPaymentStatus())
                .updatedAt(sub.getUpdatedAt())
                .build();
    }
}
