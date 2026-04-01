package com.ecommerce.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many items → one cart (optional if you want a separate Cart entity)
    @ManyToOne
    @JoinColumn(name = "cart_id")
    private Cart cart;

    // Many items → one product
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // Many items → one user
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private int quantity;


}