package com.skillforge.dao;

import com.skillforge.db.DatabaseConfig;
import com.skillforge.model.Course;
import com.skillforge.model.CourseLevel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of CourseDao.
 *
 * Month 3: Learning JDBC with prepared statements
 */
public class CourseDaoImpl implements CourseDao {

    private final DatabaseConfig dbConfig;

    public CourseDaoImpl() {
        this.dbConfig = DatabaseConfig.getInstance();
    }

    /**
     * Maps a ResultSet row to a Course object.
     */
    private Course mapRowToCourse(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        int instructorId = rs.getInt("instructor_id");
        CourseLevel level = CourseLevel.valueOf(rs.getString("level"));
        int durationHours = rs.getInt("duration_hours");

        return new Course(id, title, description, instructorId, level, durationHours);
    }

    @Override
    public Course save(Course course) {
        String sql = "INSERT INTO courses (title, description, instructor_id, level, duration_hours) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, course.getTitle());
            stmt.setString(2, course.getDescription());
            stmt.setInt(3, course.getInstructorId());
            stmt.setString(4, course.getLevel().name());
            stmt.setInt(5, course.getDurationHours());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating course failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    return new Course(generatedId, course.getTitle(), course.getDescription(),
                            course.getInstructorId(), course.getLevel(), course.getDurationHours());
                } else {
                    throw new SQLException("Creating course failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving course: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Course> findById(Integer id) {
        String sql = "SELECT * FROM courses WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToCourse(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding course by ID: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Course> findAll() {
        String sql = "SELECT * FROM courses ORDER BY id";
        List<Course> courses = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                courses.add(mapRowToCourse(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all courses: " + e.getMessage(), e);
        }

        return courses;
    }

    @Override
    public boolean update(Course course) {
        String sql = "UPDATE courses SET title = ?, description = ?, instructor_id = ?, level = ?, duration_hours = ? WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, course.getTitle());
            stmt.setString(2, course.getDescription());
            stmt.setInt(3, course.getInstructorId());
            stmt.setString(4, course.getLevel().name());
            stmt.setInt(5, course.getDurationHours());
            stmt.setInt(6, course.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating course: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM courses WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting course: " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM courses";

        try (Connection conn = dbConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting courses: " + e.getMessage(), e);
        }

        return 0;
    }

    @Override
    public boolean existsById(Integer id) {
        String sql = "SELECT 1 FROM courses WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking course existence: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Course> findByTitle(String title) {
        String sql = "SELECT * FROM courses WHERE LOWER(title) = LOWER(?)";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToCourse(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding course by title: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Course> findByInstructorId(int instructorId) {
        String sql = "SELECT * FROM courses WHERE instructor_id = ? ORDER BY id";
        List<Course> courses = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, instructorId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(mapRowToCourse(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding courses by instructor: " + e.getMessage(), e);
        }

        return courses;
    }

    @Override
    public List<Course> findByLevel(CourseLevel level) {
        String sql = "SELECT * FROM courses WHERE level = ? ORDER BY id";
        List<Course> courses = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, level.name());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(mapRowToCourse(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding courses by level: " + e.getMessage(), e);
        }

        return courses;
    }

    @Override
    public boolean isTitleTaken(String title, int excludeCourseId) {
        String sql = "SELECT 1 FROM courses WHERE LOWER(title) = LOWER(?) AND id != ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setInt(2, excludeCourseId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking title: " + e.getMessage(), e);
        }
    }

    @Override
    public long countByLevel(CourseLevel level) {
        String sql = "SELECT COUNT(*) FROM courses WHERE level = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, level.name());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting courses by level: " + e.getMessage(), e);
        }

        return 0;
    }

    @Override
    public int getTotalDurationHours() {
        String sql = "SELECT COALESCE(SUM(duration_hours), 0) FROM courses";

        try (Connection conn = dbConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting total duration: " + e.getMessage(), e);
        }

        return 0;
    }
}
