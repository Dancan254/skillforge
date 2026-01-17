package com.skillforge.model;

/**
 * Enum representing the different types of users in the system.
 *
 * Month 2: Demonstrates type-safe enums vs String constants.
 * Benefits:
 * - Compile-time type checking
 * - No typos possible
 * - Can add behavior to each role
 */
public enum UserRole {

    STUDENT("Student", "Can enroll in courses and track progress"),
    INSTRUCTOR("Instructor", "Can create and manage courses"),
    ADMIN("Admin", "Full system access");

    private final String displayName;
    private final String description;

    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Parses a string to UserRole (case-insensitive).
     * Returns null if no match found.
     */
    public static UserRole fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return UserRole.valueOf(value.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
