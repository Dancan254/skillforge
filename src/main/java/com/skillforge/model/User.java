package com.skillforge.model;

import java.util.Objects;

/**
 * Represents a user in the SkillForge system.
 *
 * Month 2 Improvements:
 * - Extends Entity base class
 * - Implements Persistable interface
 * - Uses UserRole enum instead of String constants
 * - Proper encapsulation with validation
 * - Implements equals/hashCode properly
 */
public class User extends Entity implements Persistable {

    private String name;
    private String email;
    private UserRole role;

    public User(int id, String name, String email, UserRole role) {
        super(id);
        setName(name);
        setEmail(email);
        setRole(role);
    }

    // Convenience constructor with String role (for backward compatibility)
    public User(int id, String name, String email, String role) {
        this(id, name, email, UserRole.fromString(role));
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    /**
     * Returns role as String for backward compatibility.
     */
    public String getRoleString() {
        return role != null ? role.name() : null;
    }

    // Setters with validation
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        this.email = email.trim().toLowerCase();
    }

    public void setRole(UserRole role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        this.role = role;
    }

    /**
     * Checks if user is a student.
     */
    public boolean isStudent() {
        return role == UserRole.STUDENT;
    }

    /**
     * Checks if user is an instructor.
     */
    public boolean isInstructor() {
        return role == UserRole.INSTRUCTOR;
    }

    /**
     * Checks if user is an admin.
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Email: %s | Role: %s",
                id, name, email, role.getDisplayName());
    }

    @Override
    public String toFileString() {
        return String.join(Persistable.getDelimiter(),
                String.valueOf(id),
                name,
                email,
                role.name()
        );
    }

    /**
     * Creates a User from a file string.
     * Expected format: id|name|email|role
     */
    public static User fromFileString(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }

        String[] parts = line.split("\\|");

        // Support both old (comma) and new (pipe) format
        if (parts.length != 4) {
            parts = line.split(",");
        }

        if (parts.length != 4) {
            return null;
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String email = parts[2].trim();
            String roleStr = parts[3].trim();
            UserRole role = UserRole.fromString(roleStr);

            if (role == null) {
                role = UserRole.STUDENT; // Default fallback
            }

            return new User(id, name, email, role);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return id == user.id && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }
}
