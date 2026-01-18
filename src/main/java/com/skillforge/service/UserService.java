package com.skillforge.service;

import com.skillforge.dao.UserDao;
import com.skillforge.dao.UserDaoImpl;
import com.skillforge.model.User;
import com.skillforge.model.UserRole;

import java.util.List;
import java.util.Optional;

/**
 * Manages user operations.
 *
 * Month 3 Improvements:
 * - Uses DAO pattern for data access
 * - Database persistence via JDBC
 * - Service layer focuses on business logic
 */
public class UserService {

    private final UserDao userDao;

    public UserService() {
        this.userDao = new UserDaoImpl();
    }

    /**
     * Constructor with dependency injection (useful for testing).
     */
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Adds a new user to the system.
     */
    public User addUser(String name, String email, UserRole role) {
        User newUser = new User(0, name, email, role);
        return userDao.save(newUser);
    }

    /**
     * Overload for backward compatibility with String role.
     */
    public User addUser(String name, String email, String role) {
        return addUser(name, email, UserRole.fromString(role));
    }

    /**
     * Returns all users as a List.
     */
    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    /**
     * Finds a user by their ID.
     * Returns Optional to handle not-found case safely.
     */
    public Optional<User> findByIdOptional(int id) {
        return userDao.findById(id);
    }

    /**
     * Finds a user by ID (returns null if not found - for backward compatibility).
     */
    public User findById(int id) {
        return findByIdOptional(id).orElse(null);
    }

    /**
     * Finds a user by their email.
     */
    public Optional<User> findByEmailOptional(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return userDao.findByEmail(email.trim());
    }

    /**
     * Finds a user by email (returns null if not found - for backward compatibility).
     */
    public User findByEmail(String email) {
        return findByEmailOptional(email).orElse(null);
    }

    /**
     * Finds all users by role.
     */
    public List<User> findByRole(UserRole role) {
        return userDao.findByRole(role);
    }

    /**
     * Finds all students.
     */
    public List<User> findAllStudents() {
        return findByRole(UserRole.STUDENT);
    }

    /**
     * Finds all instructors.
     */
    public List<User> findAllInstructors() {
        return findByRole(UserRole.INSTRUCTOR);
    }

    /**
     * Finds all admins.
     */
    public List<User> findAllAdmins() {
        return findByRole(UserRole.ADMIN);
    }

    /**
     * Updates an existing user.
     */
    public boolean updateUser(int id, String name, String email, UserRole role) {
        Optional<User> userOpt = findByIdOptional(id);

        if (userOpt.isEmpty()) {
            return false;
        }

        User existingUser = userOpt.get();

        String newName = (name != null && !name.isBlank()) ? name : existingUser.getName();
        String newEmail = (email != null && !email.isBlank()) ? email : existingUser.getEmail();
        UserRole newRole = (role != null) ? role : existingUser.getRole();

        User updatedUser = new User(id, newName, newEmail, newRole);
        return userDao.update(updatedUser);
    }

    /**
     * Overload for backward compatibility with String role.
     */
    public boolean updateUser(int id, String name, String email, String role) {
        UserRole userRole = (role != null) ? UserRole.fromString(role) : null;
        return updateUser(id, name, email, userRole);
    }

    /**
     * Deletes a user by ID.
     */
    public boolean deleteUser(int id) {
        return userDao.deleteById(id);
    }

    /**
     * Returns the total number of users.
     */
    public int getCount() {
        return (int) userDao.count();
    }

    /**
     * Counts users by role.
     */
    public long countByRole(UserRole role) {
        return userDao.countByRole(role);
    }

    /**
     * Overload for backward compatibility with String role.
     */
    public long countByRole(String role) {
        UserRole userRole = UserRole.fromString(role);
        return userRole != null ? countByRole(userRole) : 0;
    }

    /**
     * Checks if email is already taken by another user.
     */
    public boolean isEmailTaken(String email, int excludeUserId) {
        return userDao.isEmailTaken(email, excludeUserId);
    }

    /**
     * Adds a user directly (used when loading from file - deprecated in Month 3).
     * For backward compatibility only.
     */
    @Deprecated
    public void addUserDirect(User user) {
        userDao.save(user);
    }

    /**
     * Clears all users (useful for testing).
     * Note: This is not implemented for database - would require DELETE FROM users
     */
    public void clear() {
        // Not implemented for database persistence
        // In a real application, you might not want this operation at all
    }
}
