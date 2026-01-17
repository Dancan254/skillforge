package com.skillforge;

import com.skillforge.model.Course;
import com.skillforge.model.Enrollment;
import com.skillforge.model.User;
import com.skillforge.service.CourseService;
import com.skillforge.service.EnrollmentService;
import com.skillforge.service.FileService;
import com.skillforge.service.UserService;

import java.util.Scanner;

/**
 * SkillForge - Learning & Course Management System
 * Month 1: Console Application with Core Java
 *
 * This is the entry point of our application.
 * Features: Users, Courses, Enrollments, File Persistence, Reports
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final UserService userService = new UserService();
    private static final CourseService courseService = new CourseService();
    private static final EnrollmentService enrollmentService = new EnrollmentService();
    private static final FileService fileService = new FileService();

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("   Welcome to SkillForge");
        System.out.println("   Learning & Course Management System");
        System.out.println("===========================================");

        // Load existing data from files
        fileService.loadAll(userService, courseService, enrollmentService);

        boolean running = true;

        while (running) {
            displayMainMenu();
            int choice = readIntInput();

            switch (choice) {
                case 1 -> manageUsers();
                case 2 -> manageCourses();
                case 3 -> manageEnrollments();
                case 4 -> viewReports();
                case 5 -> saveData();
                case 0 -> {
                    running = false;
                    saveDataOnExit();
                    System.out.println("\nThank you for using SkillForge. Goodbye!");
                }
                default -> System.out.println("\nInvalid option. Please try again.");
            }
        }

        scanner.close();
    }

    private static void displayMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Manage Users");
        System.out.println("2. Manage Courses");
        System.out.println("3. Manage Enrollments");
        System.out.println("4. View Reports");
        System.out.println("5. Save Data");
        System.out.println("0. Exit");
        System.out.print("\nEnter your choice: ");
    }

    private static void saveData() {
        System.out.println("\nSaving data...");
        boolean success = fileService.saveAll(userService, courseService, enrollmentService);
        if (success) {
            System.out.println("Data saved successfully!");
        } else {
            System.out.println("Some data could not be saved. Check error messages above.");
        }
    }

    private static void saveDataOnExit() {
        System.out.print("\nSave data before exiting? (yes/no): ");
        String response = scanner.nextLine().trim().toLowerCase();
        if (response.equals("yes") || response.equals("y")) {
            saveData();
        }
    }

    // ==================== USER MANAGEMENT ====================

    private static void manageUsers() {
        boolean inUserMenu = true;

        while (inUserMenu) {
            System.out.println("\n--- User Management ---");
            System.out.println("1. Add User");
            System.out.println("2. View All Users");
            System.out.println("3. Find User by ID");
            System.out.println("4. Update User");
            System.out.println("5. Delete User");
            System.out.println("0. Back to Main Menu");
            System.out.print("\nEnter your choice: ");

            int choice = readIntInput();

            switch (choice) {
                case 1 -> addUser();
                case 2 -> viewAllUsers();
                case 3 -> findUserById();
                case 4 -> updateUser();
                case 5 -> deleteUser();
                case 0 -> inUserMenu = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void addUser() {
        System.out.println("\n--- Add New User ---");

        System.out.print("Enter name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) {
            System.out.println("Email cannot be empty.");
            return;
        }

        if (userService.findByEmail(email) != null) {
            System.out.println("A user with this email already exists.");
            return;
        }

        System.out.println("Select role:");
        System.out.println("1. Student");
        System.out.println("2. Instructor");
        System.out.println("3. Admin");
        System.out.print("Enter choice: ");

        int roleChoice = readIntInput();
        String role = switch (roleChoice) {
            case 1 -> User.ROLE_STUDENT;
            case 2 -> User.ROLE_INSTRUCTOR;
            case 3 -> User.ROLE_ADMIN;
            default -> {
                System.out.println("Invalid role. Defaulting to Student.");
                yield User.ROLE_STUDENT;
            }
        };

        User newUser = userService.addUser(name, email, role);
        System.out.println("\nUser added successfully!");
        System.out.println(newUser);
    }

    private static void viewAllUsers() {
        System.out.println("\n--- All Users ---");

        User[] users = userService.getAllUsers();

        if (users.length == 0) {
            System.out.println("No users found.");
            return;
        }

        System.out.println("Total users: " + users.length);
        System.out.println("-".repeat(60));

        for (User user : users) {
            System.out.println(user);
        }
    }

    private static void findUserById() {
        System.out.print("\nEnter user ID: ");
        int id = readIntInput();

        if (id < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        User user = userService.findById(id);

        if (user == null) {
            System.out.println("User not found with ID: " + id);
        } else {
            System.out.println("\n--- User Found ---");
            System.out.println(user);
        }
    }

    private static void updateUser() {
        System.out.print("\nEnter user ID to update: ");
        int id = readIntInput();

        if (id < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        User user = userService.findById(id);
        if (user == null) {
            System.out.println("User not found with ID: " + id);
            return;
        }

        System.out.println("\nCurrent user details:");
        System.out.println(user);
        System.out.println("\n(Press Enter to keep current value)");

        System.out.print("New name [" + user.getName() + "]: ");
        String name = scanner.nextLine().trim();

        System.out.print("New email [" + user.getEmail() + "]: ");
        String email = scanner.nextLine().trim();

        if (!email.isEmpty()) {
            User existingUser = userService.findByEmail(email);
            if (existingUser != null && existingUser.getId() != id) {
                System.out.println("Another user already has this email.");
                return;
            }
        }

        System.out.println("New role:");
        System.out.println("1. Student");
        System.out.println("2. Instructor");
        System.out.println("3. Admin");
        System.out.println("0. Keep current [" + user.getRole() + "]");
        System.out.print("Enter choice: ");

        int roleChoice = readIntInput();
        String role = switch (roleChoice) {
            case 1 -> User.ROLE_STUDENT;
            case 2 -> User.ROLE_INSTRUCTOR;
            case 3 -> User.ROLE_ADMIN;
            default -> null;
        };

        boolean updated = userService.updateUser(id,
                name.isEmpty() ? null : name,
                email.isEmpty() ? null : email,
                role);

        if (updated) {
            System.out.println("\nUser updated successfully!");
            System.out.println(userService.findById(id));
        } else {
            System.out.println("Failed to update user.");
        }
    }

    private static void deleteUser() {
        System.out.print("\nEnter user ID to delete: ");
        int id = readIntInput();

        if (id < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        User user = userService.findById(id);
        if (user == null) {
            System.out.println("User not found with ID: " + id);
            return;
        }

        System.out.println("\nUser to delete:");
        System.out.println(user);
        System.out.print("Are you sure? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            boolean deleted = userService.deleteUser(id);
            if (deleted) {
                System.out.println("User deleted successfully.");
            } else {
                System.out.println("Failed to delete user.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // ==================== COURSE MANAGEMENT ====================

    private static void manageCourses() {
        boolean inCourseMenu = true;

        while (inCourseMenu) {
            System.out.println("\n--- Course Management ---");
            System.out.println("1. Add Course");
            System.out.println("2. View All Courses");
            System.out.println("3. Find Course by ID");
            System.out.println("4. Update Course");
            System.out.println("5. Delete Course");
            System.out.println("0. Back to Main Menu");
            System.out.print("\nEnter your choice: ");

            int choice = readIntInput();

            switch (choice) {
                case 1 -> addCourse();
                case 2 -> viewAllCourses();
                case 3 -> findCourseById();
                case 4 -> updateCourse();
                case 5 -> deleteCourse();
                case 0 -> inCourseMenu = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void addCourse() {
        System.out.println("\n--- Add New Course ---");

        System.out.print("Enter course title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Title cannot be empty.");
            return;
        }

        if (courseService.findByTitle(title) != null) {
            System.out.println("A course with this title already exists.");
            return;
        }

        System.out.print("Enter course description: ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty()) {
            description = "No description provided.";
        }

        // Show available instructors
        System.out.println("\nAvailable Instructors:");
        User[] allUsers = userService.getAllUsers();
        boolean hasInstructors = false;
        for (User user : allUsers) {
            if (user.getRole().equals(User.ROLE_INSTRUCTOR)) {
                System.out.println("  ID: " + user.getId() + " - " + user.getName());
                hasInstructors = true;
            }
        }

        if (!hasInstructors) {
            System.out.println("  No instructors found. Please add an instructor first.");
            return;
        }

        System.out.print("Enter instructor ID: ");
        int instructorId = readIntInput();

        User instructor = userService.findById(instructorId);
        if (instructor == null) {
            System.out.println("Instructor not found.");
            return;
        }
        if (!instructor.getRole().equals(User.ROLE_INSTRUCTOR)) {
            System.out.println("User is not an instructor.");
            return;
        }

        System.out.println("\nSelect difficulty level:");
        System.out.println("1. Beginner");
        System.out.println("2. Intermediate");
        System.out.println("3. Advanced");
        System.out.print("Enter choice: ");

        int levelChoice = readIntInput();
        String level = switch (levelChoice) {
            case 1 -> Course.LEVEL_BEGINNER;
            case 2 -> Course.LEVEL_INTERMEDIATE;
            case 3 -> Course.LEVEL_ADVANCED;
            default -> {
                System.out.println("Invalid level. Defaulting to Beginner.");
                yield Course.LEVEL_BEGINNER;
            }
        };

        System.out.print("Enter course duration (hours): ");
        int durationHours = readIntInput();
        if (durationHours < 1) {
            System.out.println("Invalid duration. Setting to 1 hour.");
            durationHours = 1;
        }

        Course newCourse = courseService.addCourse(title, description, instructorId, level, durationHours);
        System.out.println("\nCourse added successfully!");
        System.out.println(newCourse);
    }

    private static void viewAllCourses() {
        System.out.println("\n--- All Courses ---");

        Course[] courses = courseService.getAllCourses();

        if (courses.length == 0) {
            System.out.println("No courses found.");
            return;
        }

        System.out.println("Total courses: " + courses.length);
        System.out.println("-".repeat(70));

        for (Course course : courses) {
            System.out.println(course);
        }
    }

    private static void findCourseById() {
        System.out.print("\nEnter course ID: ");
        int id = readIntInput();

        if (id < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        Course course = courseService.findById(id);

        if (course == null) {
            System.out.println("Course not found with ID: " + id);
        } else {
            System.out.println("\n--- Course Found ---");
            System.out.println(course.toDetailedString());

            User instructor = userService.findById(course.getInstructorId());
            if (instructor != null) {
                System.out.println("Instructor: " + instructor.getName());
            }
        }
    }

    private static void updateCourse() {
        System.out.print("\nEnter course ID to update: ");
        int id = readIntInput();

        if (id < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        Course course = courseService.findById(id);
        if (course == null) {
            System.out.println("Course not found with ID: " + id);
            return;
        }

        System.out.println("\nCurrent course details:");
        System.out.println(course.toDetailedString());
        System.out.println("\n(Press Enter to keep current value)");

        System.out.print("New title [" + course.getTitle() + "]: ");
        String title = scanner.nextLine().trim();

        if (!title.isEmpty()) {
            Course existing = courseService.findByTitle(title);
            if (existing != null && existing.getId() != id) {
                System.out.println("Another course already has this title.");
                return;
            }
        }

        System.out.print("New description [" + course.getDescription() + "]: ");
        String description = scanner.nextLine().trim();

        System.out.println("New level:");
        System.out.println("1. Beginner");
        System.out.println("2. Intermediate");
        System.out.println("3. Advanced");
        System.out.println("0. Keep current [" + course.getLevel() + "]");
        System.out.print("Enter choice: ");

        int levelChoice = readIntInput();
        String level = switch (levelChoice) {
            case 1 -> Course.LEVEL_BEGINNER;
            case 2 -> Course.LEVEL_INTERMEDIATE;
            case 3 -> Course.LEVEL_ADVANCED;
            default -> null;
        };

        System.out.print("New duration hours [" + course.getDurationHours() + "] (0 to keep): ");
        int durationHours = readIntInput();
        Integer duration = durationHours > 0 ? durationHours : null;

        boolean updated = courseService.updateCourse(id,
                title.isEmpty() ? null : title,
                description.isEmpty() ? null : description,
                null,
                level,
                duration);

        if (updated) {
            System.out.println("\nCourse updated successfully!");
            System.out.println(courseService.findById(id));
        } else {
            System.out.println("Failed to update course.");
        }
    }

    private static void deleteCourse() {
        System.out.print("\nEnter course ID to delete: ");
        int id = readIntInput();

        if (id < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        Course course = courseService.findById(id);
        if (course == null) {
            System.out.println("Course not found with ID: " + id);
            return;
        }

        System.out.println("\nCourse to delete:");
        System.out.println(course);
        System.out.print("Are you sure? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            boolean deleted = courseService.deleteCourse(id);
            if (deleted) {
                System.out.println("Course deleted successfully.");
            } else {
                System.out.println("Failed to delete course.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // ==================== ENROLLMENT MANAGEMENT ====================

    private static void manageEnrollments() {
        boolean inEnrollmentMenu = true;

        while (inEnrollmentMenu) {
            System.out.println("\n--- Enrollment Management ---");
            System.out.println("1. Enroll User in Course");
            System.out.println("2. View All Enrollments");
            System.out.println("3. View User's Enrollments");
            System.out.println("4. View Course Enrollments");
            System.out.println("5. Update Progress");
            System.out.println("6. Cancel Enrollment");
            System.out.println("0. Back to Main Menu");
            System.out.print("\nEnter your choice: ");

            int choice = readIntInput();

            switch (choice) {
                case 1 -> enrollUser();
                case 2 -> viewAllEnrollments();
                case 3 -> viewUserEnrollments();
                case 4 -> viewCourseEnrollments();
                case 5 -> updateProgress();
                case 6 -> cancelEnrollment();
                case 0 -> inEnrollmentMenu = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void enrollUser() {
        System.out.println("\n--- Enroll User in Course ---");

        // Show students
        System.out.println("Available Students:");
        User[] allUsers = userService.getAllUsers();
        boolean hasStudents = false;
        for (User user : allUsers) {
            if (user.getRole().equals(User.ROLE_STUDENT)) {
                System.out.println("  ID: " + user.getId() + " - " + user.getName());
                hasStudents = true;
            }
        }

        if (!hasStudents) {
            System.out.println("  No students found. Please add a student first.");
            return;
        }

        System.out.print("\nEnter student ID: ");
        int userId = readIntInput();

        User user = userService.findById(userId);
        if (user == null) {
            System.out.println("User not found.");
            return;
        }
        if (!user.getRole().equals(User.ROLE_STUDENT)) {
            System.out.println("User is not a student.");
            return;
        }

        // Show courses
        System.out.println("\nAvailable Courses:");
        Course[] courses = courseService.getAllCourses();
        if (courses.length == 0) {
            System.out.println("  No courses available. Please add a course first.");
            return;
        }

        for (Course course : courses) {
            System.out.println("  ID: " + course.getId() + " - " + course.getTitle());
        }

        System.out.print("\nEnter course ID: ");
        int courseId = readIntInput();

        Course course = courseService.findById(courseId);
        if (course == null) {
            System.out.println("Course not found.");
            return;
        }

        Enrollment enrollment = enrollmentService.enrollUser(userId, courseId);
        if (enrollment == null) {
            System.out.println("User is already enrolled in this course.");
        } else {
            System.out.println("\nEnrollment successful!");
            System.out.println(enrollment);
        }
    }

    private static void viewAllEnrollments() {
        System.out.println("\n--- All Enrollments ---");

        Enrollment[] enrollments = enrollmentService.getAllEnrollments();

        if (enrollments.length == 0) {
            System.out.println("No enrollments found.");
            return;
        }

        System.out.println("Total enrollments: " + enrollments.length);
        System.out.println("-".repeat(80));

        for (Enrollment enrollment : enrollments) {
            User user = userService.findById(enrollment.getUserId());
            Course course = courseService.findById(enrollment.getCourseId());
            String userName = user != null ? user.getName() : "Unknown";
            String courseName = course != null ? course.getTitle() : "Unknown";

            System.out.printf("ID: %d | Student: %s | Course: %s | Status: %s | Progress: %d%%%n",
                    enrollment.getId(), userName, courseName,
                    enrollment.getStatus(), enrollment.getProgressPercent());
        }
    }

    private static void viewUserEnrollments() {
        System.out.print("\nEnter user ID: ");
        int userId = readIntInput();

        if (userId < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        User user = userService.findById(userId);
        if (user == null) {
            System.out.println("User not found.");
            return;
        }

        System.out.println("\n--- Enrollments for " + user.getName() + " ---");

        Enrollment[] enrollments = enrollmentService.findByUserId(userId);

        if (enrollments.length == 0) {
            System.out.println("No enrollments found for this user.");
            return;
        }

        for (Enrollment enrollment : enrollments) {
            Course course = courseService.findById(enrollment.getCourseId());
            String courseName = course != null ? course.getTitle() : "Unknown";

            System.out.printf("ID: %d | Course: %s | Date: %s | Status: %s | Progress: %d%%%n",
                    enrollment.getId(), courseName, enrollment.getEnrollmentDate(),
                    enrollment.getStatus(), enrollment.getProgressPercent());
        }
    }

    private static void viewCourseEnrollments() {
        System.out.print("\nEnter course ID: ");
        int courseId = readIntInput();

        if (courseId < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        Course course = courseService.findById(courseId);
        if (course == null) {
            System.out.println("Course not found.");
            return;
        }

        System.out.println("\n--- Enrollments for " + course.getTitle() + " ---");

        Enrollment[] enrollments = enrollmentService.findByCourseId(courseId);

        if (enrollments.length == 0) {
            System.out.println("No enrollments found for this course.");
            return;
        }

        for (Enrollment enrollment : enrollments) {
            User user = userService.findById(enrollment.getUserId());
            String userName = user != null ? user.getName() : "Unknown";

            System.out.printf("ID: %d | Student: %s | Date: %s | Status: %s | Progress: %d%%%n",
                    enrollment.getId(), userName, enrollment.getEnrollmentDate(),
                    enrollment.getStatus(), enrollment.getProgressPercent());
        }
    }

    private static void updateProgress() {
        System.out.print("\nEnter enrollment ID: ");
        int enrollmentId = readIntInput();

        if (enrollmentId < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        Enrollment enrollment = enrollmentService.findById(enrollmentId);
        if (enrollment == null) {
            System.out.println("Enrollment not found.");
            return;
        }

        System.out.println("\nCurrent enrollment:");
        System.out.println(enrollment);

        System.out.print("Enter new progress (0-100): ");
        int progress = readIntInput();

        if (progress < 0 || progress > 100) {
            System.out.println("Progress must be between 0 and 100.");
            return;
        }

        boolean updated = enrollmentService.updateProgress(enrollmentId, progress);
        if (updated) {
            System.out.println("\nProgress updated!");
            System.out.println(enrollmentService.findById(enrollmentId));
        } else {
            System.out.println("Failed to update progress.");
        }
    }

    private static void cancelEnrollment() {
        System.out.print("\nEnter enrollment ID to cancel: ");
        int enrollmentId = readIntInput();

        if (enrollmentId < 1) {
            System.out.println("Invalid ID.");
            return;
        }

        Enrollment enrollment = enrollmentService.findById(enrollmentId);
        if (enrollment == null) {
            System.out.println("Enrollment not found.");
            return;
        }

        if (enrollment.getStatus().equals(Enrollment.STATUS_CANCELLED)) {
            System.out.println("This enrollment is already cancelled.");
            return;
        }

        System.out.println("\nEnrollment to cancel:");
        System.out.println(enrollment);
        System.out.print("Are you sure? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            boolean cancelled = enrollmentService.cancelEnrollment(enrollmentId);
            if (cancelled) {
                System.out.println("Enrollment cancelled.");
            } else {
                System.out.println("Failed to cancel enrollment.");
            }
        } else {
            System.out.println("Cancellation aborted.");
        }
    }

    // ==================== REPORTS ====================

    private static void viewReports() {
        boolean inReportMenu = true;

        while (inReportMenu) {
            System.out.println("\n--- Reports ---");
            System.out.println("1. Users Summary");
            System.out.println("2. Courses Summary");
            System.out.println("3. Enrollment Statistics");
            System.out.println("0. Back to Main Menu");
            System.out.print("\nEnter your choice: ");

            int choice = readIntInput();

            switch (choice) {
                case 1 -> showUserSummary();
                case 2 -> showCourseSummary();
                case 3 -> showEnrollmentStatistics();
                case 0 -> inReportMenu = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void showUserSummary() {
        System.out.println("\n--- User Summary ---");
        System.out.println("Total Users: " + userService.getCount());
        System.out.println("  Students: " + userService.countByRole(User.ROLE_STUDENT));
        System.out.println("  Instructors: " + userService.countByRole(User.ROLE_INSTRUCTOR));
        System.out.println("  Admins: " + userService.countByRole(User.ROLE_ADMIN));
    }

    private static void showCourseSummary() {
        System.out.println("\n--- Course Summary ---");
        System.out.println("Total Courses: " + courseService.getCount());
        System.out.println("  Beginner: " + courseService.countByLevel(Course.LEVEL_BEGINNER));
        System.out.println("  Intermediate: " + courseService.countByLevel(Course.LEVEL_INTERMEDIATE));
        System.out.println("  Advanced: " + courseService.countByLevel(Course.LEVEL_ADVANCED));
    }

    private static void showEnrollmentStatistics() {
        System.out.println("\n--- Enrollment Statistics ---");
        System.out.println("Total Enrollments: " + enrollmentService.getCount());
        System.out.println("  Active: " + enrollmentService.countByStatus(Enrollment.STATUS_ACTIVE));
        System.out.println("  Completed: " + enrollmentService.countByStatus(Enrollment.STATUS_COMPLETED));
        System.out.println("  Cancelled: " + enrollmentService.countByStatus(Enrollment.STATUS_CANCELLED));
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Reads an integer from user input.
     * Returns -1 if input is not a valid integer.
     */
    private static int readIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
