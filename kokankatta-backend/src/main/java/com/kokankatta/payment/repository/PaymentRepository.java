package com.kokankatta.payment.repository;

import com.kokankatta.payment.model.CashPayment;

import java.util.List;

public interface PaymentRepository {

    List<CashPayment> findByCustomerUid(String customerUid);

    void save(CashPayment payment);
}
