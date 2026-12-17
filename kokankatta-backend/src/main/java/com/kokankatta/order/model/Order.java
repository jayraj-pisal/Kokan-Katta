package com.kokankatta.order.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private String id;
    private String orderNumber;
    private String customerUid;
    private String customerName;
    private String customerPhone;
    private String orderDate;
    private String mealSlot;
    private List<OrderLineItem> items;
    private double totalAmountInr;
    private String paymentMode;
    private String paymentStatus;
    private String orderStatus;
    private String notes;
    private String estimatedReadyTime;
    private String createdAt;
    private String updatedAt;
    private String confirmedAt;
    private String preparingAt;
    private String readyAt;
    private String deliveredAt;
    private String cancelledAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderLineItem {
        private String foodItemId;
        private String name;
        private int quantity;
        private double unitPriceInr;
    }
}
