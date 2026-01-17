package com.skillforge.model;

/**
 * Enum representing enrollment status.
 *
 * Month 2: Type-safe enum for status tracking.
 */
public enum EnrollmentStatus {

    ACTIVE("Active", true),
    COMPLETED("Completed", false),
    CANCELLED("Cancelled", false);

    private final String displayName;
    private final boolean canUpdateProgress;

    EnrollmentStatus(String displayName, boolean canUpdateProgress) {
        this.displayName = displayName;
        this.canUpdateProgress = canUpdateProgress;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Checks if progress can be updated for this status.
     */
    public boolean canUpdateProgress() {
        return canUpdateProgress;
    }

    /**
     * Parses a string to EnrollmentStatus (case-insensitive).
     */
    public static EnrollmentStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return EnrollmentStatus.valueOf(value.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
