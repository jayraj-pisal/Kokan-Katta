package com.kokankatta.order.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderSummaryDto {

    private final String id;
    private final String orderDate;
    private final String mealSlot;
    private final double totalAmountInr;
    private final String paymentMode;
    private final String paymentStatus;
    private final String orderStatus;
}
