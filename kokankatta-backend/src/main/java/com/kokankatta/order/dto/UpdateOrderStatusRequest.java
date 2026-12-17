package com.kokankatta.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderStatusRequest {

    @NotBlank(message = "Order status is required")
    @Pattern(
            regexp = "^(PENDING|CONFIRMED|PREPARING|READY|DELIVERED|CANCELLED)$",
            message = "Invalid order status"
    )
    private String orderStatus;

    @Pattern(regexp = "^(PENDING|PAID)?$", message = "Payment status must be PENDING or PAID")
    private String paymentStatus;
}
