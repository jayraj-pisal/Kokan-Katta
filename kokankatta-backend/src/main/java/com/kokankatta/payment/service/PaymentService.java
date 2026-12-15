package com.kokankatta.payment.service;

import com.kokankatta.payment.dto.PaymentRecordDto;
import com.kokankatta.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public List<PaymentRecordDto> getCustomerCashPayments(String customerUid) {
        return paymentRepository.findByCustomerUid(customerUid).stream()
                .map(p -> PaymentRecordDto.builder()
                        .id(p.getId())
                        .referenceType(p.getReferenceType())
                        .referenceId(p.getReferenceId())
                        .amountInr(p.getAmountInr())
                        .paymentMode(p.getPaymentMode())
                        .status(p.getStatus())
                        .paidAt(p.getPaidAt())
                        .build())
                .toList();
    }
}
