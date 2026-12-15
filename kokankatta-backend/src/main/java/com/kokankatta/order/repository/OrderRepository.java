package com.kokankatta.order.repository;

import com.kokankatta.order.model.Order;

import java.util.List;

public interface OrderRepository {

    List<Order> findByCustomerUid(String customerUid);

    List<Order> findByOrderDate(String isoDate);
}
