package com.ecommerce.backend.service.impl;

import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.service.CartService;
import com.ecommerce.backend.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    private final CartService cartService;
    private final OrderRepository orderRepo;

    public OrderServiceImpl(CartService cartService, OrderRepository orderRepo) {
        this.cartService = cartService;
        this.orderRepo = orderRepo;
    }

    @Override
    public Order createOrder(User user, ShippingDetails shippingDetails) {

        List<CartItem> cartItems = cartService.getCart(user.getId());

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setShippingDetails(shippingDetails);
        order.setPaymentStatus(PaymentStatus.PENDING);



        double total = 0;

        //  Convert cart → products
        List<Product> products = cartItems.stream()
                .map(CartItem::getProduct)
                .toList();

        for (CartItem item : cartItems) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }

        order.setProducts(products);
        order.setTotalPrice(total);

        Order savedOrder = orderRepo.save(order);

        // Clear cart
        cartService.clearCart(user);

        return savedOrder;
    }

    @Override
    public List<Order> getOrdersForUser(User user) {
        return orderRepo.findByUser(user);
    }

    @Override
    public Optional<Order> getOrderById(Long orderId, User user) {
        return orderRepo.findById(orderId)
                .filter(order -> order.getUser().getId().equals(user.getId()));
    }

    @Override
    public Order updatePaymentStatus(Long orderId, PaymentStatus status) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        order.setPaymentStatus(status);
        return orderRepo.save(order);
    }

    // REMOVE this method if not needed
    @Override
    public Order createOrder(User user) {
        throw new UnsupportedOperationException("Use createOrder with shipping details");
    }
}