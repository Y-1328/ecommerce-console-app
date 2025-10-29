package com.ecommerce.utils;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileUtil {
    public static List<String> readAllLines(String path) {
        try {
            Path p = Paths.get(path);
            if (!Files.exists(p)) return Collections.emptyList();
            return Files.readAllLines(p);
        } catch (IOException e) {
            System.err.println("Error reading file " + path + ": " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
