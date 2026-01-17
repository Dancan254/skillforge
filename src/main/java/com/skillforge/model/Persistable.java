package com.skillforge.model;

/**
 * Interface for entities that can be persisted to and loaded from files.
 *
 * Month 2: Demonstrates interface contracts.
 * Any class implementing this interface promises to provide
 * serialization and deserialization capabilities.
 */
public interface Persistable {

    /**
     * Converts the object to a string format suitable for file storage.
     * @return A string representation that can be saved to a file
     */
    String toFileString();

    /**
     * Gets the delimiter used to separate fields in the file string.
     * @return The delimiter character(s)
     */
    static String getDelimiter() {
        return "|";
    }
}
