package com.skillforge.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Represents an enrollment of a user (student) in a course.
 *
 * Month 1: Basic class with fields and simple methods.
 * Demonstrates working with dates in Java.
 */
public class Enrollment {

    // Enrollment status constants
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private int id;
    private int userId;
    private int courseId;
    private LocalDate enrollmentDate;
    private String status;
    private int progressPercent;

    // Constructor
    public Enrollment(int id, int userId, int courseId, LocalDate enrollmentDate, String status, int progressPercent) {
        this.id = id;
        this.userId = userId;
        this.courseId = courseId;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
        this.progressPercent = progressPercent;
    }

    // Convenience constructor for new enrollments
    public Enrollment(int id, int userId, int courseId) {
        this(id, userId, courseId, LocalDate.now(), STATUS_ACTIVE, 0);
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getCourseId() {
        return courseId;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public String getStatus() {
        return status;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    // Setters
    public void setStatus(String status) {
        this.status = status;
    }

    public void setProgressPercent(int progressPercent) {
        if (progressPercent < 0) {
            this.progressPercent = 0;
        } else if (progressPercent > 100) {
            this.progressPercent = 100;
        } else {
            this.progressPercent = progressPercent;
        }

        // Automatically mark as completed when progress reaches 100%
        if (this.progressPercent == 100 && this.status.equals(STATUS_ACTIVE)) {
            this.status = STATUS_COMPLETED;
        }
    }

    /**
     * Returns a formatted string representation of the enrollment.
     */
    @Override
    public String toString() {
        return String.format("ID: %d | User ID: %d | Course ID: %d | Date: %s | Status: %s | Progress: %d%%",
                id, userId, courseId, enrollmentDate.format(DATE_FORMAT), status, progressPercent);
    }

    /**
     * Converts enrollment data to a format suitable for file storage.
     * Format: id|userId|courseId|enrollmentDate|status|progressPercent
     */
    public String toFileString() {
        return id + "|" + userId + "|" + courseId + "|" + enrollmentDate.format(DATE_FORMAT)
                + "|" + status + "|" + progressPercent;
    }

    /**
     * Creates an Enrollment from a file string.
     * Expected format: id|userId|courseId|enrollmentDate|status|progressPercent
     */
    public static Enrollment fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 6) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            int userId = Integer.parseInt(parts[1].trim());
            int courseId = Integer.parseInt(parts[2].trim());
            LocalDate enrollmentDate = LocalDate.parse(parts[3].trim(), DATE_FORMAT);
            String status = parts[4].trim();
            int progressPercent = Integer.parseInt(parts[5].trim());
            return new Enrollment(id, userId, courseId, enrollmentDate, status, progressPercent);
        } catch (Exception e) {
            return null;
        }
    }
}
