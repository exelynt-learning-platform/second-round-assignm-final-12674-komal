package com.ecommerce.backend.service.impl;

import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.repository.*;
import com.ecommerce.backend.service.CartService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final CartRepository cartRepository;

    public CartServiceImpl(CartItemRepository cartRepo,
                           ProductRepository productRepo,
                           UserRepository userRepo,
                           CartRepository cartRepository) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
        this.cartRepository = cartRepository;
    }

    //  Get Cart Items
    @Override
    public List<CartItem> getCart(Long userId) {
        return cartRepo.findByUserId(userId);
    }

    // Add To Cart (FIXED)
    @Override
    public CartItem addToCart(Long userId, Long productId, int quantity) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (quantity <= 0)
            throw new RuntimeException("Quantity must be greater than 0");

        if (quantity > product.getStockQuantity())
            throw new RuntimeException("Stock not available");

        //  Get or Create Cart
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        //  Check existing item
        CartItem cartItem = cartRepo
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElse(null);

        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        } else {
            cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);

            // IMPORTANT FIX
            cartItem.setCart(cart);
        }

        return cartRepo.save(cartItem);
    }

    // Update Cart Item
    @Override
    public CartItem updateCartItem(Long userId, Long itemId, int quantity) {

        CartItem item = cartRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getUser().getId().equals(userId))
            throw new RuntimeException("Unauthorized");

        if (quantity <= 0)
            throw new RuntimeException("Invalid quantity");

        item.setQuantity(quantity);

        return cartRepo.save(item);
    }

    //  Remove Item
    @Override
    public void removeItem(Long userId, Long itemId) {

        CartItem item = cartRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getUser().getId().equals(userId))
            throw new RuntimeException("Unauthorized");

        cartRepo.delete(item);
    }

    // Get Products in Cart
    @Override
    public List<Product> getUserCartProducts(User user) {
        return cartRepo.findByUserId(user.getId())
                .stream()
                .map(CartItem::getProduct)
                .toList();
    }

    //  Clear Cart
    @Override
    public void clearCart(User user) {
        List<CartItem> items = cartRepo.findByUserId(user.getId());
        cartRepo.deleteAll(items);
    }
}