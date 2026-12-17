package com.kokankatta.payment.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CashPaymentsSummaryDto {

    private final double pendingBalanceInr;
    private final String pendingDescription;
    private final List<PaymentRecordDto> payments;
}
