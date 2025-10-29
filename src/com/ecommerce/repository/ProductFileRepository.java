package com.ecommerce.repository;

import com.ecommerce.model.Product;
import com.ecommerce.utils.FileUtil;

import java.util.*;
import java.util.stream.Collectors;

public class ProductFileRepository implements IProductRepository {
    private final String dataDirectory;
    private final Map<Integer, Product> products = new LinkedHashMap<>();

    private static final Map<String, String> CATEGORY_FILES = new LinkedHashMap<>();

    static {
        CATEGORY_FILES.put("Electronics", "electronics");
        CATEGORY_FILES.put("Mobile", "mobile");
        CATEGORY_FILES.put("Fashion", "fashion");
        CATEGORY_FILES.put("Home", "home");
        CATEGORY_FILES.put("Books", "books");
        CATEGORY_FILES.put("Sports", "sports");
    }

    public ProductFileRepository(String dataDirectory) {
        this.dataDirectory = dataDirectory;
        reload();
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    @Override
    public Optional<Product> findById(int productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public List<Product> findByCategory(String category) {
        return products.values().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<String> getAllCategories() {
        return new ArrayList<>(CATEGORY_FILES.keySet());
    }

    @Override
    public void reload() {
        products.clear();

        for (Map.Entry<String, String> entry : CATEGORY_FILES.entrySet()) {
            String filePath = dataDirectory + "/" + entry.getValue();
            loadProductsFromFile(filePath);
        }

        System.out.println("✅ Loaded " + products.size() + " products from " +
                CATEGORY_FILES.size() + " category files");
    }

    public void reloadCategory(String category) {
        String fileName = CATEGORY_FILES.get(category);
        if (fileName == null) {
            System.out.println("❌ Category not found: " + category);
            return;
        }

        products.values().removeIf(p -> p.getCategory().equalsIgnoreCase(category));

        String filePath = dataDirectory + "/" + fileName;
        loadProductsFromFile(filePath);

        System.out.println("✅ Reloaded category: " + category);
    }

    private void loadProductsFromFile(String filePath) {
        List<String> lines = FileUtil.readAllLines(filePath);

        if (lines.isEmpty()) {
            System.err.println("⚠️  Warning: No data found in file: " + filePath);
            return;
        }

        int loadedCount = 0;
        for (String line : lines) {
            if (line == null) continue;
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;

            String[] parts = trimmed.split(",");
            if (parts.length < 4) {
                System.err.println("⚠️  Invalid line format (expected 4 parts): " + trimmed);
                continue;
            }

            try {
                int id = Integer.parseInt(parts[0].trim());
                String name = parts[1].trim();
                String category = parts[2].trim();
                double price = Double.parseDouble(parts[3].trim());

                Product p = new Product(id, name, category, price);
                products.put(id, p);
                loadedCount++;
            } catch (NumberFormatException ex) {
                System.err.println("⚠️  Invalid number format in line: " + trimmed);
            } catch (IllegalArgumentException ex) {
                System.err.println("⚠️  Invalid product data in line: " + trimmed + " - " + ex.getMessage());
            }
        }

        if (loadedCount > 0) {
            System.out.println("📦 Loaded " + loadedCount + " products from: " + filePath);
        }
    }
}