package com.kokankatta.subscription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSubscriptionRequest {

    @NotBlank(message = "Subscription plan ID is required")
    private String planId;

    @Pattern(regexp = "^(\\d{4}-\\d{2}-\\d{2})?$", message = "Start date must be YYYY-MM-DD")
    private String startDate;
}
