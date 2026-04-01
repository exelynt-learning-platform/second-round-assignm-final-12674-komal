package com.ecommerce.backend.controller;

import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.service.OrderService;
import com.ecommerce.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    // Create a new order from the user's cart
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> createOrder(Authentication authentication,
                                             @RequestBody ShippingDetails shippingDetails) {
        String email = authentication.getName(); // get email from JWT
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderService.createOrder(user, shippingDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // Get all orders for the logged-in user
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Order>> getUserOrders(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders = orderService.getOrdersForUser(user);
        return ResponseEntity.ok(orders);
    }

    // Get a specific order by ID (only if it belongs to the logged-in user)
    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> getOrder(@PathVariable Long orderId,
                                          Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderService.getOrderById(orderId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return ResponseEntity.ok(order);
    }

    // Update payment status (could be called by payment gateway webhook)
    @PostMapping("/{orderId}/payment")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> updatePayment(@PathVariable Long orderId,
                                               @RequestParam PaymentStatus status) {
        Order order = orderService.updatePaymentStatus(orderId, status);
        return ResponseEntity.ok(order);
    }
}