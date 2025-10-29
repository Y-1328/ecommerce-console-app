package com.ecommerce.repository;

import com.ecommerce.model.Product;

import java.util.List;
import java.util.Optional;

public interface IProductRepository {
    List<Product> findAll();
    Optional<Product> findById(int productId);
    void reload(); // reload from source (file)
}
