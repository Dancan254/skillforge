package com.skillforge.service;

import com.skillforge.model.User;

/**
 * Manages user operations using arrays.
 *
 * Month 1: Learning array manipulation, resizing, and basic CRUD.
 * In Month 2, we'll replace this with Collections for better flexibility.
 */
public class UserService {

    private User[] users;
    private int count;
    private int nextId;

    private static final int INITIAL_CAPACITY = 10;

    public UserService() {
        this.users = new User[INITIAL_CAPACITY];
        this.count = 0;
        this.nextId = 1;
    }

    /**
     * Adds a new user to the system.
     * Demonstrates: array bounds checking and dynamic resizing.
     */
    public User addUser(String name, String email, String role) {
        // Check if we need to resize the array
        if (count >= users.length) {
            resizeArray();
        }

        User newUser = new User(nextId, name, email, role);
        users[count] = newUser;
        count++;
        nextId++;

        return newUser;
    }

    /**
     * Doubles the array capacity when full.
     * This teaches why ArrayList is more convenient (Month 2).
     */
    private void resizeArray() {
        int newCapacity = users.length * 2;
        User[] newArray = new User[newCapacity];

        // Copy existing users to new array
        for (int i = 0; i < count; i++) {
            newArray[i] = users[i];
        }

        users = newArray;
        System.out.println("(Array resized to " + newCapacity + " slots)");
    }

    /**
     * Returns all users as an array.
     * Returns only the populated portion, not empty slots.
     */
    public User[] getAllUsers() {
        User[] result = new User[count];
        for (int i = 0; i < count; i++) {
            result[i] = users[i];
        }
        return result;
    }

    /**
     * Finds a user by their ID.
     * Demonstrates: linear search through an array.
     */
    public User findById(int id) {
        for (int i = 0; i < count; i++) {
            if (users[i].getId() == id) {
                return users[i];
            }
        }
        return null;
    }

    /**
     * Finds a user by their email.
     * Useful for checking duplicate emails.
     */
    public User findByEmail(String email) {
        for (int i = 0; i < count; i++) {
            if (users[i].getEmail().equalsIgnoreCase(email)) {
                return users[i];
            }
        }
        return null;
    }

    /**
     * Updates an existing user.
     * Returns true if update was successful.
     */
    public boolean updateUser(int id, String name, String email, String role) {
        User user = findById(id);
        if (user == null) {
            return false;
        }

        if (name != null && !name.isBlank()) {
            user.setName(name);
        }
        if (email != null && !email.isBlank()) {
            user.setEmail(email);
        }
        if (role != null && !role.isBlank()) {
            user.setRole(role);
        }

        return true;
    }

    /**
     * Deletes a user by ID.
     * Demonstrates: array element removal and shifting.
     */
    public boolean deleteUser(int id) {
        int indexToDelete = -1;

        // Find the index of the user to delete
        for (int i = 0; i < count; i++) {
            if (users[i].getId() == id) {
                indexToDelete = i;
                break;
            }
        }

        if (indexToDelete == -1) {
            return false;
        }

        // Shift all elements after the deleted one to the left
        for (int i = indexToDelete; i < count - 1; i++) {
            users[i] = users[i + 1];
        }

        // Clear the last slot and decrease count
        users[count - 1] = null;
        count--;

        return true;
    }

    /**
     * Returns the total number of users.
     */
    public int getCount() {
        return count;
    }

    /**
     * Counts users by role.
     */
    public int countByRole(String role) {
        int roleCount = 0;
        for (int i = 0; i < count; i++) {
            if (users[i].getRole().equalsIgnoreCase(role)) {
                roleCount++;
            }
        }
        return roleCount;
    }

    /**
     * Sets the next ID (used when loading from file).
     */
    public void setNextId(int nextId) {
        this.nextId = nextId;
    }

    /**
     * Adds a user directly (used when loading from file).
     */
    public void addUserDirect(User user) {
        if (count >= users.length) {
            resizeArray();
        }
        users[count] = user;
        count++;

        // Update nextId if needed
        if (user.getId() >= nextId) {
            nextId = user.getId() + 1;
        }
    }
}
