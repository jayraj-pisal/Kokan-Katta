package com.kokankatta.payment.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashPayment {

    private String id;
    private String receiptNumber;
    private String customerUid;
    private String referenceType;
    private String referenceId;
    private String title;
    private String paymentLocation;
    private double amountInr;
    private String paymentMode;
    private String status;
    private String collectedByUid;
    private String paidAt;
}
