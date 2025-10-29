// UPDATED FILE: AuthService.java - Enhanced Security with Username Check
// Location: src/com/ecommerce/service/AuthService.java
// ============================================================
package com.ecommerce.service;

import com.ecommerce.model.User;
import com.ecommerce.repository.IUserRepository;
import com.ecommerce.exceptions.AuthenticationException;
import com.ecommerce.exceptions.UserAlreadyExistsException;
import com.ecommerce.utils.PasswordUtil;
import com.ecommerce.utils.ValidationUtil;

import java.util.Optional;

public class AuthService implements IAuthService {
    private final IUserRepository userRepo;

    public AuthService(IUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public User login(String username, String password) throws AuthenticationException {
        // Sanitize inputs
        username = ValidationUtil.sanitizeInput(username);

        if (username.isEmpty() || password.isEmpty()) {
            throw new AuthenticationException("Username and password cannot be empty");
        }

        Optional<User> userOpt = userRepo.findByUsername(username);

        if (!userOpt.isPresent()) {
            throw new AuthenticationException("Invalid username or password");
        }

        User user = userOpt.get();

        // Check if account is active
        if (!user.isActive()) {
            throw new AuthenticationException("Account is deactivated. Contact administrator.");
        }

        // Verify password with hash
        boolean passwordValid = PasswordUtil.verifyPassword(password, user.getPasswordHash(), user.getSalt());

        if (!passwordValid) {
            throw new AuthenticationException("Invalid username or password");
        }

        return user;
    }

    @Override
    public synchronized User register(String username, String password, String fullName)
            throws UserAlreadyExistsException {

        // Sanitize inputs
        username = ValidationUtil.sanitizeInput(username);
        fullName = ValidationUtil.sanitizeInput(fullName);

        // Validate username
        if (!ValidationUtil.isValidUsername(username)) {
            throw new UserAlreadyExistsException(ValidationUtil.getUsernameFeedback(username));
        }

        // Validate password strength
        if (!PasswordUtil.isPasswordStrong(password)) {
            throw new UserAlreadyExistsException(PasswordUtil.getPasswordStrengthFeedback(password));
        }

        // Validate full name
        if (!ValidationUtil.isValidFullName(fullName)) {
            throw new UserAlreadyExistsException("Full name must be between 2 and 50 characters");
        }

        // Check if username already exists
        if (userRepo.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException("Username '" + username + "' is already taken");
        }

        // Generate salt and hash password
        String salt = PasswordUtil.generateSalt();
        String passwordHash = PasswordUtil.hashPassword(password, salt);

        // Create new user
        User user = new User(username, passwordHash, salt, fullName);
        userRepo.save(user);

        return user;
    }

    /**
     * Check if username exists (for registration validation)
     */
    public boolean usernameExists(String username) {
        username = ValidationUtil.sanitizeInput(username);
        return userRepo.findByUsername(username).isPresent();
    }

    /**
     * Change user password
     */
    public void changePassword(String username, String oldPassword, String newPassword)
            throws AuthenticationException {

        // First verify old password
        User user = login(username, oldPassword);

        // Validate new password
        if (!PasswordUtil.isPasswordStrong(newPassword)) {
            throw new AuthenticationException(PasswordUtil.getPasswordStrengthFeedback(newPassword));
        }

        // Generate new salt and hash
        String newSalt = PasswordUtil.generateSalt();
        String newHash = PasswordUtil.hashPassword(newPassword, newSalt);

        // Create updated user and save
        User updatedUser = new User(username, newHash, newSalt, user.getFullName());
        updatedUser.setEmail(user.getEmail());
        updatedUser.setActive(user.isActive());
        userRepo.save(updatedUser);
    }
}