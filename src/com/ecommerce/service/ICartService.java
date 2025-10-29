package com.ecommerce.service;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Product;

public interface ICartService {
    Cart getCart(String username);
    void add(String username, Product product, int qty);
    void remove(String username, int productId);
    void clear(String username);
    void save(String username);
}
