package com.skillforge.dao;

import com.skillforge.db.DatabaseConfig;
import com.skillforge.model.Enrollment;
import com.skillforge.model.EnrollmentStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of EnrollmentDao.
 *
 * Month 3: Learning JDBC with prepared statements
 */
public class EnrollmentDaoImpl implements EnrollmentDao {

    private final DatabaseConfig dbConfig;

    public EnrollmentDaoImpl() {
        this.dbConfig = DatabaseConfig.getInstance();
    }

    /**
     * Maps a ResultSet row to an Enrollment object.
     */
    private Enrollment mapRowToEnrollment(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int userId = rs.getInt("user_id");
        int courseId = rs.getInt("course_id");
        LocalDate enrollmentDate = rs.getDate("enrollment_date").toLocalDate();
        EnrollmentStatus status = EnrollmentStatus.valueOf(rs.getString("status"));
        int progressPercent = rs.getInt("progress_percent");

        return new Enrollment(id, userId, courseId, enrollmentDate, status, progressPercent);
    }

    @Override
    public Enrollment save(Enrollment enrollment) {
        String sql = "INSERT INTO enrollments (user_id, course_id, enrollment_date, status, progress_percent) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, enrollment.getUserId());
            stmt.setInt(2, enrollment.getCourseId());
            stmt.setDate(3, Date.valueOf(enrollment.getEnrollmentDate()));
            stmt.setString(4, enrollment.getStatus().name());
            stmt.setInt(5, enrollment.getProgressPercent());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating enrollment failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    return new Enrollment(generatedId, enrollment.getUserId(), enrollment.getCourseId(),
                            enrollment.getEnrollmentDate(), enrollment.getStatus(), enrollment.getProgressPercent());
                } else {
                    throw new SQLException("Creating enrollment failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving enrollment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Enrollment> findById(Integer id) {
        String sql = "SELECT * FROM enrollments WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding enrollment by ID: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Enrollment> findAll() {
        String sql = "SELECT * FROM enrollments ORDER BY id";
        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                enrollments.add(mapRowToEnrollment(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all enrollments: " + e.getMessage(), e);
        }

        return enrollments;
    }

    @Override
    public boolean update(Enrollment enrollment) {
        String sql = "UPDATE enrollments SET user_id = ?, course_id = ?, enrollment_date = ?, status = ?, progress_percent = ? WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, enrollment.getUserId());
            stmt.setInt(2, enrollment.getCourseId());
            stmt.setDate(3, Date.valueOf(enrollment.getEnrollmentDate()));
            stmt.setString(4, enrollment.getStatus().name());
            stmt.setInt(5, enrollment.getProgressPercent());
            stmt.setInt(6, enrollment.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating enrollment: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM enrollments WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting enrollment: " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM enrollments";

        try (Connection conn = dbConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting enrollments: " + e.getMessage(), e);
        }

        return 0;
    }

    @Override
    public boolean existsById(Integer id) {
        String sql = "SELECT 1 FROM enrollments WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking enrollment existence: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Enrollment> findByUserId(int userId) {
        String sql = "SELECT * FROM enrollments WHERE user_id = ? ORDER BY id";
        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding enrollments by user: " + e.getMessage(), e);
        }

        return enrollments;
    }

    @Override
    public List<Enrollment> findByCourseId(int courseId) {
        String sql = "SELECT * FROM enrollments WHERE course_id = ? ORDER BY id";
        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, courseId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding enrollments by course: " + e.getMessage(), e);
        }

        return enrollments;
    }

    @Override
    public List<Enrollment> findByStatus(EnrollmentStatus status) {
        String sql = "SELECT * FROM enrollments WHERE status = ? ORDER BY id";
        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding enrollments by status: " + e.getMessage(), e);
        }

        return enrollments;
    }

    @Override
    public Optional<Enrollment> findByUserIdAndCourseId(int userId, int courseId) {
        String sql = "SELECT * FROM enrollments WHERE user_id = ? AND course_id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, courseId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding enrollment by user and course: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public boolean isEnrolled(int userId, int courseId) {
        String sql = "SELECT 1 FROM enrollments WHERE user_id = ? AND course_id = ? AND status != ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, courseId);
            stmt.setString(3, EnrollmentStatus.CANCELLED.name());

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking enrollment: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateProgress(int enrollmentId, int progress) {
        String sql = "UPDATE enrollments SET progress_percent = ? WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Math.max(0, Math.min(100, progress)));
            stmt.setInt(2, enrollmentId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating progress: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateStatus(int enrollmentId, EnrollmentStatus status) {
        String sql = "UPDATE enrollments SET status = ? WHERE id = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            stmt.setInt(2, enrollmentId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating status: " + e.getMessage(), e);
        }
    }

    @Override
    public long countByStatus(EnrollmentStatus status) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE status = ?";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting enrollments by status: " + e.getMessage(), e);
        }

        return 0;
    }

    @Override
    public List<Enrollment> findActiveByUserId(int userId) {
        String sql = "SELECT * FROM enrollments WHERE user_id = ? AND status = ? ORDER BY id";
        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, EnrollmentStatus.ACTIVE.name());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding active enrollments by user: " + e.getMessage(), e);
        }

        return enrollments;
    }

    @Override
    public List<Enrollment> findActiveByCourseId(int courseId) {
        String sql = "SELECT * FROM enrollments WHERE course_id = ? AND status = ? ORDER BY id";
        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, courseId);
            stmt.setString(2, EnrollmentStatus.ACTIVE.name());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding active enrollments by course: " + e.getMessage(), e);
        }

        return enrollments;
    }
}
