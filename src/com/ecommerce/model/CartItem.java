// UPDATED FILE 2: CartItem.java
// Location: src/com/ecommerce/model/CartItem.java
// ============================================================
package com.ecommerce.model;

public class CartItem {

    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        setQuantity(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0!");
        }
        this.quantity = quantity;
    }

    public double getTotalPrice() {
        return product.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("%s | Qty: %d | Subtotal: ₹%.2f",
                product.toString(), quantity, getTotalPrice());
    }

    public String toCSV() {
        return product.getProductId() + "," + quantity;
    }
}
