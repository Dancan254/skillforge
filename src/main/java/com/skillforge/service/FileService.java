package com.skillforge.service;

import com.skillforge.model.Course;
import com.skillforge.model.Enrollment;
import com.skillforge.model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Handles file-based persistence for SkillForge data.
 *
 * Month 2 Improvements:
 * - Uses java.nio.file API (Path, Files) instead of java.io.File
 * - Works with Lists instead of arrays
 * - Cleaner exception handling
 * - Uses try-with-resources
 */
public class FileService {

    private static final String DATA_DIR = "data";
    private static final Path DATA_PATH = Paths.get(DATA_DIR);
    private static final Path USERS_FILE = DATA_PATH.resolve("users.txt");
    private static final Path COURSES_FILE = DATA_PATH.resolve("courses.txt");
    private static final Path ENROLLMENTS_FILE = DATA_PATH.resolve("enrollments.txt");

    /**
     * Ensures the data directory exists.
     */
    public void ensureDataDirectoryExists() {
        try {
            if (!Files.exists(DATA_PATH)) {
                Files.createDirectories(DATA_PATH);
                System.out.println("Data directory created.");
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not create data directory: " + e.getMessage());
        }
    }

    // ==================== USER PERSISTENCE ====================

    /**
     * Saves all users to a file.
     */
    public boolean saveUsers(List<User> users) {
        ensureDataDirectoryExists();

        try (BufferedWriter writer = Files.newBufferedWriter(USERS_FILE)) {
            for (User user : users) {
                writer.write(user.toFileString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads users from file into the UserService.
     */
    public int loadUsers(UserService userService) {
        if (!Files.exists(USERS_FILE)) {
            return 0;
        }

        int loadedCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(USERS_FILE)) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                User user = User.fromFileString(line);
                if (user != null) {
                    userService.addUserDirect(user);
                    loadedCount++;
                } else {
                    System.out.println("Warning: Could not parse user line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }

        return loadedCount;
    }

    // ==================== COURSE PERSISTENCE ====================

    /**
     * Saves all courses to a file.
     */
    public boolean saveCourses(List<Course> courses) {
        ensureDataDirectoryExists();

        try (BufferedWriter writer = Files.newBufferedWriter(COURSES_FILE)) {
            for (Course course : courses) {
                writer.write(course.toFileString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving courses: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads courses from file into the CourseService.
     */
    public int loadCourses(CourseService courseService) {
        if (!Files.exists(COURSES_FILE)) {
            return 0;
        }

        int loadedCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(COURSES_FILE)) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                Course course = Course.fromFileString(line);
                if (course != null) {
                    courseService.addCourseDirect(course);
                    loadedCount++;
                } else {
                    System.out.println("Warning: Could not parse course line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading courses: " + e.getMessage());
        }

        return loadedCount;
    }

    // ==================== ENROLLMENT PERSISTENCE ====================

    /**
     * Saves all enrollments to a file.
     */
    public boolean saveEnrollments(List<Enrollment> enrollments) {
        ensureDataDirectoryExists();

        try (BufferedWriter writer = Files.newBufferedWriter(ENROLLMENTS_FILE)) {
            for (Enrollment enrollment : enrollments) {
                writer.write(enrollment.toFileString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving enrollments: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads enrollments from file into the EnrollmentService.
     */
    public int loadEnrollments(EnrollmentService enrollmentService) {
        if (!Files.exists(ENROLLMENTS_FILE)) {
            return 0;
        }

        int loadedCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(ENROLLMENTS_FILE)) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                Enrollment enrollment = Enrollment.fromFileString(line);
                if (enrollment != null) {
                    enrollmentService.addEnrollmentDirect(enrollment);
                    loadedCount++;
                } else {
                    System.out.println("Warning: Could not parse enrollment line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading enrollments: " + e.getMessage());
        }

        return loadedCount;
    }

    // ==================== SAVE ALL / LOAD ALL ====================

    /**
     * Saves all data to files.
     */
    public boolean saveAll(UserService userService, CourseService courseService,
                           EnrollmentService enrollmentService) {
        boolean usersOk = saveUsers(userService.getAllUsers());
        boolean coursesOk = saveCourses(courseService.getAllCourses());
        boolean enrollmentsOk = saveEnrollments(enrollmentService.getAllEnrollments());

        return usersOk && coursesOk && enrollmentsOk;
    }

    /**
     * Loads all data from files.
     */
    public void loadAll(UserService userService, CourseService courseService,
                        EnrollmentService enrollmentService) {
        int usersLoaded = loadUsers(userService);
        int coursesLoaded = loadCourses(courseService);
        int enrollmentsLoaded = loadEnrollments(enrollmentService);

        if (usersLoaded > 0 || coursesLoaded > 0 || enrollmentsLoaded > 0) {
            System.out.println("Loaded " + usersLoaded + " users, " + coursesLoaded
                    + " courses, and " + enrollmentsLoaded + " enrollments from files.");
        }
    }

    /**
     * Checks if data files exist.
     */
    public boolean hasExistingData() {
        return Files.exists(USERS_FILE) || Files.exists(COURSES_FILE) || Files.exists(ENROLLMENTS_FILE);
    }

    /**
     * Deletes all data files (useful for testing).
     */
    public void deleteAllData() {
        try {
            Files.deleteIfExists(USERS_FILE);
            Files.deleteIfExists(COURSES_FILE);
            Files.deleteIfExists(ENROLLMENTS_FILE);
        } catch (IOException e) {
            System.out.println("Error deleting data files: " + e.getMessage());
        }
    }
}
