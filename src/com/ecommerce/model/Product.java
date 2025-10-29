package com.ecommerce.model;

public class Product {

    private int productId;
    private String name;
    private String category;
    private double price;

    public Product(int productId, String name, String category, double price) {
        this.productId = productId;
        setName(name);
        setCategory(category);
        setPrice(price);
    }

    // Getters
    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    //  Setters with validation
    public void setName(String name) {
        if(name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty!");
        }
        this.name = name;
    }

    public void setCategory(String category) {
        if(category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty!");
        }
        this.category = category;
    }

    public void setPrice(double price) {
        if(price < 0) {
            throw new IllegalArgumentException("Price cannot be negative!");
        }
        this.price = price;
    }

    //  CSV format for file saving
    public String toCSV() {
        return productId + "," + name + "," + category + "," + price;
    }

    //  Display friendly format
    @Override
    public String toString() {
        return String.format("ID: %d | %s | Category: %s | Price: ₹%.2f",
                productId, name, category, price);
    }

    //  Optional: equality check by Product ID
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Product)) return false;
        Product p = (Product) obj;
        return this.productId == p.productId;
    }

    @Override
    public int hashCode() {
        return productId;
    }
}
