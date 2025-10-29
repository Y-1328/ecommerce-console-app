package com.ecommerce.repository;

import com.ecommerce.model.Cart;

public interface ICartRepository {
    Cart loadCart(String username);
    void saveCart(Cart cart);
    void deleteCart(String username);
}
