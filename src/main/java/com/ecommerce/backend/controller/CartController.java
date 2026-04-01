package com.ecommerce.backend.controller;

import com.ecommerce.backend.entity.CartItem;
import com.ecommerce.backend.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Get all cart items for a user
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCart(@PathVariable Long userId) {
        List<CartItem> cartItems = cartService.getCart(userId);
        return ResponseEntity.ok(cartItems); //  return the list directly
    }

    // Add item to cart
    @PostMapping("/{userId}/add/{productId}")
    public ResponseEntity<CartItem> addToCart(@PathVariable Long userId,
                                              @PathVariable Long productId,
                                              @RequestParam int quantity) {
        CartItem item = cartService.addToCart(userId, productId, quantity);
        return ResponseEntity.ok(item);
    }

    // Update cart item quantity
    @PutMapping("/{userId}/update/{itemId}")
    public ResponseEntity<CartItem> updateCartItem(@PathVariable Long userId,
                                                   @PathVariable Long itemId,
                                                   @RequestParam int quantity) {
        CartItem item = cartService.updateCartItem(userId, itemId, quantity);
        return ResponseEntity.ok(item);
    }

    // Remove cart item
    @DeleteMapping("/{userId}/remove/{itemId}")
    public ResponseEntity<Void> removeCartItem(@PathVariable Long userId,
                                               @PathVariable Long itemId) {
        cartService.removeItem(userId, itemId);
        return ResponseEntity.noContent().build();
    }
}