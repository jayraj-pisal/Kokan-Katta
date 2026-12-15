package com.kokankatta.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlan {

    private String id;
    private String name;
    private String mealCoverage;
    private int durationDays;
    private double priceInr;
    private boolean active;
}
