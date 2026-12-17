package com.kokankatta.order.repository;

import com.kokankatta.order.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    List<Order> findByCustomerUid(String customerUid);

    List<Order> findByOrderDate(String isoDate);

    List<Order> findAllOrders();

    Optional<Order> findById(String orderId);

    void save(Order order);
}
