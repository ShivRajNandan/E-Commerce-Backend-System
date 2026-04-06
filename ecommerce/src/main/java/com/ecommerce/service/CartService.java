package com.ecommerce.service;

import com.ecommerce.dto.request.CartRequest;
import com.ecommerce.entity.CartItem;

import java.util.List;

public interface CartService {
    CartItem addToCart(String email, CartRequest request);
    List<CartItem> getCart(String email);
    CartItem updateCartItem(String email, Long cartItemId, Integer quantity);
    void removeFromCart(String email, Long cartItemId);
    void clearCart(String email);
}
