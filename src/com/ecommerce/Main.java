// UPDATED FILE 7: Main.java - Enhanced with Session & Security
// Location: src/com/ecommerce/Main.java
// ============================================================
package com.ecommerce;

import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.model.Cart;

import com.ecommerce.repository.ProductFileRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.CartFileRepository;
import com.ecommerce.repository.IUserRepository;
import com.ecommerce.repository.ICartRepository;

import com.ecommerce.service.ProductService;
import com.ecommerce.service.AuthService;
import com.ecommerce.service.CartService;
import com.ecommerce.service.IAuthService;
import com.ecommerce.service.ICartService;

import com.ecommerce.utils.ConsoleInput;
import com.ecommerce.utils.SessionManager;

import com.ecommerce.exceptions.AuthenticationException;
import com.ecommerce.exceptions.UserAlreadyExistsException;

import java.util.List;
import java.util.Optional;

public class Main {

    private static SessionManager sessionManager = new SessionManager();

    public static void main(String[] args) {

        IUserRepository userRepo = new UserRepository();
        ProductFileRepository productRepo = new ProductFileRepository("data");
        ICartRepository cartRepo = new CartFileRepository("data/carts", productRepo);

        IAuthService authService = new AuthService(userRepo);
        ProductService productService = new ProductService(productRepo);
        ICartService cartService = new CartService(cartRepo);

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   Welcome to Secure E-Commerce App    ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        while (true) {
            // Check for active session
            User sessionUser = sessionManager.getCurrentUser();
            if (sessionUser != null) {
                long remainingMinutes = sessionManager.getRemainingSessionTime().toMinutes();
                System.out.println("\n✅ Active session for: " + sessionUser.getFullName() +
                        " (Expires in " + remainingMinutes + " minutes)");
                startUserMenu(productService, cartService, sessionUser);
                continue;
            }

            printWelcomeMenu();
            int choice = ConsoleInput.nextInt("Enter choice: ", 0);

            switch (choice) {
                case 1: // Register
                    handleRegistration(authService, productService, cartService);
                    break;

                case 2: // Login
                    handleLogin(authService, productService, cartService);
                    break;

                case 3: // Refresh products
                    productService.reload();
                    System.out.println("✅ Product list refreshed!");
                    break;

                case 0: // Exit
                    System.out.println("\n✅ Thank you for visiting! Goodbye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("❌ Invalid choice! Please try again.");
            }
        }
    }

    private static void handleRegistration(IAuthService authService, ProductService productService,
                                           ICartService cartService) {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║         USER REGISTRATION          ║");
        System.out.println("╚════════════════════════════════════╝");

        String regUsername = ConsoleInput.nextLine("Username (3-20 chars, letters/numbers/_): ");
        String regPassword = ConsoleInput.nextLine("Password (min 8 chars, 1 upper, 1 lower, 1 digit): ");
        String regPasswordConfirm = ConsoleInput.nextLine("Confirm Password: ");

        if (!regPassword.equals(regPasswordConfirm)) {
            System.out.println("❌ Passwords do not match!");
            return;
        }

        String regFullName = ConsoleInput.nextLine("Full Name: ");

        try {
            User newUser = authService.register(regUsername, regPassword, regFullName);
            System.out.println("\n✅ Registration Successful!");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Welcome, " + newUser.getFullName() + "!");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

            sessionManager.startSession(newUser);
            startUserMenu(productService, cartService, newUser);
        } catch (UserAlreadyExistsException e) {
            System.out.println("\n❌ Registration Failed: " + e.getMessage());
        }
    }

    private static void handleLogin(IAuthService authService, ProductService productService,
                                    ICartService cartService) {

        if (sessionManager.isAccountLocked()) {
            long seconds = sessionManager.getRemainingLockoutSeconds();
            System.out.println("\n🔒 Account locked due to too many failed attempts.");
            System.out.println("⏱️  Please wait " + seconds + " seconds before trying again.\n");
            return;
        }

        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║            USER LOGIN              ║");
        System.out.println("╚════════════════════════════════════╝");

        String loginUsername = ConsoleInput.nextLine("Username: ");
        String loginPassword = ConsoleInput.nextLine("Password: ");

        try {
            User user = authService.login(loginUsername, loginPassword);
            sessionManager.resetFailedAttempts();
            sessionManager.startSession(user);

            System.out.println("\n✅ Login Successful!");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Welcome back, " + user.getFullName() + "!");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

            startUserMenu(productService, cartService, user);
        } catch (AuthenticationException e) {
            sessionManager.recordFailedLogin();
            System.out.println("\n❌ Login Failed: " + e.getMessage());

            if (sessionManager.isAccountLocked()) {
                System.out.println("🔒 Too many failed attempts. Account locked for 5 minutes.");
            }
        }
    }

    private static void startUserMenu(ProductService productService, ICartService cartService, User user) {
        while (true) {
            // Check session validity
            if (!sessionManager.isSessionActive()) {
                System.out.println("\n⏱️  Session expired. Please login again.");
                return;
            }

            printUserMenu(user.getUsername());
            int choice = ConsoleInput.nextInt("Enter choice: ", 0);

            switch (choice) {
                case 1:
                    displayAllProducts(productService);
                    break;

                case 2:
                    browseByCategory(productService);
                    break;

                case 3:
                    searchProducts(productService);
                    break;

                case 4:
                    System.out.print("Enter Product ID: ");
                    int pid = ConsoleInput.nextInt("", -1);

                    Optional<Product> productOpt = productService.findById(pid);
                    if (productOpt.isPresent()) {
                        int qty = ConsoleInput.nextInt("Enter quantity: ", 1);
                        if (qty > 0) {
                            cartService.add(user.getUsername(), productOpt.get(), qty);
                            System.out.println("✅ Added to cart successfully!");
                        } else {
                            System.out.println("❌ Quantity must be greater than 0!");
                        }
                    } else {
                        System.out.println("❌ Product not found!");
                    }
                    break;

                case 5:
                    Cart cart = cartService.getCart(user.getUsername());
                    System.out.println(cart.toString());
                    break;

                case 6:
                    int removeId = ConsoleInput.nextInt("Enter Product ID to remove: ", -1);
                    cartService.remove(user.getUsername(), removeId);
                    System.out.println("✅ Product removed from cart!");
                    break;

                case 7:
                    cartService.save(user.getUsername());
                    System.out.println("✅ Cart saved successfully!");
                    break;

                case 8:
                    Cart checkoutCart = cartService.getCart(user.getUsername());
                    if (checkoutCart.getItems().isEmpty()) {
                        System.out.println("❌ Your cart is empty!");
                    } else {
                        System.out.println("\n╔════════════════════════════════════╗");
                        System.out.println("║            CHECKOUT                ║");
                        System.out.println("╚════════════════════════════════════╝");
                        System.out.println(checkoutCart.toString());
                        System.out.println("\n✅ Order placed successfully!");
                        System.out.println("💰 Total Amount: ₹" + String.format("%.2f", checkoutCart.getTotal()));

                        cartService.clear(user.getUsername());
                        System.out.println("✅ Cart cleared.");
                    }
                    break;

                case 9:
                    cartService.save(user.getUsername());
                    sessionManager.endSession();
                    System.out.println("\n✅ Logged out successfully!");
                    System.out.println("👋 See you again, " + user.getFullName() + "!\n");
                    return;

                default:
                    System.out.println("❌ Invalid choice! Please try again.");
            }
        }
    }

    private static void displayAllProducts(ProductService productService) {
        List<Product> products = productService.listAll();

        if (products.isEmpty()) {
            System.out.println("❌ No products available!");
            return;
        }

        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║              ALL PRODUCTS (" + products.size() + " items)                    ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        for (Product p : products) {
            System.out.println(p.toString());
        }
        System.out.println("════════════════════════════════════════════════════════════\n");
    }

    private static void browseByCategory(ProductService productService) {
        List<String> categories = productService.getAllCategories();

        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║           CATEGORIES               ║");
        System.out.println("╚════════════════════════════════════╝");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println((i + 1) + ") " + categories.get(i));
        }
        System.out.println("0) Back");

        int choice = ConsoleInput.nextInt("Select category: ", 0);

        if (choice > 0 && choice <= categories.size()) {
            String selectedCategory = categories.get(choice - 1);
            List<Product> products = productService.listByCategory(selectedCategory);

            System.out.println("\n════ " + selectedCategory.toUpperCase() + " (" + products.size() + " items) ════");
            for (Product p : products) {
                System.out.println(p.toString());
            }
            System.out.println("════════════════════════════════════════\n");
        }
    }

    private static void searchProducts(ProductService productService) {
        String keyword = ConsoleInput.nextLine("🔍 Enter product name to search: ");

        if (keyword.isEmpty()) {
            System.out.println("❌ Please enter a search keyword!");
            return;
        }

        List<Product> results = productService.searchByName(keyword);

        if (results.isEmpty()) {
            System.out.println("❌ No products found matching: " + keyword);
        } else {
            System.out.println("\n════ SEARCH RESULTS (" + results.size() + " found) ════");
            for (Product p : results) {
                System.out.println(p.toString());
            }
            System.out.println("════════════════════════════════════════\n");
        }
    }

    private static void printWelcomeMenu() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║       E-COMMERCE CONSOLE           ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║  1) 📝 Register                    ║");
        System.out.println("║  2) 🔐 Login                       ║");
        System.out.println("║  3) 🔄 Refresh product list        ║");
        System.out.println("║  0) 🚪 Exit                        ║");
        System.out.println("╚════════════════════════════════════╝");
    }

    private static void printUserMenu(String username) {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║  User Menu: " + username + "                ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║  1) 📋 List all products           ║");
        System.out.println("║  2) 🗂️  Browse by category         ║");
        System.out.println("║  3) 🔍 Search products             ║");
        System.out.println("║  4) ➕ Add to cart                 ║");
        System.out.println("║  5) 🛒 View cart                   ║");
        System.out.println("║  6) ➖ Remove from cart            ║");
        System.out.println("║  7) 💾 Save cart                   ║");
        System.out.println("║  8) 💳 Checkout                    ║");
        System.out.println("║  9) 🚪 Logout                      ║");
        System.out.println("╚════════════════════════════════════╝");
    }
}