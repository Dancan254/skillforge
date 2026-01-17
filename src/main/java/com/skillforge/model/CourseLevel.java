package com.skillforge.model;

/**
 * Enum representing course difficulty levels.
 *
 * Month 2: Type-safe enum with additional properties.
 */
public enum CourseLevel {

    BEGINNER(1, "Beginner", "No prior experience required"),
    INTERMEDIATE(2, "Intermediate", "Basic knowledge required"),
    ADVANCED(3, "Advanced", "Significant experience required");

    private final int order;
    private final String displayName;
    private final String description;

    CourseLevel(int order, String displayName, String description) {
        this.order = order;
        this.displayName = displayName;
        this.description = description;
    }

    public int getOrder() {
        return order;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Checks if this level is harder than another level.
     */
    public boolean isHarderThan(CourseLevel other) {
        return this.order > other.order;
    }

    /**
     * Parses a string to CourseLevel (case-insensitive).
     */
    public static CourseLevel fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return CourseLevel.valueOf(value.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
