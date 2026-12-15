package com.kokankatta.subscription.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubscriptionPlanDto {

    private final String id;
    private final String name;
    private final String mealCoverage;
    private final int durationDays;
    private final double priceInr;
}
