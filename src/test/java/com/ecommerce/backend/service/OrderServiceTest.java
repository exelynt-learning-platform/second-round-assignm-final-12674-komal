package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void testCreateOrder() {

        Order order = new Order();
        order.setTotalPrice(1000);
        order.setPaymentStatus(PaymentStatus.PENDING);

        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order result = orderRepository.save(order);

        assertEquals(1000, result.getTotalPrice());
        assertEquals(PaymentStatus.PENDING, result.getPaymentStatus());
    }
}