package com.kokankatta.subscription.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.subscription.dto.SubscriptionPlanDto;
import com.kokankatta.subscription.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions", description = "Monthly mess subscription plans (scaffold)")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/plans")
    @Operation(summary = "List active monthly mess subscription plans")
    public ApiResponse<List<SubscriptionPlanDto>> getActivePlans() {
        return ApiResponse.ok("Subscription plans fetched", subscriptionService.getActivePlans());
    }
}
