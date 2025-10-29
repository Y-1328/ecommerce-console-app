// FILE 3: IUserRepository.java
// Location: src/main/java/com/ecommerce/repository/IUserRepository.java
// ========================================
        package com.ecommerce.repository;

import com.ecommerce.model.User;

import java.util.Optional;

public interface IUserRepository {
    Optional<User> findByUsername(String username);
    void save(User user);  // Added for AuthService.register()
}
