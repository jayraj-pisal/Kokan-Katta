package com.kokankatta.order.service;

import com.kokankatta.order.dto.OrderSummaryDto;
import com.kokankatta.order.model.Order;
import com.kokankatta.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public List<OrderSummaryDto> getCustomerOrders(String customerUid) {
        return orderRepository.findByCustomerUid(customerUid).stream()
                .map(this::toSummary)
                .toList();
    }

    private OrderSummaryDto toSummary(Order order) {
        return OrderSummaryDto.builder()
                .id(order.getId())
                .orderDate(order.getOrderDate())
                .mealSlot(order.getMealSlot())
                .totalAmountInr(order.getTotalAmountInr())
                .paymentMode(order.getPaymentMode())
                .paymentStatus(order.getPaymentStatus())
                .orderStatus(order.getOrderStatus())
                .build();
    }
}
