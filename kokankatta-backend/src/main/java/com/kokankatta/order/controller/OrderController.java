package com.kokankatta.order.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.order.dto.OrderSummaryDto;
import com.kokankatta.order.service.OrderService;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Customer and Mess Kaku daily meal order endpoints (scaffold)")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/me")
    @Operation(summary = "List orders for the authenticated customer")
    public ApiResponse<List<OrderSummaryDto>> getMyOrders(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Orders fetched", orderService.getCustomerOrders(principal.getUid()));
    }
}
