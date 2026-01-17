package com.skillforge.service;

import com.skillforge.model.Course;

/**
 * Manages course operations using arrays.
 *
 * Month 1: Learning array manipulation, resizing, and basic CRUD.
 * In Month 2, we'll replace this with Collections for better flexibility.
 */
public class CourseService {

    private Course[] courses;
    private int count;
    private int nextId;

    private static final int INITIAL_CAPACITY = 10;

    public CourseService() {
        this.courses = new Course[INITIAL_CAPACITY];
        this.count = 0;
        this.nextId = 1;
    }

    /**
     * Adds a new course to the system.
     */
    public Course addCourse(String title, String description, int instructorId, String level, int durationHours) {
        if (count >= courses.length) {
            resizeArray();
        }

        Course newCourse = new Course(nextId, title, description, instructorId, level, durationHours);
        courses[count] = newCourse;
        count++;
        nextId++;

        return newCourse;
    }

    /**
     * Doubles the array capacity when full.
     */
    private void resizeArray() {
        int newCapacity = courses.length * 2;
        Course[] newArray = new Course[newCapacity];

        for (int i = 0; i < count; i++) {
            newArray[i] = courses[i];
        }

        courses = newArray;
        System.out.println("(Course array resized to " + newCapacity + " slots)");
    }

    /**
     * Returns all courses as an array.
     */
    public Course[] getAllCourses() {
        Course[] result = new Course[count];
        for (int i = 0; i < count; i++) {
            result[i] = courses[i];
        }
        return result;
    }

    /**
     * Finds a course by its ID.
     */
    public Course findById(int id) {
        for (int i = 0; i < count; i++) {
            if (courses[i].getId() == id) {
                return courses[i];
            }
        }
        return null;
    }

    /**
     * Finds a course by its title (case-insensitive).
     */
    public Course findByTitle(String title) {
        for (int i = 0; i < count; i++) {
            if (courses[i].getTitle().equalsIgnoreCase(title)) {
                return courses[i];
            }
        }
        return null;
    }

    /**
     * Finds all courses by instructor ID.
     */
    public Course[] findByInstructor(int instructorId) {
        // First, count how many courses match
        int matchCount = 0;
        for (int i = 0; i < count; i++) {
            if (courses[i].getInstructorId() == instructorId) {
                matchCount++;
            }
        }

        // Create result array and fill it
        Course[] result = new Course[matchCount];
        int index = 0;
        for (int i = 0; i < count; i++) {
            if (courses[i].getInstructorId() == instructorId) {
                result[index] = courses[i];
                index++;
            }
        }

        return result;
    }

    /**
     * Finds all courses by level.
     */
    public Course[] findByLevel(String level) {
        int matchCount = 0;
        for (int i = 0; i < count; i++) {
            if (courses[i].getLevel().equalsIgnoreCase(level)) {
                matchCount++;
            }
        }

        Course[] result = new Course[matchCount];
        int index = 0;
        for (int i = 0; i < count; i++) {
            if (courses[i].getLevel().equalsIgnoreCase(level)) {
                result[index] = courses[i];
                index++;
            }
        }

        return result;
    }

    /**
     * Updates an existing course.
     */
    public boolean updateCourse(int id, String title, String description, Integer instructorId,
                                String level, Integer durationHours) {
        Course course = findById(id);
        if (course == null) {
            return false;
        }

        if (title != null && !title.isBlank()) {
            course.setTitle(title);
        }
        if (description != null && !description.isBlank()) {
            course.setDescription(description);
        }
        if (instructorId != null) {
            course.setInstructorId(instructorId);
        }
        if (level != null && !level.isBlank()) {
            course.setLevel(level);
        }
        if (durationHours != null && durationHours > 0) {
            course.setDurationHours(durationHours);
        }

        return true;
    }

    /**
     * Deletes a course by ID.
     */
    public boolean deleteCourse(int id) {
        int indexToDelete = -1;

        for (int i = 0; i < count; i++) {
            if (courses[i].getId() == id) {
                indexToDelete = i;
                break;
            }
        }

        if (indexToDelete == -1) {
            return false;
        }

        // Shift elements
        for (int i = indexToDelete; i < count - 1; i++) {
            courses[i] = courses[i + 1];
        }

        courses[count - 1] = null;
        count--;

        return true;
    }

    /**
     * Returns the total number of courses.
     */
    public int getCount() {
        return count;
    }

    /**
     * Counts courses by level.
     */
    public int countByLevel(String level) {
        int levelCount = 0;
        for (int i = 0; i < count; i++) {
            if (courses[i].getLevel().equalsIgnoreCase(level)) {
                levelCount++;
            }
        }
        return levelCount;
    }

    /**
     * Adds a course directly (used when loading from file).
     */
    public void addCourseDirect(Course course) {
        if (count >= courses.length) {
            resizeArray();
        }
        courses[count] = course;
        count++;

        if (course.getId() >= nextId) {
            nextId = course.getId() + 1;
        }
    }
}
