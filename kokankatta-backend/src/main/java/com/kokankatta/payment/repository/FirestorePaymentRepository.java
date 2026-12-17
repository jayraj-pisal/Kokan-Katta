package com.kokankatta.payment.repository;

import com.google.cloud.firestore.Query;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.payment.model.CashPayment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class FirestorePaymentRepository implements PaymentRepository {

    private final FirestoreService firestoreService;

    @Override
    public List<CashPayment> findByCustomerUid(String customerUid) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.PAYMENTS)
                .whereEqualTo("customerUid", customerUid);
        return firestoreService.query(query, CashPayment.class).stream()
                .sorted(Comparator.comparing(CashPayment::getPaidAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public void save(CashPayment payment) {
        firestoreService.save(FirestoreCollections.PAYMENTS, payment.getId(), payment);
    }
}
