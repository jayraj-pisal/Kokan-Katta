package com.kokankatta.subscription.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.security.FirebaseUserPrincipal;
import com.kokankatta.subscription.dto.CreateSubscriptionRequest;
import com.kokankatta.subscription.dto.SubscriptionDto;
import com.kokankatta.subscription.dto.SubscriptionPlanDto;
import com.kokankatta.subscription.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Subscriptions", description = "Monthly mess subscription plans and customer passes")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/subscriptions/plans")
    @Operation(summary = "List active monthly mess subscription plans")
    public ApiResponse<List<SubscriptionPlanDto>> getActivePlans() {
        return ApiResponse.ok("Subscription plans fetched", subscriptionService.getActivePlans());
    }

    @GetMapping("/subscriptions/me")
    @Operation(summary = "Get active or latest subscription for the authenticated customer")
    public ApiResponse<SubscriptionDto> getMySubscription(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Subscription fetched", subscriptionService.getMySubscription(principal.getUid()));
    }

    @PostMapping("/subscriptions/subscribe")
    @Operation(summary = "Subscribe to a monthly cash mess plan")
    public ApiResponse<SubscriptionDto> subscribe(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @Valid @RequestBody CreateSubscriptionRequest request
    ) {
        return ApiResponse.ok("Subscription created", subscriptionService.subscribe(principal, request));
    }

    @PostMapping("/admin/subscriptions/{subscriptionId}/mark-paid")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Confirm cash receipt and mark customer subscription as PAID")
    public ApiResponse<SubscriptionDto> markCashPaid(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @PathVariable String subscriptionId
    ) {
        return ApiResponse.ok(
                "Subscription cash payment recorded",
                subscriptionService.markCashPaid(subscriptionId, principal.getUid())
        );
    }
}
