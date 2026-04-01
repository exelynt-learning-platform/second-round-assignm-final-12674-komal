package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.*;

import java.util.List;
import java.util.Optional;

public interface OrderService {

    Order createOrder(User user);

    Order createOrder(User user, ShippingDetails shippingDetails);

    List<Order> getOrdersForUser(User user);

    Optional<Order> getOrderById(Long orderId, User user);

    Order updatePaymentStatus(Long orderId, PaymentStatus status);
}