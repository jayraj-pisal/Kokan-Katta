package com.kokankatta.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {

    private String id;
    private String customerUid;
    private String planId;
    private String planName;
    private String mealCoverage;
    private String startDate;
    private String endDate;
    private int totalMeals;
    private int remainingMeals;
    private double priceInr;
    private String status;
    private String paymentMode;
    private String paymentStatus;
    private String updatedAt;
}
