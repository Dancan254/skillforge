package com.skillforge.model;

/**
 * Represents a user in the SkillForge system.
 *
 * Month 1: Basic class with fields and simple methods.
 * We'll improve this with proper OOP in Month 2.
 */
public class User {

    // User roles as constants
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_INSTRUCTOR = "INSTRUCTOR";
    public static final String ROLE_ADMIN = "ADMIN";

    private int id;
    private String name;
    private String email;
    private String role;

    // Constructor
    public User(int id, String name, String email, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Returns a formatted string representation of the user.
     */
    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Email: %s | Role: %s",
                id, name, email, role);
    }

    /**
     * Converts user data to a format suitable for file storage.
     * Format: id,name,email,role
     */
    public String toFileString() {
        return id + "," + name + "," + email + "," + role;
    }

    /**
     * Creates a User from a file string.
     * Expected format: id,name,email,role
     */
    public static User fromFileString(String line) {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            return null;
        }
        int id = Integer.parseInt(parts[0].trim());
        String name = parts[1].trim();
        String email = parts[2].trim();
        String role = parts[3].trim();
        return new User(id, name, email, role);
    }
}
