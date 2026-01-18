-- SkillForge Database Schema
-- Month 3: Learning SQL and relational database design

-- Drop tables if they exist (for clean re-initialization)
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS users;

-- Users table
-- Stores all users: students, instructors, and admins
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Constraint to ensure valid roles
    CONSTRAINT chk_user_role CHECK (role IN ('STUDENT', 'INSTRUCTOR', 'ADMIN'))
);

-- Courses table
-- Stores course information with reference to instructor
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    instructor_id INT NOT NULL,
    level VARCHAR(20) NOT NULL DEFAULT 'BEGINNER',
    duration_hours INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign key to users table (instructor must exist)
    CONSTRAINT fk_course_instructor FOREIGN KEY (instructor_id)
        REFERENCES users(id) ON DELETE RESTRICT,

    -- Constraint to ensure valid levels
    CONSTRAINT chk_course_level CHECK (level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),

    -- Constraint to ensure positive duration
    CONSTRAINT chk_duration CHECK (duration_hours > 0)
);

-- Enrollments table
-- Junction table connecting users (students) to courses
CREATE TABLE enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL DEFAULT CURRENT_DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    progress_percent INT NOT NULL DEFAULT 0,

    -- Foreign keys
    CONSTRAINT fk_enrollment_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id)
        REFERENCES courses(id) ON DELETE CASCADE,

    -- Unique constraint: user can only enroll once per course
    CONSTRAINT uk_user_course UNIQUE (user_id, course_id),

    -- Constraint to ensure valid status
    CONSTRAINT chk_enrollment_status CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),

    -- Constraint to ensure valid progress
    CONSTRAINT chk_progress CHECK (progress_percent >= 0 AND progress_percent <= 100)
);

-- Create indexes for better query performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_courses_instructor ON courses(instructor_id);
CREATE INDEX idx_courses_level ON courses(level);
CREATE INDEX idx_enrollments_user ON enrollments(user_id);
CREATE INDEX idx_enrollments_course ON enrollments(course_id);
CREATE INDEX idx_enrollments_status ON enrollments(status);
