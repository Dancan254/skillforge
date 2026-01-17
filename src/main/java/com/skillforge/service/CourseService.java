package com.skillforge.service;

import com.skillforge.model.Course;
import com.skillforge.model.CourseLevel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages course operations using ArrayList.
 *
 * Month 2 Improvements:
 * - Replaced arrays with ArrayList
 * - Uses Java Collections Framework
 * - Uses Optional for null-safe returns
 * - Uses Stream API for filtering and sorting
 * - Works with CourseLevel enum
 */
public class CourseService {

    private final List<Course> courses;
    private int nextId;

    public CourseService() {
        this.courses = new ArrayList<>();
        this.nextId = 1;
    }

    /**
     * Adds a new course to the system.
     */
    public Course addCourse(String title, String description, int instructorId,
                            CourseLevel level, int durationHours) {
        Course newCourse = new Course(nextId, title, description, instructorId, level, durationHours);
        courses.add(newCourse);
        nextId++;
        return newCourse;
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
        return new ArrayList<>(courses);
    }

    /**
     * Returns all courses sorted by title.
     */
    public List<Course> getAllCoursesSortedByTitle() {
        return courses.stream()
                .sorted(Comparator.comparing(Course::getTitle))
                .collect(Collectors.toList());
    }

    /**
     * Returns all courses sorted by level (easiest first).
     */
    public List<Course> getAllCoursesSortedByLevel() {
        return courses.stream()
                .sorted(Comparator.comparing(c -> c.getLevel().getOrder()))
                .collect(Collectors.toList());
    }

    /**
     * Finds a course by ID.
     */
    public Optional<Course> findByIdOptional(int id) {
        return courses.stream()
                .filter(course -> course.getId() == id)
                .findFirst();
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
        return courses.stream()
                .filter(course -> course.getTitle().equalsIgnoreCase(title.trim()))
                .findFirst();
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
        return courses.stream()
                .filter(course -> course.getInstructorId() == instructorId)
                .collect(Collectors.toList());
    }

    /**
     * Finds all courses by level.
     */
    public List<Course> findByLevel(CourseLevel level) {
        return courses.stream()
                .filter(course -> course.getLevel() == level)
                .collect(Collectors.toList());
    }

    /**
     * Overload for backward compatibility with String level.
     */
    public List<Course> findByLevel(String level) {
        CourseLevel courseLevel = CourseLevel.fromString(level);
        return courseLevel != null ? findByLevel(courseLevel) : new ArrayList<>();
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

        Course course = courseOpt.get();

        if (title != null && !title.isBlank()) {
            course.setTitle(title);
        }
        if (description != null && !description.isBlank()) {
            course.setDescription(description);
        }
        if (instructorId != null && instructorId > 0) {
            course.setInstructorId(instructorId);
        }
        if (level != null) {
            course.setLevel(level);
        }
        if (durationHours != null && durationHours > 0) {
            course.setDurationHours(durationHours);
        }

        return true;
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
        return courses.removeIf(course -> course.getId() == id);
    }

    /**
     * Returns the total number of courses.
     */
    public int getCount() {
        return courses.size();
    }

    /**
     * Counts courses by level.
     */
    public long countByLevel(CourseLevel level) {
        return courses.stream()
                .filter(course -> course.getLevel() == level)
                .count();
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
        return courses.stream()
                .mapToInt(Course::getDurationHours)
                .sum();
    }

    /**
     * Checks if title is already taken by another course.
     */
    public boolean isTitleTaken(String title, int excludeCourseId) {
        return courses.stream()
                .anyMatch(course -> course.getTitle().equalsIgnoreCase(title)
                        && course.getId() != excludeCourseId);
    }

    /**
     * Adds a course directly (used when loading from file).
     */
    public void addCourseDirect(Course course) {
        courses.add(course);

        if (course.getId() >= nextId) {
            nextId = course.getId() + 1;
        }
    }

    /**
     * Clears all courses (useful for testing).
     */
    public void clear() {
        courses.clear();
        nextId = 1;
    }
}
