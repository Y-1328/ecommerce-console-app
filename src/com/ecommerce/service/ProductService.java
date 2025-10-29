// UPDATED FILE 6: ProductService.java
// Location: src/com/ecommerce/service/ProductService.java
// ============================================================
package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductFileRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProductService implements IProductService {
    private final ProductFileRepository repo;

    public ProductService(ProductFileRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Product> listAll() {
        return repo.findAll();
    }

    @Override
    public Optional<Product> findById(int id) {
        return repo.findById(id);
    }

    @Override
    public void reload() {
        repo.reload();
    }

    @Override
    public List<Product> listByCategory(String category) {
        return repo.findByCategory(category);
    }

    @Override
    public List<String> getAllCategories() {
        return repo.getAllCategories();
    }

    @Override
    public List<Product> searchByName(String keyword) {
        return repo.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }
}