package com.skillforge.model;

import java.util.Objects;

/**
 * Represents a course in the SkillForge system.
 *
 * Month 2 Improvements:
 * - Extends Entity base class
 * - Implements Persistable interface
 * - Uses CourseLevel enum instead of String constants
 * - Proper encapsulation with validation
 */
public class Course extends Entity implements Persistable {

    private String title;
    private String description;
    private int instructorId;
    private CourseLevel level;
    private int durationHours;

    public Course(int id, String title, String description, int instructorId,
                  CourseLevel level, int durationHours) {
        super(id);
        setTitle(title);
        setDescription(description);
        setInstructorId(instructorId);
        setLevel(level);
        setDurationHours(durationHours);
    }

    // Convenience constructor with String level (for backward compatibility)
    public Course(int id, String title, String description, int instructorId,
                  String level, int durationHours) {
        this(id, title, description, instructorId, CourseLevel.fromString(level), durationHours);
    }

    // Getters
    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getInstructorId() {
        return instructorId;
    }

    public CourseLevel getLevel() {
        return level;
    }

    /**
     * Returns level as String for backward compatibility.
     */
    public String getLevelString() {
        return level != null ? level.name() : null;
    }

    public int getDurationHours() {
        return durationHours;
    }

    // Setters with validation
    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.title = title.trim();
    }

    public void setDescription(String description) {
        this.description = (description != null) ? description.trim() : "No description provided.";
    }

    public void setInstructorId(int instructorId) {
        if (instructorId < 1) {
            throw new IllegalArgumentException("Invalid instructor ID");
        }
        this.instructorId = instructorId;
    }

    public void setLevel(CourseLevel level) {
        this.level = (level != null) ? level : CourseLevel.BEGINNER;
    }

    public void setDurationHours(int durationHours) {
        this.durationHours = Math.max(1, durationHours);
    }

    /**
     * Checks if this course is harder than another course.
     */
    public boolean isHarderThan(Course other) {
        return this.level.isHarderThan(other.level);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Title: %s | Level: %s | Duration: %dh | Instructor ID: %d",
                id, title, level.getDisplayName(), durationHours, instructorId);
    }

    /**
     * Returns a detailed view of the course.
     */
    public String toDetailedString() {
        return String.format("""
                Course ID: %d
                Title: %s
                Description: %s
                Level: %s
                Duration: %d hours
                Instructor ID: %d""",
                id, title, description, level.getDisplayName(), durationHours, instructorId);
    }

    @Override
    public String toFileString() {
        return String.join(Persistable.getDelimiter(),
                String.valueOf(id),
                title,
                description,
                String.valueOf(instructorId),
                level.name(),
                String.valueOf(durationHours)
        );
    }

    /**
     * Creates a Course from a file string.
     * Expected format: id|title|description|instructorId|level|durationHours
     */
    public static Course fromFileString(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }

        String[] parts = line.split("\\|");

        if (parts.length != 6) {
            return null;
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            String title = parts[1].trim();
            String description = parts[2].trim();
            int instructorId = Integer.parseInt(parts[3].trim());
            CourseLevel level = CourseLevel.fromString(parts[4].trim());
            int durationHours = Integer.parseInt(parts[5].trim());

            if (level == null) {
                level = CourseLevel.BEGINNER;
            }

            return new Course(id, title, description, instructorId, level, durationHours);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Course course = (Course) obj;
        return id == course.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
