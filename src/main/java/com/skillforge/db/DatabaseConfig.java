package com.skillforge.db;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Database configuration and connection management.
 *
 * Month 3: Learning JDBC basics
 * - Connection management
 * - Database initialization
 * - Resource cleanup
 *
 * Uses H2 embedded database - can be file-based or in-memory.
 */
public class DatabaseConfig {

    // H2 file-based database (persists data between runs)
    private static final String DB_URL = "jdbc:h2:./data/skillforge;DB_CLOSE_DELAY=-1";

    // For in-memory database (data lost when app stops), use:
    // private static final String DB_URL = "jdbc:h2:mem:skillforge;DB_CLOSE_DELAY=-1";

    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    private static DatabaseConfig instance;
    private Connection connection;

    /**
     * Private constructor for singleton pattern.
     */
    private DatabaseConfig() {
        // Private constructor
    }

    /**
     * Gets the singleton instance.
     */
    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    /**
     * Gets a database connection.
     * Creates a new connection if one doesn't exist or is closed.
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        }
        return connection;
    }

    /**
     * Initializes the database by running the schema.sql script.
     * This creates all tables if they don't exist.
     */
    public void initializeDatabase() {
        System.out.println("Initializing database...");

        try {
            String schema = loadSchemaFromResources();
            executeSchema(schema);
            System.out.println("Database initialized successfully.");
        } catch (Exception e) {
            System.out.println("Error initializing database: " + e.getMessage());
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    /**
     * Loads the schema.sql file from resources.
     */
    private String loadSchemaFromResources() throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
            if (is == null) {
                throw new IOException("schema.sql not found in resources");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    /**
     * Executes the schema SQL statements.
     */
    private void executeSchema(String schema) throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Split by semicolon and execute each statement
            String[] statements = schema.split(";");

            for (String sql : statements) {
                sql = sql.trim();
                if (!sql.isEmpty() && !sql.startsWith("--")) {
                    stmt.execute(sql);
                }
            }
        }
    }

    /**
     * Checks if the database tables exist.
     */
    public boolean tablesExist() {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'USERS'";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             var rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            // Tables don't exist
        }
        return false;
    }

    /**
     * Initializes database only if tables don't exist.
     */
    public void initializeIfNeeded() {
        if (!tablesExist()) {
            initializeDatabase();
        } else {
            System.out.println("Database already initialized.");
        }
    }

    /**
     * Closes the database connection.
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    /**
     * Resets the database (drops and recreates all tables).
     * Use with caution - this deletes all data!
     */
    public void resetDatabase() {
        System.out.println("Resetting database (all data will be lost)...");
        initializeDatabase();
    }
}
