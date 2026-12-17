package com.kokankatta.order.dto;

import com.kokankatta.order.model.Order;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class OrderSummaryDto {

    private final String id;
    private final String orderNumber;
    private final String customerUid;
    private final String customerName;
    private final String customerPhone;
    private final String orderDate;
    private final String mealSlot;
    private final List<Order.OrderLineItem> items;
    private final double totalAmountInr;
    private final String paymentMode;
    private final String paymentStatus;
    private final String orderStatus;
    private final String notes;
    private final String estimatedReadyTime;
    private final String createdAt;
    private final String updatedAt;
    private final String confirmedAt;
    private final String preparingAt;
    private final String readyAt;
    private final String deliveredAt;
    private final String cancelledAt;
}
