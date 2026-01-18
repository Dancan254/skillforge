package com.skillforge.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic DAO interface defining common CRUD operations.
 *
 * Month 3: Learning the DAO (Data Access Object) pattern
 *
 * The DAO pattern separates data access logic from business logic.
 * Benefits:
 * - Centralized data access code
 * - Easy to switch databases (just implement new DAOs)
 * - Testable (can mock DAOs in tests)
 * - Clean separation of concerns
 *
 * @param <T> The entity type
 * @param <ID> The type of the entity's identifier
 */
public interface GenericDao<T, ID> {

    /**
     * Saves a new entity to the database.
     *
     * @param entity The entity to save
     * @return The saved entity (with generated ID)
     */
    T save(T entity);

    /**
     * Finds an entity by its ID.
     *
     * @param id The entity's ID
     * @return Optional containing the entity, or empty if not found
     */
    Optional<T> findById(ID id);

    /**
     * Retrieves all entities.
     *
     * @return List of all entities
     */
    List<T> findAll();

    /**
     * Updates an existing entity.
     *
     * @param entity The entity to update
     * @return true if update was successful
     */
    boolean update(T entity);

    /**
     * Deletes an entity by its ID.
     *
     * @param id The entity's ID
     * @return true if deletion was successful
     */
    boolean deleteById(ID id);

    /**
     * Counts all entities.
     *
     * @return The total count
     */
    long count();

    /**
     * Checks if an entity with the given ID exists.
     *
     * @param id The entity's ID
     * @return true if entity exists
     */
    boolean existsById(ID id);
}
