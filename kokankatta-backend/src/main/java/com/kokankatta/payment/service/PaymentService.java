package com.kokankatta.payment.service;

import com.kokankatta.order.model.Order;
import com.kokankatta.order.repository.OrderRepository;
import com.kokankatta.payment.dto.CashPaymentsSummaryDto;
import com.kokankatta.payment.dto.PaymentRecordDto;
import com.kokankatta.payment.model.CashPayment;
import com.kokankatta.payment.repository.PaymentRepository;
import com.kokankatta.subscription.model.Subscription;
import com.kokankatta.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final SubscriptionRepository subscriptionRepository;

    public List<PaymentRecordDto> getCustomerCashPayments(String customerUid) {
        return paymentRepository.findByCustomerUid(customerUid).stream()
                .map(this::toDto)
                .toList();
    }

    public CashPaymentsSummaryDto getCustomerPaymentsSummary(String customerUid) {
        List<PaymentRecordDto> payments = getCustomerCashPayments(customerUid);
        List<Order> unpaidOrders = orderRepository.findByCustomerUid(customerUid).stream()
                .filter(o -> !"CANCELLED".equalsIgnoreCase(o.getOrderStatus()))
                .filter(o -> !"PAID".equalsIgnoreCase(o.getPaymentStatus()))
                .toList();
        List<Subscription> unpaidSubs = subscriptionRepository.findByCustomerUid(customerUid).stream()
                .filter(s -> !"EXPIRED".equalsIgnoreCase(s.getStatus()))
                .filter(s -> !"PAID".equalsIgnoreCase(s.getPaymentStatus()))
                .toList();

        double pendingTotal = unpaidOrders.stream().mapToDouble(Order::getTotalAmountInr).sum()
                + unpaidSubs.stream().mapToDouble(Subscription::getPriceInr).sum();

        String description;
        if (!unpaidOrders.isEmpty()) {
            Order latest = unpaidOrders.get(0);
            String num = latest.getOrderNumber() != null ? latest.getOrderNumber() : latest.getId();
            description = "Due for Order " + num + " (" + latest.getOrderDate() + ")";
        } else if (!unpaidSubs.isEmpty()) {
            Subscription sub = unpaidSubs.get(0);
            description = "Due for " + sub.getPlanName() + " at Mess Counter";
        } else {
            description = "All cash dues cleared";
        }

        return CashPaymentsSummaryDto.builder()
                .pendingBalanceInr(pendingTotal)
                .pendingDescription(description)
                .payments(payments)
                .build();
    }

    private PaymentRecordDto toDto(CashPayment p) {
        return PaymentRecordDto.builder()
                .id(p.getId())
                .receiptNumber(p.getReceiptNumber() != null ? p.getReceiptNumber() : p.getId())
                .referenceType(p.getReferenceType())
                .referenceId(p.getReferenceId())
                .title(p.getTitle() != null ? p.getTitle() : ("SUBSCRIPTION".equals(p.getReferenceType()) ? "Monthly Mess Plan" : "Meal Order"))
                .paymentLocation(p.getPaymentLocation() != null ? p.getPaymentLocation() : "Cash at Mess")
                .amountInr(p.getAmountInr())
                .paymentMode(p.getPaymentMode())
                .status(p.getStatus())
                .paidAt(p.getPaidAt())
                .build();
    }
}
