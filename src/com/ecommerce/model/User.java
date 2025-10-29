// UPDATED FILE 4: User.java - Enhanced with Salt
// Location: src/com/ecommerce/model/User.java
// ============================================================
package com.ecommerce.model;

import com.ecommerce.abstractclasses.BaseEntity;

public class User extends BaseEntity {
    private String username;
    private String passwordHash;
    private String salt;
    private String fullName;
    private String email;
    private boolean isActive;

    public User(String username, String passwordHash, String salt, String fullName) {
        super();
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.fullName = fullName;
        this.email = "";
        this.isActive = true;
        this.setId(username);
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public boolean isActive() { return isActive; }

    public void setEmail(String email) { this.email = email; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() {
        return String.format("%s (%s)", fullName, username);
    }
}
