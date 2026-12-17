package com.kokankatta.order.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.order.dto.CreateOrderRequest;
import com.kokankatta.order.dto.OrderSummaryDto;
import com.kokankatta.order.dto.UpdateOrderStatusRequest;
import com.kokankatta.order.service.OrderService;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Customer and Mess Kaku daily cash meal order endpoints")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/orders/me")
    @Operation(summary = "List orders for the authenticated customer")
    public ApiResponse<List<OrderSummaryDto>> getMyOrders(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Orders fetched", orderService.getCustomerOrders(principal.getUid()));
    }

    @PostMapping("/orders")
    @Operation(summary = "Place a new cash-only meal order")
    public ApiResponse<OrderSummaryDto> placeOrder(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return ApiResponse.ok("Cash order placed", orderService.placeOrder(principal, request));
    }

    @PostMapping("/orders/{orderId}/cancel")
    @Operation(summary = "Cancel an active order before Ready stage")
    public ApiResponse<OrderSummaryDto> cancelOrder(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @PathVariable String orderId
    ) {
        return ApiResponse.ok("Order cancelled", orderService.cancelOrder(principal.getUid(), orderId));
    }

    @GetMapping("/admin/orders")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all customer orders for Mess Kaku admin")
    public ApiResponse<List<OrderSummaryDto>> getAdminOrders() {
        return ApiResponse.ok("All orders fetched", orderService.getAllOrdersForAdmin());
    }

    @PatchMapping("/admin/orders/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update order status and settle cash payment if delivered/paid")
    public ApiResponse<OrderSummaryDto> updateOrderStatus(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @PathVariable String orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return ApiResponse.ok(
                "Order status updated",
                orderService.updateOrderStatusAdmin(orderId, principal.getUid(), request)
        );
    }
}
