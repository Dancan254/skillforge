package com.skillforge.service;

import com.skillforge.model.Enrollment;
import com.skillforge.model.EnrollmentStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages enrollment operations using ArrayList.
 *
 * Month 2 Improvements:
 * - Replaced arrays with ArrayList
 * - Uses Java Collections Framework
 * - Uses Optional for null-safe returns
 * - Uses Stream API for filtering
 * - Works with EnrollmentStatus enum
 */
public class EnrollmentService {

    private final List<Enrollment> enrollments;
    private int nextId;

    public EnrollmentService() {
        this.enrollments = new ArrayList<>();
        this.nextId = 1;
    }

    /**
     * Enrolls a user in a course.
     * Returns null if the user is already enrolled in the course (and not cancelled).
     */
    public Enrollment enrollUser(int userId, int courseId) {
        if (isEnrolled(userId, courseId)) {
            return null;
        }

        Enrollment enrollment = new Enrollment(nextId, userId, courseId);
        enrollments.add(enrollment);
        nextId++;

        return enrollment;
    }

    /**
     * Checks if a user is actively enrolled in a specific course.
     */
    public boolean isEnrolled(int userId, int courseId) {
        return enrollments.stream()
                .anyMatch(e -> e.getUserId() == userId
                        && e.getCourseId() == courseId
                        && !e.isCancelled());
    }

    /**
     * Returns all enrollments as a List.
     */
    public List<Enrollment> getAllEnrollments() {
        return new ArrayList<>(enrollments);
    }

    /**
     * Returns only active enrollments.
     */
    public List<Enrollment> getActiveEnrollments() {
        return enrollments.stream()
                .filter(Enrollment::isActive)
                .collect(Collectors.toList());
    }

    /**
     * Finds an enrollment by ID.
     */
    public Optional<Enrollment> findByIdOptional(int id) {
        return enrollments.stream()
                .filter(e -> e.getId() == id)
                .findFirst();
    }

    /**
     * Finds an enrollment by ID (returns null if not found - for backward compatibility).
     */
    public Enrollment findById(int id) {
        return findByIdOptional(id).orElse(null);
    }

    /**
     * Finds all enrollments for a specific user.
     */
    public List<Enrollment> findByUserId(int userId) {
        return enrollments.stream()
                .filter(e -> e.getUserId() == userId)
                .collect(Collectors.toList());
    }

    /**
     * Finds active enrollments for a specific user.
     */
    public List<Enrollment> findActiveByUserId(int userId) {
        return enrollments.stream()
                .filter(e -> e.getUserId() == userId && e.isActive())
                .collect(Collectors.toList());
    }

    /**
     * Finds all enrollments for a specific course.
     */
    public List<Enrollment> findByCourseId(int courseId) {
        return enrollments.stream()
                .filter(e -> e.getCourseId() == courseId)
                .collect(Collectors.toList());
    }

    /**
     * Finds active enrollments for a specific course.
     */
    public List<Enrollment> findActiveByCourseId(int courseId) {
        return enrollments.stream()
                .filter(e -> e.getCourseId() == courseId && e.isActive())
                .collect(Collectors.toList());
    }

    /**
     * Finds enrollments by status.
     */
    public List<Enrollment> findByStatus(EnrollmentStatus status) {
        return enrollments.stream()
                .filter(e -> e.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Updates progress for an enrollment.
     */
    public boolean updateProgress(int enrollmentId, int progressPercent) {
        Optional<Enrollment> enrollmentOpt = findByIdOptional(enrollmentId);

        if (enrollmentOpt.isEmpty()) {
            return false;
        }

        Enrollment enrollment = enrollmentOpt.get();

        if (!enrollment.canUpdateProgress()) {
            return false;
        }

        enrollment.setProgressPercent(progressPercent);
        return true;
    }

    /**
     * Cancels an enrollment.
     */
    public boolean cancelEnrollment(int enrollmentId) {
        Optional<Enrollment> enrollmentOpt = findByIdOptional(enrollmentId);

        if (enrollmentOpt.isEmpty()) {
            return false;
        }

        Enrollment enrollment = enrollmentOpt.get();

        if (enrollment.isCancelled()) {
            return false; // Already cancelled
        }

        enrollment.cancel();
        return true;
    }

    /**
     * Returns the total number of enrollments.
     */
    public int getCount() {
        return enrollments.size();
    }

    /**
     * Counts enrollments by status.
     */
    public long countByStatus(EnrollmentStatus status) {
        return enrollments.stream()
                .filter(e -> e.getStatus() == status)
                .count();
    }

    /**
     * Overload for backward compatibility with String status.
     */
    public long countByStatus(String status) {
        EnrollmentStatus enrollmentStatus = EnrollmentStatus.fromString(status);
        return enrollmentStatus != null ? countByStatus(enrollmentStatus) : 0;
    }

    /**
     * Gets average progress for a course (active enrollments only).
     */
    public double getAverageProgressForCourse(int courseId) {
        return enrollments.stream()
                .filter(e -> e.getCourseId() == courseId && e.isActive())
                .mapToInt(Enrollment::getProgressPercent)
                .average()
                .orElse(0.0);
    }

    /**
     * Gets number of completions for a course.
     */
    public long getCompletionCountForCourse(int courseId) {
        return enrollments.stream()
                .filter(e -> e.getCourseId() == courseId && e.isCompleted())
                .count();
    }

    /**
     * Adds an enrollment directly (used when loading from file).
     */
    public void addEnrollmentDirect(Enrollment enrollment) {
        enrollments.add(enrollment);

        if (enrollment.getId() >= nextId) {
            nextId = enrollment.getId() + 1;
        }
    }

    /**
     * Clears all enrollments (useful for testing).
     */
    public void clear() {
        enrollments.clear();
        nextId = 1;
    }
}
