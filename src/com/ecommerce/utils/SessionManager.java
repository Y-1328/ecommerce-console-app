// NEW FILE 3: SessionManager.java - Session Management
// Location: src/com/ecommerce/utils/SessionManager.java
// ============================================================
package com.ecommerce.utils;

import com.ecommerce.model.User;
import java.time.Instant;
import java.time.Duration;

/**
 * Manages user sessions with timeout
 */
public class SessionManager {

    private User currentUser;
    private Instant lastActivityTime;
    private static final Duration SESSION_TIMEOUT = Duration.ofMinutes(30);
    private int failedLoginAttempts = 0;
    private static final int MAX_FAILED_ATTEMPTS = 3;
    private Instant lockoutUntil = null;

    public SessionManager() {
        this.currentUser = null;
        this.lastActivityTime = null;
    }

    /**
     * Start a new session
     */
    public void startSession(User user) {
        this.currentUser = user;
        this.lastActivityTime = Instant.now();
        this.failedLoginAttempts = 0;
        this.lockoutUntil = null;
    }

    /**
     * End current session
     */
    public void endSession() {
        this.currentUser = null;
        this.lastActivityTime = null;
    }

    /**
     * Check if session is active and valid
     */
    public boolean isSessionActive() {
        if (currentUser == null || lastActivityTime == null) {
            return false;
        }

        Duration timeSinceLastActivity = Duration.between(lastActivityTime, Instant.now());
        if (timeSinceLastActivity.compareTo(SESSION_TIMEOUT) > 0) {
            endSession();
            return false;
        }

        return true;
    }

    /**
     * Update last activity time
     */
    public void updateActivity() {
        if (currentUser != null) {
            this.lastActivityTime = Instant.now();
        }
    }

    /**
     * Get current user
     */
    public User getCurrentUser() {
        if (isSessionActive()) {
            updateActivity();
            return currentUser;
        }
        return null;
    }

    /**
     * Record failed login attempt
     */
    public void recordFailedLogin() {
        failedLoginAttempts++;
        if (failedLoginAttempts >= MAX_FAILED_ATTEMPTS) {
            lockoutUntil = Instant.now().plus(Duration.ofMinutes(5));
        }
    }

    /**
     * Reset failed login attempts
     */
    public void resetFailedAttempts() {
        failedLoginAttempts = 0;
        lockoutUntil = null;
    }

    /**
     * Check if account is locked
     */
    public boolean isAccountLocked() {
        if (lockoutUntil == null) return false;

        if (Instant.now().isAfter(lockoutUntil)) {
            resetFailedAttempts();
            return false;
        }
        return true;
    }

    /**
     * Get remaining lockout time in seconds
     */
    public long getRemainingLockoutSeconds() {
        if (lockoutUntil == null) return 0;
        return Duration.between(Instant.now(), lockoutUntil).getSeconds();
    }

    /**
     * Get remaining session time
     */
    public Duration getRemainingSessionTime() {
        if (lastActivityTime == null) return Duration.ZERO;
        Duration elapsed = Duration.between(lastActivityTime, Instant.now());
        return SESSION_TIMEOUT.minus(elapsed);
    }
}

