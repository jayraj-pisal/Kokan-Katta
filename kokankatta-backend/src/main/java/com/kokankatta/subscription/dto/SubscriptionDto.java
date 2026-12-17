package com.kokankatta.subscription.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubscriptionDto {

    private final String id;
    private final String customerUid;
    private final String planId;
    private final String planName;
    private final String mealCoverage;
    private final String startDate;
    private final String endDate;
    private final int totalMeals;
    private final int remainingMeals;
    private final double priceInr;
    private final String status;
    private final String paymentMode;
    private final String paymentStatus;
    private final String updatedAt;
}
