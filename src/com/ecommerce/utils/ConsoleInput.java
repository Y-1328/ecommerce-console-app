package com.ecommerce.utils;

import java.util.Scanner;

public class ConsoleInput {
    private static final Scanner scanner = new Scanner(System.in);

    public static String nextLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static int nextInt(String prompt, int fallback) {
        System.out.print(prompt);
        String s = scanner.nextLine().trim();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
