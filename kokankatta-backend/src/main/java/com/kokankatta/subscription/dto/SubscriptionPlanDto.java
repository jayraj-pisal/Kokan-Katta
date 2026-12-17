package com.kokankatta.subscription.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class SubscriptionPlanDto {

    private final String id;
    private final String name;
    private final String mealCoverage;
    private final int durationDays;
    private final int totalMeals;
    private final double priceInr;
    private final String badge;
    private final String description;
    private final List<String> features;
}
