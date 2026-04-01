package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.Order;
import com.ecommerce.backend.entity.PaymentStatus;
import com.ecommerce.backend.repository.OrderRepository;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PaymentService {

    @Value("${stripe.secret.key}")
    private String secretKey;

    @Autowired
    private OrderRepository orderRepository;

    //  Create Payment
    public String createPayment(Long orderId) throws Exception {

        // Set Stripe API Key
        Stripe.apiKey = secretKey;

        // Fetch Order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Create PaymentIntent
        Map<String, Object> params = new HashMap<>();
        params.put("amount", (long) (order.getTotalPrice() * 100)); // convert to paisa
        params.put("currency", "inr");
        params.put("payment_method_types", List.of("card"));

        PaymentIntent paymentIntent = PaymentIntent.create(params);

        // Save PaymentIntent ID in Order
        order.setPaymentIntentId(paymentIntent.getId());
        order.setPaymentStatus(PaymentStatus.PENDING);
        orderRepository.save(order);

        return paymentIntent.getClientSecret();
    }

    //  Handle Payment Success
    public void handlePaymentSuccess(String paymentIntentId) {

        Order order = orderRepository
                .findByPaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);
    }

    //  Handle Payment Failure
    public void handlePaymentFailure(String paymentIntentId) {

        Order order = orderRepository
                .findByPaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentStatus(PaymentStatus.FAILED);
        orderRepository.save(order);
    }
}