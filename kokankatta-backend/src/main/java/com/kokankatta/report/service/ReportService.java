package com.kokankatta.report.service;

import com.kokankatta.common.util.DateTimeUtils;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.order.model.Order;
import com.kokankatta.order.repository.OrderRepository;
import com.kokankatta.report.dto.AdminDashboardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final OrderRepository orderRepository;
    private final FirestoreService firestoreService;

    public AdminDashboardResponse getAdminDashboard(String adminUid) {
        String today = DateTimeUtils.todayIsoString();
        boolean connected = firestoreService.isAvailable();

        List<Order> todayOrders = connected ? orderRepository.findByOrderDate(today) : List.of();
        int pendingCashCount = (int) todayOrders.stream()
                .filter(o -> "PENDING".equalsIgnoreCase(o.getPaymentStatus()))
                .count();
        double todayTotal = todayOrders.stream()
                .mapToDouble(Order::getTotalAmountInr)
                .sum();

        return AdminDashboardResponse.builder()
                .date(today)
                .adminUid(adminUid)
                .firestoreConnected(connected)
                .todayOrdersCount(todayOrders.size())
                .pendingCashOrdersCount(pendingCashCount)
                .todayEstimatedCashInr(todayTotal)
                .messTagline("कोकणची चव, घराची आठवण!")
                .build();
    }
}
