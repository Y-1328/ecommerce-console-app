// UPDATED FILE 6: UserRepository.java - With Hashed Passwords
// Location: src/com/ecommerce/repository/UserRepository.java
// ============================================================
package com.ecommerce.repository;

import com.ecommerce.model.User;
import com.ecommerce.utils.PasswordUtil;

import java.util.*;

public class UserRepository implements IUserRepository {
    private final Map<String, User> users = new HashMap<>();

    public UserRepository() {
        // Create demo users with hashed passwords
        addDemoUser("alice", "Alice123", "Alice Johnson");
        addDemoUser("bob", "Bob123", "Bob Sharma");
        addDemoUser("admin", "Admin123", "Administrator");
    }

    private void addDemoUser(String username, String password, String fullName) {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);
        User user = new User(username, hash, salt, fullName);
        users.put(username, user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    @Override
    public void save(User user) {
        users.put(user.getUsername(), user);
    }
}