package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.CartItem;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.User;

import java.util.List;

public interface CartService {

    // Get all cart items for a user
    List<CartItem> getCart(Long userId);

    // Add a product to cart
    CartItem addToCart(Long userId, Long productId, int quantity);

    // Update quantity of a cart item
    CartItem updateCartItem(Long userId, Long itemId, int quantity);

    // Remove item from cart
    void removeItem(Long userId, Long itemId);

    List<Product> getUserCartProducts(User user);

    void clearCart(User user);
}