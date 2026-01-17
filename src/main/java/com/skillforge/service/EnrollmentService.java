package com.skillforge.service;

import com.skillforge.model.Enrollment;

/**
 * Manages enrollment operations using arrays.
 *
 * Month 1: Learning array manipulation with more complex queries.
 * In Month 2, we'll improve this with Collections.
 */
public class EnrollmentService {

    private Enrollment[] enrollments;
    private int count;
    private int nextId;

    private static final int INITIAL_CAPACITY = 20;

    public EnrollmentService() {
        this.enrollments = new Enrollment[INITIAL_CAPACITY];
        this.count = 0;
        this.nextId = 1;
    }

    /**
     * Enrolls a user in a course.
     * Returns null if the user is already enrolled in the course.
     */
    public Enrollment enrollUser(int userId, int courseId) {
        // Check if already enrolled
        if (isEnrolled(userId, courseId)) {
            return null;
        }

        if (count >= enrollments.length) {
            resizeArray();
        }

        Enrollment enrollment = new Enrollment(nextId, userId, courseId);
        enrollments[count] = enrollment;
        count++;
        nextId++;

        return enrollment;
    }

    /**
     * Checks if a user is enrolled in a specific course.
     */
    public boolean isEnrolled(int userId, int courseId) {
        for (int i = 0; i < count; i++) {
            if (enrollments[i].getUserId() == userId
                    && enrollments[i].getCourseId() == courseId
                    && !enrollments[i].getStatus().equals(Enrollment.STATUS_CANCELLED)) {
                return true;
            }
        }
        return false;
    }

    private void resizeArray() {
        int newCapacity = enrollments.length * 2;
        Enrollment[] newArray = new Enrollment[newCapacity];

        for (int i = 0; i < count; i++) {
            newArray[i] = enrollments[i];
        }

        enrollments = newArray;
        System.out.println("(Enrollment array resized to " + newCapacity + " slots)");
    }

    /**
     * Returns all enrollments.
     */
    public Enrollment[] getAllEnrollments() {
        Enrollment[] result = new Enrollment[count];
        for (int i = 0; i < count; i++) {
            result[i] = enrollments[i];
        }
        return result;
    }

    /**
     * Finds an enrollment by ID.
     */
    public Enrollment findById(int id) {
        for (int i = 0; i < count; i++) {
            if (enrollments[i].getId() == id) {
                return enrollments[i];
            }
        }
        return null;
    }

    /**
     * Finds all enrollments for a specific user.
     */
    public Enrollment[] findByUserId(int userId) {
        int matchCount = 0;
        for (int i = 0; i < count; i++) {
            if (enrollments[i].getUserId() == userId) {
                matchCount++;
            }
        }

        Enrollment[] result = new Enrollment[matchCount];
        int index = 0;
        for (int i = 0; i < count; i++) {
            if (enrollments[i].getUserId() == userId) {
                result[index] = enrollments[i];
                index++;
            }
        }

        return result;
    }

    /**
     * Finds all enrollments for a specific course.
     */
    public Enrollment[] findByCourseId(int courseId) {
        int matchCount = 0;
        for (int i = 0; i < count; i++) {
            if (enrollments[i].getCourseId() == courseId) {
                matchCount++;
            }
        }

        Enrollment[] result = new Enrollment[matchCount];
        int index = 0;
        for (int i = 0; i < count; i++) {
            if (enrollments[i].getCourseId() == courseId) {
                result[index] = enrollments[i];
                index++;
            }
        }

        return result;
    }

    /**
     * Updates progress for an enrollment.
     */
    public boolean updateProgress(int enrollmentId, int progressPercent) {
        Enrollment enrollment = findById(enrollmentId);
        if (enrollment == null) {
            return false;
        }

        enrollment.setProgressPercent(progressPercent);
        return true;
    }

    /**
     * Cancels an enrollment.
     */
    public boolean cancelEnrollment(int enrollmentId) {
        Enrollment enrollment = findById(enrollmentId);
        if (enrollment == null) {
            return false;
        }

        enrollment.setStatus(Enrollment.STATUS_CANCELLED);
        return true;
    }

    /**
     * Returns the total number of enrollments.
     */
    public int getCount() {
        return count;
    }

    /**
     * Counts enrollments by status.
     */
    public int countByStatus(String status) {
        int statusCount = 0;
        for (int i = 0; i < count; i++) {
            if (enrollments[i].getStatus().equalsIgnoreCase(status)) {
                statusCount++;
            }
        }
        return statusCount;
    }

    /**
     * Adds an enrollment directly (used when loading from file).
     */
    public void addEnrollmentDirect(Enrollment enrollment) {
        if (count >= enrollments.length) {
            resizeArray();
        }
        enrollments[count] = enrollment;
        count++;

        if (enrollment.getId() >= nextId) {
            nextId = enrollment.getId() + 1;
        }
    }
}
