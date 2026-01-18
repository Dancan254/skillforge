package com.skillforge.service;

import com.skillforge.dao.EnrollmentDao;
import com.skillforge.dao.EnrollmentDaoImpl;
import com.skillforge.model.Enrollment;
import com.skillforge.model.EnrollmentStatus;

import java.util.List;
import java.util.Optional;

/**
 * Manages enrollment operations.
 *
 * Month 3 Improvements:
 * - Uses DAO pattern for data access
 * - Database persistence via JDBC
 * - Service layer focuses on business logic
 */
public class EnrollmentService {

    private final EnrollmentDao enrollmentDao;

    public EnrollmentService() {
        this.enrollmentDao = new EnrollmentDaoImpl();
    }

    /**
     * Constructor with dependency injection (useful for testing).
     */
    public EnrollmentService(EnrollmentDao enrollmentDao) {
        this.enrollmentDao = enrollmentDao;
    }

    /**
     * Enrolls a user in a course.
     * Returns null if the user is already enrolled in the course (and not cancelled).
     */
    public Enrollment enrollUser(int userId, int courseId) {
        if (isEnrolled(userId, courseId)) {
            return null;
        }

        Enrollment enrollment = new Enrollment(0, userId, courseId);
        return enrollmentDao.save(enrollment);
    }

    /**
     * Checks if a user is actively enrolled in a specific course.
     */
    public boolean isEnrolled(int userId, int courseId) {
        return enrollmentDao.isEnrolled(userId, courseId);
    }

    /**
     * Returns all enrollments as a List.
     */
    public List<Enrollment> getAllEnrollments() {
        return enrollmentDao.findAll();
    }

    /**
     * Returns only active enrollments.
     */
    public List<Enrollment> getActiveEnrollments() {
        return enrollmentDao.findByStatus(EnrollmentStatus.ACTIVE);
    }

    /**
     * Finds an enrollment by ID.
     */
    public Optional<Enrollment> findByIdOptional(int id) {
        return enrollmentDao.findById(id);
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
        return enrollmentDao.findByUserId(userId);
    }

    /**
     * Finds active enrollments for a specific user.
     */
    public List<Enrollment> findActiveByUserId(int userId) {
        return enrollmentDao.findActiveByUserId(userId);
    }

    /**
     * Finds all enrollments for a specific course.
     */
    public List<Enrollment> findByCourseId(int courseId) {
        return enrollmentDao.findByCourseId(courseId);
    }

    /**
     * Finds active enrollments for a specific course.
     */
    public List<Enrollment> findActiveByCourseId(int courseId) {
        return enrollmentDao.findActiveByCourseId(courseId);
    }

    /**
     * Finds enrollments by status.
     */
    public List<Enrollment> findByStatus(EnrollmentStatus status) {
        return enrollmentDao.findByStatus(status);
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

        // Clamp progress between 0 and 100
        int clampedProgress = Math.max(0, Math.min(100, progressPercent));

        // Check if completing
        if (clampedProgress == 100 && enrollment.getStatus() == EnrollmentStatus.ACTIVE) {
            enrollmentDao.updateStatus(enrollmentId, EnrollmentStatus.COMPLETED);
        }

        return enrollmentDao.updateProgress(enrollmentId, clampedProgress);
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

        return enrollmentDao.updateStatus(enrollmentId, EnrollmentStatus.CANCELLED);
    }

    /**
     * Returns the total number of enrollments.
     */
    public int getCount() {
        return (int) enrollmentDao.count();
    }

    /**
     * Counts enrollments by status.
     */
    public long countByStatus(EnrollmentStatus status) {
        return enrollmentDao.countByStatus(status);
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
        List<Enrollment> activeEnrollments = enrollmentDao.findActiveByCourseId(courseId);
        if (activeEnrollments.isEmpty()) {
            return 0.0;
        }
        return activeEnrollments.stream()
                .mapToInt(Enrollment::getProgressPercent)
                .average()
                .orElse(0.0);
    }

    /**
     * Gets number of completions for a course.
     */
    public long getCompletionCountForCourse(int courseId) {
        return enrollmentDao.findByCourseId(courseId).stream()
                .filter(Enrollment::isCompleted)
                .count();
    }

    /**
     * Adds an enrollment directly (used when loading from file - deprecated in Month 3).
     * For backward compatibility only.
     */
    @Deprecated
    public void addEnrollmentDirect(Enrollment enrollment) {
        enrollmentDao.save(enrollment);
    }

    /**
     * Clears all enrollments (useful for testing).
     * Note: This is not implemented for database
     */
    public void clear() {
        // Not implemented for database persistence
    }
}
