package com.kokankatta.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlan {

    private String id;
    private String name;
    private String mealCoverage;
    private int durationDays;
    private int totalMeals;
    private double priceInr;
    private String badge;
    private String description;
    private List<String> features;
    private boolean active;
}
