// UPDATED FILE 1: Cart.java
// Location: src/com/ecommerce/model/Cart.java
// ============================================================
package com.ecommerce.model;

import java.util.ArrayList;
import java.util.List;

public class Cart {

    private String ownerUsername;
    private List<CartItem> items;

    public Cart(String ownerUsername) {
        this.ownerUsername = ownerUsername;
        this.items = new ArrayList<>();
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void addItem(Product product, int quantity) {
        for (CartItem item : items) {
            if (item.getProduct().getProductId() == product.getProductId()) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new CartItem(product, quantity));
    }

    public void addProduct(Product product, int qty) {
        addItem(product, qty);
    }

    public boolean removeItem(int productId) {
        return items.removeIf(item -> item.getProduct().getProductId() == productId);
    }

    public boolean removeProduct(int productId) {
        return removeItem(productId);
    }

    public boolean updateQuantity(int productId, int newQuantity) {
        for (CartItem item : items) {
            if (item.getProduct().getProductId() == productId) {
                if (newQuantity <= 0) {
                    return removeItem(productId);
                }
                item.setQuantity(newQuantity);
                return true;
            }
        }
        return false;
    }

    public void clear() {
        items.clear();
    }

    public double getTotal() {
        double total = 0.0;
        for (CartItem item : items) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }
        return total;
    }

    @Override
    public String toString() {
        if (items.isEmpty()) {
            return "Your cart is empty.";
        }

        StringBuilder sb = new StringBuilder("===== Your Cart =====\n");
        for (CartItem item : items) {
            sb.append(item.toString()).append("\n");
        }
        sb.append("----------------------\n");
        sb.append(String.format("Total: ₹%.2f\n", getTotal()));
        sb.append("======================");
        return sb.toString();
    }
}