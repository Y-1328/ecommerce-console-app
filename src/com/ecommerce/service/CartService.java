package com.ecommerce.service;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Product;
import com.ecommerce.repository.ICartRepository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CartService implements ICartService {
    private final ICartRepository cartRepo;
    private final Map<String, Cart> cache = new ConcurrentHashMap<>();

    public CartService(ICartRepository cartRepo) { this.cartRepo = cartRepo; }

    @Override
    public Cart getCart(String username) {
        return cache.computeIfAbsent(username, cartRepo::loadCart);
    }

    @Override
    public void add(String username, Product product, int qty) {
        Cart c = getCart(username);
        c.addProduct(product, qty);
    }

    @Override
    public void remove(String username, int productId) {
        Cart c = getCart(username);
        c.removeProduct(productId);
    }

    @Override
    public void clear(String username) {
        Cart c = getCart(username);
        c.clear();
        cartRepo.deleteCart(username);
    }

    @Override
    public void save(String username) {
        Cart c = getCart(username);
        cartRepo.saveCart(c);
    }
}
