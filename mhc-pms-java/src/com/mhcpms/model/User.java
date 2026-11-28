package com.mhcpms.model;

import java.util.List;
import java.util.Objects;

public abstract class User {
    private String userId;
    private String name;
    private String email;
    private String password;
    private Role role;
    private String phone;

    protected User(String userId, String name, String email, String password, Role role, String phone) {
        setUserId(userId);
        setName(name);
        setEmail(email);
        setPassword(password);
        setRole(role);
        setPhone(phone);
    }

    public abstract String getDashboardTitle();

    public abstract List<String> getPermissions();

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }
        this.userId = userId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().contains("@")) {
            throw new IllegalArgumentException("A valid email address is required.");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = Objects.requireNonNull(role, "Role cannot be null.");
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().length() < 7) {
            throw new IllegalArgumentException("A valid phone number is required.");
        }
        this.phone = phone.trim();
    }

    @Override
    public String toString() {
        return name + " (" + userId + ")";
    }
}
