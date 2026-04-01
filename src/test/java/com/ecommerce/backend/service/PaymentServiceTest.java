package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void testPaymentSuccess() {

        Order order = new Order();
        order.setPaymentIntentId("pi_123");
        order.setPaymentStatus(PaymentStatus.PENDING);

        when(orderRepository.findByPaymentIntentId("pi_123"))
                .thenReturn(Optional.of(order));

        paymentService.handlePaymentSuccess("pi_123");

        assertEquals(PaymentStatus.PAID, order.getPaymentStatus());
    }
}