package com.skillforge;

import com.skillforge.model.*;
import com.skillforge.service.CourseService;
import com.skillforge.service.EnrollmentService;
import com.skillforge.service.FileService;
import com.skillforge.service.UserService;

import java.util.List;
import java.util.Scanner;

/**
 * SkillForge - Learning & Course Management System
 * Month 2: OOP Improvements
 *
 * Changes from Month 1:
 * - Uses enums (UserRole, CourseLevel, EnrollmentStatus) instead of String constants
 * - Works with List instead of arrays
 * - Cleaner code with better separation of concerns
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

        UserRole role = selectUserRole();
        if (role == null) {
            return;
        }

        try {
            User newUser = userService.addUser(name, email, role);
            System.out.println("\nUser added successfully!");
            System.out.println(newUser);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static UserRole selectUserRole() {
        System.out.println("Select role:");
        UserRole[] roles = UserRole.values();
        for (int i = 0; i < roles.length; i++) {
            System.out.printf("%d. %s - %s%n", i + 1, roles[i].getDisplayName(), roles[i].getDescription());
        }
        System.out.print("Enter choice: ");

        int choice = readIntInput();
        if (choice < 1 || choice > roles.length) {
            System.out.println("Invalid choice. Defaulting to Student.");
            return UserRole.STUDENT;
        }
        return roles[choice - 1];
    }

    private static void viewAllUsers() {
        System.out.println("\n--- All Users ---");

        List<User> users = userService.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        System.out.println("Total users: " + users.size());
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

        if (!email.isEmpty() && userService.isEmailTaken(email, id)) {
            System.out.println("Another user already has this email.");
            return;
        }

        System.out.println("New role:");
        UserRole[] roles = UserRole.values();
        for (int i = 0; i < roles.length; i++) {
            System.out.printf("%d. %s%n", i + 1, roles[i].getDisplayName());
        }
        System.out.println("0. Keep current [" + user.getRole().getDisplayName() + "]");
        System.out.print("Enter choice: ");

        int roleChoice = readIntInput();
        UserRole newRole = null;
        if (roleChoice >= 1 && roleChoice <= roles.length) {
            newRole = roles[roleChoice - 1];
        }

        try {
            boolean updated = userService.updateUser(id,
                    name.isEmpty() ? null : name,
                    email.isEmpty() ? null : email,
                    newRole);

            if (updated) {
                System.out.println("\nUser updated successfully!");
                System.out.println(userService.findById(id));
            } else {
                System.out.println("Failed to update user.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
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

        // Show available instructors
        List<User> instructors = userService.findAllInstructors();
        if (instructors.isEmpty()) {
            System.out.println("No instructors found. Please add an instructor first.");
            return;
        }

        System.out.println("\nAvailable Instructors:");
        for (User instructor : instructors) {
            System.out.println("  ID: " + instructor.getId() + " - " + instructor.getName());
        }

        System.out.print("Enter instructor ID: ");
        int instructorId = readIntInput();

        User instructor = userService.findById(instructorId);
        if (instructor == null || !instructor.isInstructor()) {
            System.out.println("Invalid instructor ID or user is not an instructor.");
            return;
        }

        CourseLevel level = selectCourseLevel();

        System.out.print("Enter course duration (hours): ");
        int durationHours = readIntInput();
        if (durationHours < 1) {
            System.out.println("Invalid duration. Setting to 1 hour.");
            durationHours = 1;
        }

        try {
            Course newCourse = courseService.addCourse(title, description, instructorId, level, durationHours);
            System.out.println("\nCourse added successfully!");
            System.out.println(newCourse);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static CourseLevel selectCourseLevel() {
        System.out.println("\nSelect difficulty level:");
        CourseLevel[] levels = CourseLevel.values();
        for (int i = 0; i < levels.length; i++) {
            System.out.printf("%d. %s - %s%n", i + 1, levels[i].getDisplayName(), levels[i].getDescription());
        }
        System.out.print("Enter choice: ");

        int choice = readIntInput();
        if (choice < 1 || choice > levels.length) {
            System.out.println("Invalid choice. Defaulting to Beginner.");
            return CourseLevel.BEGINNER;
        }
        return levels[choice - 1];
    }

    private static void viewAllCourses() {
        System.out.println("\n--- All Courses ---");

        List<Course> courses = courseService.getAllCourses();

        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }

        System.out.println("Total courses: " + courses.size());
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

        if (!title.isEmpty() && courseService.isTitleTaken(title, id)) {
            System.out.println("Another course already has this title.");
            return;
        }

        System.out.print("New description [" + course.getDescription() + "]: ");
        String description = scanner.nextLine().trim();

        System.out.println("New level:");
        CourseLevel[] levels = CourseLevel.values();
        for (int i = 0; i < levels.length; i++) {
            System.out.printf("%d. %s%n", i + 1, levels[i].getDisplayName());
        }
        System.out.println("0. Keep current [" + course.getLevel().getDisplayName() + "]");
        System.out.print("Enter choice: ");

        int levelChoice = readIntInput();
        CourseLevel newLevel = null;
        if (levelChoice >= 1 && levelChoice <= levels.length) {
            newLevel = levels[levelChoice - 1];
        }

        System.out.print("New duration hours [" + course.getDurationHours() + "] (0 to keep): ");
        int durationHours = readIntInput();
        Integer duration = durationHours > 0 ? durationHours : null;

        try {
            boolean updated = courseService.updateCourse(id,
                    title.isEmpty() ? null : title,
                    description.isEmpty() ? null : description,
                    null,
                    newLevel,
                    duration);

            if (updated) {
                System.out.println("\nCourse updated successfully!");
                System.out.println(courseService.findById(id));
            } else {
                System.out.println("Failed to update course.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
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
        List<User> students = userService.findAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found. Please add a student first.");
            return;
        }

        System.out.println("Available Students:");
        for (User student : students) {
            System.out.println("  ID: " + student.getId() + " - " + student.getName());
        }

        System.out.print("\nEnter student ID: ");
        int userId = readIntInput();

        User user = userService.findById(userId);
        if (user == null || !user.isStudent()) {
            System.out.println("Invalid student ID or user is not a student.");
            return;
        }

        // Show courses
        List<Course> courses = courseService.getAllCourses();
        if (courses.isEmpty()) {
            System.out.println("No courses available. Please add a course first.");
            return;
        }

        System.out.println("\nAvailable Courses:");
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

        List<Enrollment> enrollments = enrollmentService.getAllEnrollments();

        if (enrollments.isEmpty()) {
            System.out.println("No enrollments found.");
            return;
        }

        System.out.println("Total enrollments: " + enrollments.size());
        System.out.println("-".repeat(80));

        for (Enrollment enrollment : enrollments) {
            printEnrollmentWithDetails(enrollment);
        }
    }

    private static void printEnrollmentWithDetails(Enrollment enrollment) {
        User user = userService.findById(enrollment.getUserId());
        Course course = courseService.findById(enrollment.getCourseId());
        String userName = user != null ? user.getName() : "Unknown";
        String courseName = course != null ? course.getTitle() : "Unknown";

        System.out.printf("ID: %d | Student: %s | Course: %s | Status: %s | Progress: %d%%%n",
                enrollment.getId(), userName, courseName,
                enrollment.getStatus().getDisplayName(), enrollment.getProgressPercent());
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

        List<Enrollment> enrollments = enrollmentService.findByUserId(userId);

        if (enrollments.isEmpty()) {
            System.out.println("No enrollments found for this user.");
            return;
        }

        for (Enrollment enrollment : enrollments) {
            Course course = courseService.findById(enrollment.getCourseId());
            String courseName = course != null ? course.getTitle() : "Unknown";

            System.out.printf("ID: %d | Course: %s | Date: %s | Status: %s | Progress: %d%%%n",
                    enrollment.getId(), courseName, enrollment.getEnrollmentDate(),
                    enrollment.getStatus().getDisplayName(), enrollment.getProgressPercent());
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

        List<Enrollment> enrollments = enrollmentService.findByCourseId(courseId);

        if (enrollments.isEmpty()) {
            System.out.println("No enrollments found for this course.");
            return;
        }

        for (Enrollment enrollment : enrollments) {
            User user = userService.findById(enrollment.getUserId());
            String userName = user != null ? user.getName() : "Unknown";

            System.out.printf("ID: %d | Student: %s | Date: %s | Status: %s | Progress: %d%%%n",
                    enrollment.getId(), userName, enrollment.getEnrollmentDate(),
                    enrollment.getStatus().getDisplayName(), enrollment.getProgressPercent());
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
        printEnrollmentWithDetails(enrollment);

        if (!enrollment.canUpdateProgress()) {
            System.out.println("Cannot update progress for " + enrollment.getStatus().getDisplayName() + " enrollments.");
            return;
        }

        System.out.print("Enter new progress (0-100): ");
        int progress = readIntInput();

        if (progress < 0 || progress > 100) {
            System.out.println("Progress must be between 0 and 100.");
            return;
        }

        boolean updated = enrollmentService.updateProgress(enrollmentId, progress);
        if (updated) {
            System.out.println("\nProgress updated!");
            printEnrollmentWithDetails(enrollmentService.findById(enrollmentId));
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

        if (enrollment.isCancelled()) {
            System.out.println("This enrollment is already cancelled.");
            return;
        }

        System.out.println("\nEnrollment to cancel:");
        printEnrollmentWithDetails(enrollment);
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
        for (UserRole role : UserRole.values()) {
            System.out.printf("  %s: %d%n", role.getDisplayName(), userService.countByRole(role));
        }
    }

    private static void showCourseSummary() {
        System.out.println("\n--- Course Summary ---");
        System.out.println("Total Courses: " + courseService.getCount());
        System.out.println("Total Duration: " + courseService.getTotalDurationHours() + " hours");
        System.out.println("\nBy Level:");
        for (CourseLevel level : CourseLevel.values()) {
            System.out.printf("  %s: %d%n", level.getDisplayName(), courseService.countByLevel(level));
        }
    }

    private static void showEnrollmentStatistics() {
        System.out.println("\n--- Enrollment Statistics ---");
        System.out.println("Total Enrollments: " + enrollmentService.getCount());
        System.out.println("\nBy Status:");
        for (EnrollmentStatus status : EnrollmentStatus.values()) {
            System.out.printf("  %s: %d%n", status.getDisplayName(), enrollmentService.countByStatus(status));
        }
    }

    // ==================== UTILITY METHODS ====================

    private static int readIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
