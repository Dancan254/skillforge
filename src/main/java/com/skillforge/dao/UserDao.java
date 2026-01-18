package com.skillforge.dao;

import com.skillforge.model.User;
import com.skillforge.model.UserRole;

import java.util.List;
import java.util.Optional;

/**
 * DAO interface for User entity operations.
 *
 * Month 3: Extends GenericDao with User-specific queries.
 */
public interface UserDao extends GenericDao<User, Integer> {

    /**
     * Finds a user by email address.
     *
     * @param email The email to search for
     * @return Optional containing the user, or empty if not found
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds all users with a specific role.
     *
     * @param role The role to filter by
     * @return List of users with that role
     */
    List<User> findByRole(UserRole role);

    /**
     * Checks if an email is already in use.
     *
     * @param email The email to check
     * @param excludeUserId User ID to exclude (for updates)
     * @return true if email is taken by another user
     */
    boolean isEmailTaken(String email, int excludeUserId);

    /**
     * Counts users by role.
     *
     * @param role The role to count
     * @return Number of users with that role
     */
    long countByRole(UserRole role);
}
