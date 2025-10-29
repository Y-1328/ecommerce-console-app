package com.ecommerce.utils;

public class MenuUtil {
    public static void printWelcomeMenu() {
        System.out.println("\n=== E-COMMERCE CONSOLE ===");
        System.out.println("1) Register");
        System.out.println("2) Login");
        System.out.println("3) Refresh product list");
        System.out.println("0) Exit");
    }

    public static void printUserMenu(String username) {
        System.out.println("\n--- User Menu (" + username + ") ---");
        System.out.println("1) List products");
        System.out.println("2) Add to cart");
        System.out.println("3) View cart");
        System.out.println("4) Remove from cart");
        System.out.println("5) Save cart");
        System.out.println("6) Checkout");
        System.out.println("7) Logout");
    }
}
