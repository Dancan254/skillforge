package com.skillforge.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Represents an enrollment of a user (student) in a course.
 *
 * Month 2 Improvements:
 * - Extends Entity base class
 * - Implements Persistable interface
 * - Uses EnrollmentStatus enum
 * - Proper encapsulation with validation
 */
public class Enrollment extends Entity implements Persistable {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private int userId;
    private int courseId;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;
    private int progressPercent;

    public Enrollment(int id, int userId, int courseId, LocalDate enrollmentDate,
                      EnrollmentStatus status, int progressPercent) {
        super(id);
        setUserId(userId);
        setCourseId(courseId);
        this.enrollmentDate = (enrollmentDate != null) ? enrollmentDate : LocalDate.now();
        setStatus(status);
        setProgressPercent(progressPercent);
    }

    // Convenience constructor with String status (for backward compatibility)
    public Enrollment(int id, int userId, int courseId, LocalDate enrollmentDate,
                      String status, int progressPercent) {
        this(id, userId, courseId, enrollmentDate, EnrollmentStatus.fromString(status), progressPercent);
    }

    // Convenience constructor for new enrollments
    public Enrollment(int id, int userId, int courseId) {
        this(id, userId, courseId, LocalDate.now(), EnrollmentStatus.ACTIVE, 0);
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public int getCourseId() {
        return courseId;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    /**
     * Returns status as String for backward compatibility.
     */
    public String getStatusString() {
        return status != null ? status.name() : null;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    // Setters with validation
    public void setUserId(int userId) {
        if (userId < 1) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        this.userId = userId;
    }

    public void setCourseId(int courseId) {
        if (courseId < 1) {
            throw new IllegalArgumentException("Invalid course ID");
        }
        this.courseId = courseId;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = (status != null) ? status : EnrollmentStatus.ACTIVE;
    }

    /**
     * Sets progress percentage with auto-completion logic.
     * When progress reaches 100%, status is automatically set to COMPLETED.
     */
    public void setProgressPercent(int progressPercent) {
        this.progressPercent = Math.max(0, Math.min(100, progressPercent));

        // Auto-complete when progress reaches 100%
        if (this.progressPercent == 100 && this.status == EnrollmentStatus.ACTIVE) {
            this.status = EnrollmentStatus.COMPLETED;
        }
    }

    /**
     * Checks if progress can be updated.
     */
    public boolean canUpdateProgress() {
        return status.canUpdateProgress();
    }

    /**
     * Checks if enrollment is active.
     */
    public boolean isActive() {
        return status == EnrollmentStatus.ACTIVE;
    }

    /**
     * Checks if enrollment is completed.
     */
    public boolean isCompleted() {
        return status == EnrollmentStatus.COMPLETED;
    }

    /**
     * Checks if enrollment is cancelled.
     */
    public boolean isCancelled() {
        return status == EnrollmentStatus.CANCELLED;
    }

    /**
     * Cancels this enrollment.
     */
    public void cancel() {
        this.status = EnrollmentStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | User ID: %d | Course ID: %d | Date: %s | Status: %s | Progress: %d%%",
                id, userId, courseId, enrollmentDate.format(DATE_FORMAT),
                status.getDisplayName(), progressPercent);
    }

    @Override
    public String toFileString() {
        return String.join(Persistable.getDelimiter(),
                String.valueOf(id),
                String.valueOf(userId),
                String.valueOf(courseId),
                enrollmentDate.format(DATE_FORMAT),
                status.name(),
                String.valueOf(progressPercent)
        );
    }

    /**
     * Creates an Enrollment from a file string.
     * Expected format: id|userId|courseId|enrollmentDate|status|progressPercent
     */
    public static Enrollment fromFileString(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }

        String[] parts = line.split("\\|");

        if (parts.length != 6) {
            return null;
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            int userId = Integer.parseInt(parts[1].trim());
            int courseId = Integer.parseInt(parts[2].trim());
            LocalDate enrollmentDate = LocalDate.parse(parts[3].trim(), DATE_FORMAT);
            EnrollmentStatus status = EnrollmentStatus.fromString(parts[4].trim());
            int progressPercent = Integer.parseInt(parts[5].trim());

            if (status == null) {
                status = EnrollmentStatus.ACTIVE;
            }

            return new Enrollment(id, userId, courseId, enrollmentDate, status, progressPercent);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Enrollment that = (Enrollment) obj;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
