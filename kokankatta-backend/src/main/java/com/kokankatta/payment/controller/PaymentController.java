package com.kokankatta.payment.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.payment.dto.PaymentRecordDto;
import com.kokankatta.payment.service.PaymentService;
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
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Cash-only payment ledger endpoints (scaffold)")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/me")
    @Operation(summary = "List cash payment records for the authenticated customer")
    public ApiResponse<List<PaymentRecordDto>> getMyPayments(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Cash payments fetched", paymentService.getCustomerCashPayments(principal.getUid()));
    }
}
