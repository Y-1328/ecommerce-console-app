package com.ecommerce.repository;

import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.utils.FileUtil;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CartFileRepository implements ICartRepository {
    private final String cartDir;
    private final IProductRepository productRepo;

    public CartFileRepository(String cartDir, IProductRepository productRepo) {
        this.cartDir = cartDir;
        this.productRepo = productRepo;
        // ensure directory exists
        try {
            Path p = Paths.get(cartDir);
            if (!Files.exists(p)) Files.createDirectories(p);
        } catch (IOException ignored) {}
    }

    @Override
    public Cart loadCart(String username) {
        Cart cart = new Cart(username);
        String path = getPath(username);
        List<String> lines = FileUtil.readAllLines(path);
        for (String raw : lines) {
            if (raw == null) continue;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split(",");
            if (parts.length < 2) continue;
            try {
                int pid = Integer.parseInt(parts[0].trim());
                int qty = Integer.parseInt(parts[1].trim());
                productRepo.findById(pid).ifPresent(product -> cart.addProduct(product, qty));
            } catch (NumberFormatException ignored) {}
        }
        return cart;
    }

    @Override
    public synchronized void saveCart(Cart cart) {
        String path = getPath(cart.getOwnerUsername());
        try {
            Path p = Paths.get(path);
            try (BufferedWriter w = Files.newBufferedWriter(p)) {
                for (CartItem item : cart.getItems()) {
                    w.write(String.format("%d,%d", item.getProduct().getProductId(), item.getQuantity()));
                    w.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to save cart for " + cart.getOwnerUsername() + ": " + e.getMessage());
        }
    }

    @Override
    public synchronized void deleteCart(String username) {
        try {
            Files.deleteIfExists(Paths.get(getPath(username)));
        } catch (IOException e) {
            // ignore
        }
    }

    private String getPath(String username) {
        return Paths.get(cartDir, "carts_" + username + ".txt").toString();
    }
}
