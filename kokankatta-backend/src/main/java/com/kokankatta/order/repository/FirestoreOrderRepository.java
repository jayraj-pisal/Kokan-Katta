package com.kokankatta.order.repository;

import com.google.cloud.firestore.Query;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.order.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FirestoreOrderRepository implements OrderRepository {

    private final FirestoreService firestoreService;

    @Override
    public List<Order> findByCustomerUid(String customerUid) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.ORDERS)
                .whereEqualTo("customerUid", customerUid);
        return firestoreService.query(query, Order.class).stream()
                .sorted(Comparator.comparing(Order::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public List<Order> findByOrderDate(String isoDate) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.ORDERS)
                .whereEqualTo("orderDate", isoDate);
        return firestoreService.query(query, Order.class);
    }

    @Override
    public List<Order> findAllOrders() {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        return firestoreService.query(
                        firestoreService.collection(FirestoreCollections.ORDERS),
                        Order.class
                ).stream()
                .sorted(Comparator.comparing(Order::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public Optional<Order> findById(String orderId) {
        if (!firestoreService.isAvailable()) {
            return Optional.empty();
        }
        return firestoreService.findById(FirestoreCollections.ORDERS, orderId, Order.class);
    }

    @Override
    public void save(Order order) {
        firestoreService.save(FirestoreCollections.ORDERS, order.getId(), order);
    }
}
