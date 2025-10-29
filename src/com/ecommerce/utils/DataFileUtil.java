// FIXED: DataFileUtil.java - Compatible with New User Model
// Location: src/com/ecommerce/utils/DataFileUtil.java
// ============================================================
package com.ecommerce.utils;

import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.model.CartItem;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Legacy utility class - NOT RECOMMENDED FOR USE
 * Use repositories instead: ProductFileRepository, UserRepository, CartFileRepository
 * This is kept for backwards compatibility only
 *
 * NOTE: This class is DEPRECATED because:
 * 1. User model now uses passwordHash + salt (not compatible with CSV)
 * 2. Repository pattern is more maintainable
 * 3. Direct file operations bypass security layers
 */
@Deprecated
public class DataFileUtil {

    // ✅ Generic Write List → File
    private static void writeFile(String filename, List<String> lines) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (String line : lines) pw.println(line);
        } catch (Exception e) {
            System.err.println("Error writing file: " + filename);
            e.printStackTrace();
        }
    }

    // ✅ Generic Read File
    private static List<String> readFile(String filename) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String ln;
            while ((ln = br.readLine()) != null) lines.add(ln);
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + filename);
        } catch (IOException e) {
            System.err.println("Error reading file: " + filename);
        }
        return lines;
    }

    // ---------------- PRODUCT ----------------

    /**
     * Load products from CSV file
     * Format: productId,name,category,price
     */
    public static List<Product> loadProducts(String filename) {
        List<String> lines = readFile(filename);
        List<Product> list = new ArrayList<>();

        for (String ln : lines) {
            if (ln == null || ln.trim().isEmpty() || ln.startsWith("#")) continue;

            try {
                String[] p = ln.split(",");
                if (p.length >= 4) {
                    int id = Integer.parseInt(p[0].trim());
                    String name = p[1].trim();
                    String category = p[2].trim();
                    double price = Double.parseDouble(p[3].trim());

                    list.add(new Product(id, name, category, price));
                }
            } catch (NumberFormatException e) {
                System.err.println("Error parsing product line (invalid number): " + ln);
            } catch (IllegalArgumentException e) {
                System.err.println("Error creating product (validation failed): " + ln);
            } catch (Exception e) {
                System.err.println("Error parsing product line: " + ln);
            }
        }

        return list;
    }

    /**
     * Save products to CSV file
     * Format: productId,name,category,price
     */
    public static void saveProducts(List<Product> products, String filename) {
        List<String> lines = new ArrayList<>();
        lines.add("# Product Database - Format: ID,Name,Category,Price");

        for (Product p : products) {
            lines.add(p.getProductId() + "," + p.getName() + "," +
                    p.getCategory() + "," + p.getPrice());
        }

        writeFile(filename, lines);
    }

    // ---------------- USER ----------------

    /**
     * Load users from CSV file
     *
     * ⚠️ WARNING: This method is INCOMPATIBLE with the new User model!
     * The new User model uses passwordHash + salt for security.
     * This method tries to load plain passwords which no longer exist.
     *
     * DO NOT USE THIS METHOD!
     * Use UserRepository instead.
     *
     * @deprecated This method cannot work with the new secure User model
     */
    @Deprecated
    public static List<User> loadUsers(String filename) {
        System.err.println("⚠️  WARNING: DataFileUtil.loadUsers() is deprecated and incompatible!");
        System.err.println("   The User model now uses passwordHash + salt for security.");
        System.err.println("   Use UserRepository instead of this method.");

        // Cannot create User objects because User constructor now requires:
        // User(String username, String passwordHash, String salt, String fullName)
        // CSV files only have: username,password,fullName

        return new ArrayList<>(); // Return empty list
    }

    /**
     * Save users to CSV file
     *
     * ⚠️ WARNING: This method is INCOMPATIBLE with the new User model!
     * The new User model stores passwordHash + salt (not plain password).
     * This method cannot extract plain passwords.
     *
     * DO NOT USE THIS METHOD!
     * Use UserRepository instead.
     *
     * @deprecated This method cannot work with the new secure User model
     */
    @Deprecated
    public static void saveUsers(List<User> users, String filename) {
        System.err.println("⚠️  WARNING: DataFileUtil.saveUsers() is deprecated and incompatible!");
        System.err.println("   The User model no longer has getPassword() method.");
        System.err.println("   Passwords are stored as hash + salt for security.");
        System.err.println("   Use UserRepository instead of this method.");

        // Cannot save because User no longer has getPassword() method
        // User only has getPasswordHash() and getSalt()
        // Saving these to CSV would be insecure and pointless
    }

    // ---------------- CART ----------------

    /**
     * Save cart items to CSV file
     * Format: productId,quantity
     *
     * NOTE: This saves only product IDs, not full product data
     */
    @Deprecated
    public static void saveCartItems(List<CartItem> list, String filename) {
        List<String> lines = new ArrayList<>();
        lines.add("# Cart Items - Format: ProductID,Quantity");

        for (CartItem c : list) {
            lines.add(c.getProduct().getProductId() + "," + c.getQuantity());
        }

        writeFile(filename, lines);
    }

    /**
     * Load cart items from CSV file
     *
     * ⚠️ WARNING: This method requires a product repository to work!
     * It only loads productId,quantity - needs to fetch Product objects separately
     *
     * Use CartFileRepository instead for proper cart loading
     */
    @Deprecated
    public static List<String[]> loadCartItemsRaw(String filename) {
        List<String> lines = readFile(filename);
        List<String[]> items = new ArrayList<>();

        for (String ln : lines) {
            if (ln == null || ln.trim().isEmpty() || ln.startsWith("#")) continue;

            try {
                String[] parts = ln.split(",");
                if (parts.length >= 2) {
                    items.add(new String[]{parts[0].trim(), parts[1].trim()});
                }
            } catch (Exception e) {
                System.err.println("Error parsing cart item line: " + ln);
            }
        }

        return items;
    }
}