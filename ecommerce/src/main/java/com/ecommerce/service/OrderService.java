package com.ecommerce.service;

import com.ecommerce.entity.Order;

import java.util.List;

public interface OrderService {
    Order placeOrder(String email);
    List<Order> getUserOrders(String email);
    Order getOrderById(String email, Long orderId);
    Order updateOrderStatus(Long orderId, String status);
}
