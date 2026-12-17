package com.kokankatta.order.service;

import com.kokankatta.common.constants.AppConstants;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.common.exception.AppException;
import com.kokankatta.common.exception.ErrorCode;
import com.kokankatta.common.exception.ResourceNotFoundException;
import com.kokankatta.common.exception.UnauthorizedException;
import com.kokankatta.common.util.DateTimeUtils;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.menu.model.FoodItem;
import com.kokankatta.menu.repository.MenuRepository;
import com.kokankatta.notification.service.NotificationService;
import com.kokankatta.order.dto.CreateOrderRequest;
import com.kokankatta.order.dto.OrderSummaryDto;
import com.kokankatta.order.dto.UpdateOrderStatusRequest;
import com.kokankatta.order.model.Order;
import com.kokankatta.order.repository.OrderRepository;
import com.kokankatta.payment.model.CashPayment;
import com.kokankatta.security.FirebaseUserPrincipal;
import com.kokankatta.user.model.UserAccount;
import com.kokankatta.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;
    private final UserRepository userRepository;
    private final FirestoreService firestoreService;
    private final NotificationService notificationService;

    public List<OrderSummaryDto> getCustomerOrders(String customerUid) {
        return orderRepository.findByCustomerUid(customerUid).stream()
                .map(this::toSummary)
                .toList();
    }

    public List<OrderSummaryDto> getAllOrdersForAdmin() {
        return orderRepository.findAllOrders().stream()
                .map(this::toSummary)
                .toList();
    }

    public OrderSummaryDto placeOrder(FirebaseUserPrincipal principal, CreateOrderRequest request) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }

        List<Order.OrderLineItem> resolvedItems = new ArrayList<>();
        double totalAmount = 0.0;

        for (CreateOrderRequest.OrderItemInput itemInput : request.getItems()) {
            FoodItem foodItem = menuRepository.findFoodItemById(itemInput.getFoodItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Dish not found: " + itemInput.getFoodItemId()));
            if (!foodItem.isAvailable()) {
                throw new AppException(ErrorCode.BAD_REQUEST, foodItem.getName() + " is currently sold out");
            }
            resolvedItems.add(Order.OrderLineItem.builder()
                    .foodItemId(foodItem.getId())
                    .name(foodItem.getName())
                    .quantity(itemInput.getQuantity())
                    .unitPriceInr(foodItem.getPriceInr())
                    .build());
            totalAmount += foodItem.getPriceInr() * itemInput.getQuantity();
        }

        UserAccount user = userRepository.findUserByUid(principal.getUid()).orElse(null);
        String customerName = user != null && user.getFullName() != null
                ? user.getFullName()
                : (principal.getDisplayName() != null ? principal.getDisplayName() : "KokanKatta Customer");
        String customerPhone = user != null ? user.getPhone() : null;

        String now = Instant.now().toString();
        String orderId = "ord-" + UUID.randomUUID().toString().substring(0, 8);
        String orderNumber = "#KK-" + (1000 + Math.abs(orderId.hashCode()) % 9000);
        String orderDate = (request.getOrderDate() != null && !request.getOrderDate().isBlank())
                ? request.getOrderDate()
                : DateTimeUtils.todayIsoString();
        String estimatedReady = "LUNCH".equals(request.getMealSlot()) ? "12:45 PM" : "08:15 PM";

        Order order = Order.builder()
                .id(orderId)
                .orderNumber(orderNumber)
                .customerUid(principal.getUid())
                .customerName(customerName)
                .customerPhone(customerPhone)
                .orderDate(orderDate)
                .mealSlot(request.getMealSlot())
                .items(resolvedItems)
                .totalAmountInr(totalAmount)
                .paymentMode(AppConstants.PAYMENT_MODE_CASH)
                .paymentStatus("PENDING")
                .orderStatus("PENDING")
                .notes(request.getNotes() != null && !request.getNotes().isBlank() ? request.getNotes().trim() : null)
                .estimatedReadyTime(estimatedReady)
                .createdAt(now)
                .updatedAt(now)
                .build();

        orderRepository.save(order);

        notificationService.notifyUser(
                principal.getUid(),
                "Order " + orderNumber + " Placed",
                "Your " + request.getMealSlot().toLowerCase() + " order (₹" + (int) totalAmount + " Cash) is sent to Mess Kaku.",
                "ORDER",
                Map.of("orderId", orderId, "orderNumber", orderNumber)
        );

        return toSummary(order);
    }

    public OrderSummaryDto cancelOrder(String customerUid, String orderId) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (!customerUid.equals(order.getCustomerUid())) {
            throw new UnauthorizedException("You can only cancel your own orders");
        }
        if ("READY".equals(order.getOrderStatus()) || "DELIVERED".equals(order.getOrderStatus()) || "CANCELLED".equals(order.getOrderStatus())) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Order cannot be cancelled once it is " + order.getOrderStatus());
        }

        String now = Instant.now().toString();
        order.setOrderStatus("CANCELLED");
        order.setCancelledAt(now);
        order.setUpdatedAt(now);
        orderRepository.save(order);

        return toSummary(order);
    }

    public OrderSummaryDto updateOrderStatusAdmin(
            String orderId,
            String adminUid,
            UpdateOrderStatusRequest request
    ) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        String now = Instant.now().toString();
        String newStatus = request.getOrderStatus();
        order.setOrderStatus(newStatus);
        order.setUpdatedAt(now);

        switch (newStatus) {
            case "CONFIRMED" -> order.setConfirmedAt(now);
            case "PREPARING" -> order.setPreparingAt(now);
            case "READY" -> order.setReadyAt(now);
            case "DELIVERED" -> order.setDeliveredAt(now);
            case "CANCELLED" -> order.setCancelledAt(now);
            default -> {
            }
        }

        boolean markPaid = "PAID".equals(request.getPaymentStatus())
                || ("DELIVERED".equals(newStatus) && !"PAID".equals(order.getPaymentStatus()));

        if (markPaid && !"PAID".equals(order.getPaymentStatus())) {
            order.setPaymentStatus("PAID");
            String paymentId = "pay-" + UUID.randomUUID().toString().substring(0, 8);
            String receiptNumber = "RCP-" + (1000 + Math.abs(paymentId.hashCode()) % 9000);
            String title = (order.getItems() != null && !order.getItems().isEmpty())
                    ? order.getItems().get(0).getName()
                    : "KokanKatta Meal Order";

            CashPayment payment = CashPayment.builder()
                    .id(paymentId)
                    .receiptNumber(receiptNumber)
                    .customerUid(order.getCustomerUid())
                    .referenceType("ORDER")
                    .referenceId(order.getId())
                    .title(title)
                    .paymentLocation("Cash on Delivery")
                    .amountInr(order.getTotalAmountInr())
                    .paymentMode(AppConstants.PAYMENT_MODE_CASH)
                    .status("PAID")
                    .collectedByUid(adminUid)
                    .paidAt(now)
                    .build();

            firestoreService.runBatch(batch -> {
                batch.set(firestoreService.document(FirestoreCollections.ORDERS, order.getId()), order);
                batch.set(firestoreService.document(FirestoreCollections.PAYMENTS, payment.getId()), payment);
            });
        } else {
            orderRepository.save(order);
        }

        notificationService.notifyUser(
                order.getCustomerUid(),
                "Order " + (order.getOrderNumber() != null ? order.getOrderNumber() : order.getId()) + " Update",
                "Your meal status is now: " + newStatus,
                "ORDER",
                Map.of("orderId", order.getId(), "orderStatus", newStatus)
        );

        return toSummary(order);
    }

    private OrderSummaryDto toSummary(Order order) {
        return OrderSummaryDto.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber() != null ? order.getOrderNumber() : order.getId())
                .customerUid(order.getCustomerUid())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .orderDate(order.getOrderDate())
                .mealSlot(order.getMealSlot())
                .items(order.getItems() != null ? order.getItems() : List.of())
                .totalAmountInr(order.getTotalAmountInr())
                .paymentMode(order.getPaymentMode())
                .paymentStatus(order.getPaymentStatus())
                .orderStatus(order.getOrderStatus())
                .notes(order.getNotes())
                .estimatedReadyTime(order.getEstimatedReadyTime())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .confirmedAt(order.getConfirmedAt())
                .preparingAt(order.getPreparingAt())
                .readyAt(order.getReadyAt())
                .deliveredAt(order.getDeliveredAt())
                .cancelledAt(order.getCancelledAt())
                .build();
    }
}
