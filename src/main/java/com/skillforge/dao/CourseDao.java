package com.skillforge.dao;

import com.skillforge.model.Course;
import com.skillforge.model.CourseLevel;

import java.util.List;
import java.util.Optional;

/**
 * DAO interface for Course entity operations.
 *
 * Month 3: Extends GenericDao with Course-specific queries.
 */
public interface CourseDao extends GenericDao<Course, Integer> {

    /**
     * Finds a course by its title.
     *
     * @param title The title to search for
     * @return Optional containing the course, or empty if not found
     */
    Optional<Course> findByTitle(String title);

    /**
     * Finds all courses taught by a specific instructor.
     *
     * @param instructorId The instructor's user ID
     * @return List of courses by that instructor
     */
    List<Course> findByInstructorId(int instructorId);

    /**
     * Finds all courses at a specific level.
     *
     * @param level The course level
     * @return List of courses at that level
     */
    List<Course> findByLevel(CourseLevel level);

    /**
     * Checks if a title is already in use.
     *
     * @param title The title to check
     * @param excludeCourseId Course ID to exclude (for updates)
     * @return true if title is taken by another course
     */
    boolean isTitleTaken(String title, int excludeCourseId);

    /**
     * Counts courses by level.
     *
     * @param level The level to count
     * @return Number of courses at that level
     */
    long countByLevel(CourseLevel level);

    /**
     * Gets total duration of all courses.
     *
     * @return Total hours across all courses
     */
    int getTotalDurationHours();
}
