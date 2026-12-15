package com.kokankatta.subscription.service;

import com.kokankatta.subscription.dto.SubscriptionPlanDto;
import com.kokankatta.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    public List<SubscriptionPlanDto> getActivePlans() {
        return subscriptionRepository.findActivePlans().stream()
                .map(plan -> SubscriptionPlanDto.builder()
                        .id(plan.getId())
                        .name(plan.getName())
                        .mealCoverage(plan.getMealCoverage())
                        .durationDays(plan.getDurationDays())
                        .priceInr(plan.getPriceInr())
                        .build())
                .toList();
    }
}
