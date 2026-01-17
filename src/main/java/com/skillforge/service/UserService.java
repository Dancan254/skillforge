package com.skillforge.service;

import com.skillforge.model.User;
import com.skillforge.model.UserRole;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages user operations using ArrayList.
 *
 * Month 2 Improvements:
 * - Replaced arrays with ArrayList
 * - Uses Java Collections Framework
 * - Uses Optional for null-safe returns
 * - Uses Stream API for filtering
 * - Works with UserRole enum
 */
public class UserService {

    private final List<User> users;
    private int nextId;

    public UserService() {
        this.users = new ArrayList<>();
        this.nextId = 1;
    }

    /**
     * Adds a new user to the system.
     */
    public User addUser(String name, String email, UserRole role) {
        User newUser = new User(nextId, name, email, role);
        users.add(newUser);
        nextId++;
        return newUser;
    }

    /**
     * Overload for backward compatibility with String role.
     */
    public User addUser(String name, String email, String role) {
        return addUser(name, email, UserRole.fromString(role));
    }

    /**
     * Returns all users as a List.
     * Returns a copy to prevent external modification.
     */
    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    /**
     * Finds a user by their ID.
     * Returns Optional to handle not-found case safely.
     */
    public Optional<User> findByIdOptional(int id) {
        return users.stream()
                .filter(user -> user.getId() == id)
                .findFirst();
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
        return users.stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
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
        return users.stream()
                .filter(user -> user.getRole() == role)
                .collect(Collectors.toList());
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

        User user = userOpt.get();

        if (name != null && !name.isBlank()) {
            user.setName(name);
        }
        if (email != null && !email.isBlank()) {
            user.setEmail(email);
        }
        if (role != null) {
            user.setRole(role);
        }

        return true;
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
        return users.removeIf(user -> user.getId() == id);
    }

    /**
     * Returns the total number of users.
     */
    public int getCount() {
        return users.size();
    }

    /**
     * Counts users by role.
     */
    public long countByRole(UserRole role) {
        return users.stream()
                .filter(user -> user.getRole() == role)
                .count();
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
        return users.stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email)
                        && user.getId() != excludeUserId);
    }

    /**
     * Adds a user directly (used when loading from file).
     */
    public void addUserDirect(User user) {
        users.add(user);

        if (user.getId() >= nextId) {
            nextId = user.getId() + 1;
        }
    }

    /**
     * Clears all users (useful for testing).
     */
    public void clear() {
        users.clear();
        nextId = 1;
    }
}
