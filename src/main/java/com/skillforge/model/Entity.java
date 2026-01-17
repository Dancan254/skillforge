package com.skillforge.model;

/**
 * Base class for all entities in the system.
 *
 * Month 2: Demonstrates inheritance and common behavior extraction.
 * All domain objects (User, Course, Enrollment) extend this class.
 */
public abstract class Entity {

    protected int id;

    protected Entity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    /**
     * Converts entity to a string format for file storage.
     * Each subclass must implement its own serialization logic.
     */
    public abstract String toFileString();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Entity entity = (Entity) obj;
        return id == entity.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
