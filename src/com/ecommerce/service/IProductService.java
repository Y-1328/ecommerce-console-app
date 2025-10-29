// UPDATED FILE 5: IProductService.java
// Location: src/com/ecommerce/service/IProductService.java
// ============================================================
package com.ecommerce.service;

import com.ecommerce.model.Product;

import java.util.List;
import java.util.Optional;

public interface IProductService {
    List<Product> listAll();
    Optional<Product> findById(int id);
    void reload();
    List<Product> listByCategory(String category);
    List<String> getAllCategories();
    List<Product> searchByName(String keyword);
}