package com.skillforge.service;

import com.skillforge.model.Course;
import com.skillforge.model.Enrollment;
import com.skillforge.model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Handles file-based persistence for SkillForge data.
 *
 * Month 1: Learning file I/O, exception handling, and data persistence.
 * In Month 3, we'll replace this with database persistence (JDBC).
 */
public class FileService {

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.txt";
    private static final String COURSES_FILE = DATA_DIR + "/courses.txt";
    private static final String ENROLLMENTS_FILE = DATA_DIR + "/enrollments.txt";

    /**
     * Ensures the data directory exists.
     */
    public void ensureDataDirectoryExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("Data directory created.");
            }
        }
    }

    // ==================== USER PERSISTENCE ====================

    /**
     * Saves all users to a file.
     * Demonstrates: FileWriter, BufferedWriter, try-with-resources.
     */
    public boolean saveUsers(User[] users) {
        ensureDataDirectoryExists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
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
     * Demonstrates: FileReader, BufferedReader, parsing.
     */
    public int loadUsers(UserService userService) {
        File file = new File(USERS_FILE);

        if (!file.exists()) {
            return 0;
        }

        int loadedCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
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
    public boolean saveCourses(Course[] courses) {
        ensureDataDirectoryExists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(COURSES_FILE))) {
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
        File file = new File(COURSES_FILE);

        if (!file.exists()) {
            return 0;
        }

        int loadedCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(COURSES_FILE))) {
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
    public boolean saveEnrollments(Enrollment[] enrollments) {
        ensureDataDirectoryExists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ENROLLMENTS_FILE))) {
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
        File file = new File(ENROLLMENTS_FILE);

        if (!file.exists()) {
            return 0;
        }

        int loadedCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(ENROLLMENTS_FILE))) {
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

    // ==================== SAVE ALL ====================

    /**
     * Saves all data to files.
     */
    public boolean saveAll(UserService userService, CourseService courseService, EnrollmentService enrollmentService) {
        boolean usersOk = saveUsers(userService.getAllUsers());
        boolean coursesOk = saveCourses(courseService.getAllCourses());
        boolean enrollmentsOk = saveEnrollments(enrollmentService.getAllEnrollments());

        return usersOk && coursesOk && enrollmentsOk;
    }

    /**
     * Loads all data from files.
     */
    public void loadAll(UserService userService, CourseService courseService, EnrollmentService enrollmentService) {
        int usersLoaded = loadUsers(userService);
        int coursesLoaded = loadCourses(courseService);
        int enrollmentsLoaded = loadEnrollments(enrollmentService);

        if (usersLoaded > 0 || coursesLoaded > 0 || enrollmentsLoaded > 0) {
            System.out.println("Loaded " + usersLoaded + " users, " + coursesLoaded + " courses, and "
                    + enrollmentsLoaded + " enrollments from files.");
        }
    }
}
