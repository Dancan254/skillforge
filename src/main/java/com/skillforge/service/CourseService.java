package com.skillforge.service;

import com.skillforge.dao.CourseDao;
import com.skillforge.dao.CourseDaoImpl;
import com.skillforge.model.Course;
import com.skillforge.model.CourseLevel;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages course operations.
 *
 * Month 3 Improvements:
 * - Uses DAO pattern for data access
 * - Database persistence via JDBC
 * - Service layer focuses on business logic
 */
public class CourseService {

    private final CourseDao courseDao;

    public CourseService() {
        this.courseDao = new CourseDaoImpl();
    }

    /**
     * Constructor with dependency injection (useful for testing).
     */
    public CourseService(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    /**
     * Adds a new course to the system.
     */
    public Course addCourse(String title, String description, int instructorId,
                            CourseLevel level, int durationHours) {
        Course newCourse = new Course(0, title, description, instructorId, level, durationHours);
        return courseDao.save(newCourse);
    }

    /**
     * Overload for backward compatibility with String level.
     */
    public Course addCourse(String title, String description, int instructorId,
                            String level, int durationHours) {
        return addCourse(title, description, instructorId, CourseLevel.fromString(level), durationHours);
    }

    /**
     * Returns all courses as a List.
     */
    public List<Course> getAllCourses() {
        return courseDao.findAll();
    }

    /**
     * Returns all courses sorted by title.
     */
    public List<Course> getAllCoursesSortedByTitle() {
        return courseDao.findAll().stream()
                .sorted(Comparator.comparing(Course::getTitle))
                .collect(Collectors.toList());
    }

    /**
     * Returns all courses sorted by level (easiest first).
     */
    public List<Course> getAllCoursesSortedByLevel() {
        return courseDao.findAll().stream()
                .sorted(Comparator.comparing(c -> c.getLevel().getOrder()))
                .collect(Collectors.toList());
    }

    /**
     * Finds a course by ID.
     */
    public Optional<Course> findByIdOptional(int id) {
        return courseDao.findById(id);
    }

    /**
     * Finds a course by ID (returns null if not found - for backward compatibility).
     */
    public Course findById(int id) {
        return findByIdOptional(id).orElse(null);
    }

    /**
     * Finds a course by title (case-insensitive).
     */
    public Optional<Course> findByTitleOptional(String title) {
        if (title == null || title.isBlank()) {
            return Optional.empty();
        }
        return courseDao.findByTitle(title.trim());
    }

    /**
     * Finds a course by title (returns null if not found - for backward compatibility).
     */
    public Course findByTitle(String title) {
        return findByTitleOptional(title).orElse(null);
    }

    /**
     * Finds all courses by instructor ID.
     */
    public List<Course> findByInstructor(int instructorId) {
        return courseDao.findByInstructorId(instructorId);
    }

    /**
     * Finds all courses by level.
     */
    public List<Course> findByLevel(CourseLevel level) {
        return courseDao.findByLevel(level);
    }

    /**
     * Overload for backward compatibility with String level.
     */
    public List<Course> findByLevel(String level) {
        CourseLevel courseLevel = CourseLevel.fromString(level);
        return courseLevel != null ? findByLevel(courseLevel) : List.of();
    }

    /**
     * Updates an existing course.
     */
    public boolean updateCourse(int id, String title, String description,
                                Integer instructorId, CourseLevel level, Integer durationHours) {
        Optional<Course> courseOpt = findByIdOptional(id);

        if (courseOpt.isEmpty()) {
            return false;
        }

        Course existingCourse = courseOpt.get();

        String newTitle = (title != null && !title.isBlank()) ? title : existingCourse.getTitle();
        String newDescription = (description != null && !description.isBlank()) ? description : existingCourse.getDescription();
        int newInstructorId = (instructorId != null && instructorId > 0) ? instructorId : existingCourse.getInstructorId();
        CourseLevel newLevel = (level != null) ? level : existingCourse.getLevel();
        int newDurationHours = (durationHours != null && durationHours > 0) ? durationHours : existingCourse.getDurationHours();

        Course updatedCourse = new Course(id, newTitle, newDescription, newInstructorId, newLevel, newDurationHours);
        return courseDao.update(updatedCourse);
    }

    /**
     * Overload for backward compatibility with String level.
     */
    public boolean updateCourse(int id, String title, String description,
                                Integer instructorId, String level, Integer durationHours) {
        CourseLevel courseLevel = (level != null) ? CourseLevel.fromString(level) : null;
        return updateCourse(id, title, description, instructorId, courseLevel, durationHours);
    }

    /**
     * Deletes a course by ID.
     */
    public boolean deleteCourse(int id) {
        return courseDao.deleteById(id);
    }

    /**
     * Returns the total number of courses.
     */
    public int getCount() {
        return (int) courseDao.count();
    }

    /**
     * Counts courses by level.
     */
    public long countByLevel(CourseLevel level) {
        return courseDao.countByLevel(level);
    }

    /**
     * Overload for backward compatibility with String level.
     */
    public long countByLevel(String level) {
        CourseLevel courseLevel = CourseLevel.fromString(level);
        return courseLevel != null ? countByLevel(courseLevel) : 0;
    }

    /**
     * Gets total duration of all courses.
     */
    public int getTotalDurationHours() {
        return courseDao.getTotalDurationHours();
    }

    /**
     * Checks if title is already taken by another course.
     */
    public boolean isTitleTaken(String title, int excludeCourseId) {
        return courseDao.isTitleTaken(title, excludeCourseId);
    }

    /**
     * Adds a course directly (used when loading from file - deprecated in Month 3).
     * For backward compatibility only.
     */
    @Deprecated
    public void addCourseDirect(Course course) {
        courseDao.save(course);
    }

    /**
     * Clears all courses (useful for testing).
     * Note: This is not implemented for database
     */
    public void clear() {
        // Not implemented for database persistence
    }
}
