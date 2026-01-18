package com.skillforge.dao;

import com.skillforge.model.Enrollment;
import com.skillforge.model.EnrollmentStatus;

import java.util.List;
import java.util.Optional;

/**
 * DAO interface for Enrollment entity operations.
 *
 * Month 3: Extends GenericDao with Enrollment-specific queries.
 */
public interface EnrollmentDao extends GenericDao<Enrollment, Integer> {

    /**
     * Finds all enrollments for a specific user.
     *
     * @param userId The user's ID
     * @return List of user's enrollments
     */
    List<Enrollment> findByUserId(int userId);

    /**
     * Finds all enrollments for a specific course.
     *
     * @param courseId The course's ID
     * @return List of course enrollments
     */
    List<Enrollment> findByCourseId(int courseId);

    /**
     * Finds enrollments by status.
     *
     * @param status The enrollment status
     * @return List of enrollments with that status
     */
    List<Enrollment> findByStatus(EnrollmentStatus status);

    /**
     * Finds a specific user's enrollment in a specific course.
     *
     * @param userId The user's ID
     * @param courseId The course's ID
     * @return Optional containing the enrollment, or empty if not found
     */
    Optional<Enrollment> findByUserIdAndCourseId(int userId, int courseId);

    /**
     * Checks if a user is enrolled in a course (non-cancelled).
     *
     * @param userId The user's ID
     * @param courseId The course's ID
     * @return true if actively enrolled
     */
    boolean isEnrolled(int userId, int courseId);

    /**
     * Updates only the progress of an enrollment.
     *
     * @param enrollmentId The enrollment ID
     * @param progress The new progress percentage
     * @return true if update was successful
     */
    boolean updateProgress(int enrollmentId, int progress);

    /**
     * Updates only the status of an enrollment.
     *
     * @param enrollmentId The enrollment ID
     * @param status The new status
     * @return true if update was successful
     */
    boolean updateStatus(int enrollmentId, EnrollmentStatus status);

    /**
     * Counts enrollments by status.
     *
     * @param status The status to count
     * @return Number of enrollments with that status
     */
    long countByStatus(EnrollmentStatus status);

    /**
     * Gets active enrollments for a user.
     *
     * @param userId The user's ID
     * @return List of active enrollments
     */
    List<Enrollment> findActiveByUserId(int userId);

    /**
     * Gets active enrollments for a course.
     *
     * @param courseId The course's ID
     * @return List of active enrollments
     */
    List<Enrollment> findActiveByCourseId(int courseId);
}
