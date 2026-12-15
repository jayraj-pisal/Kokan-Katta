package com.kokankatta.payment.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PaymentRecordDto {

    private final String id;
    private final String referenceType;
    private final String referenceId;
    private final double amountInr;
    private final String paymentMode;
    private final String status;
    private final String paidAt;
}
