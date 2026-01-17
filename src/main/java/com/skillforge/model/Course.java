package com.skillforge.model;

/**
 * Represents a course in the SkillForge system.
 *
 * Month 1: Basic class with fields and simple methods.
 * We'll improve this with proper OOP in Month 2.
 */
public class Course {

    // Course difficulty levels as constants
    public static final String LEVEL_BEGINNER = "BEGINNER";
    public static final String LEVEL_INTERMEDIATE = "INTERMEDIATE";
    public static final String LEVEL_ADVANCED = "ADVANCED";

    private int id;
    private String title;
    private String description;
    private int instructorId;
    private String level;
    private int durationHours;

    // Constructor
    public Course(int id, String title, String description, int instructorId, String level, int durationHours) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.instructorId = instructorId;
        this.level = level;
        this.durationHours = durationHours;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getInstructorId() {
        return instructorId;
    }

    public String getLevel() {
        return level;
    }

    public int getDurationHours() {
        return durationHours;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setInstructorId(int instructorId) {
        this.instructorId = instructorId;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public void setDurationHours(int durationHours) {
        this.durationHours = durationHours;
    }

    /**
     * Returns a formatted string representation of the course.
     */
    @Override
    public String toString() {
        return String.format("ID: %d | Title: %s | Level: %s | Duration: %dh | Instructor ID: %d",
                id, title, level, durationHours, instructorId);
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
                id, title, description, level, durationHours, instructorId);
    }

    /**
     * Converts course data to a format suitable for file storage.
     * Format: id,title,description,instructorId,level,durationHours
     * Note: We use | as delimiter since description might contain commas.
     */
    public String toFileString() {
        return id + "|" + title + "|" + description + "|" + instructorId + "|" + level + "|" + durationHours;
    }

    /**
     * Creates a Course from a file string.
     * Expected format: id|title|description|instructorId|level|durationHours
     */
    public static Course fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 6) {
            return null;
        }
        int id = Integer.parseInt(parts[0].trim());
        String title = parts[1].trim();
        String description = parts[2].trim();
        int instructorId = Integer.parseInt(parts[3].trim());
        String level = parts[4].trim();
        int durationHours = Integer.parseInt(parts[5].trim());
        return new Course(id, title, description, instructorId, level, durationHours);
    }
}
