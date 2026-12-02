-- Non-destructive, idempotent MySQL 8 migration script for Phases 7 - 10
-- Target database: practice
-- Preserves all existing rows in app_users, students, teacher, classroom, and attendance.

DELIMITER $$

DROP PROCEDURE IF EXISTS migrate_phase7_to_10 $$
CREATE PROCEDURE migrate_phase7_to_10()
BEGIN
    -- 1. app_users.student_id
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'app_users' AND COLUMN_NAME = 'student_id'
    ) THEN
        ALTER TABLE app_users
            ADD COLUMN student_id BIGINT NULL,
            ADD CONSTRAINT uk_app_users_student_id UNIQUE (student_id),
            ADD CONSTRAINT fk_app_users_student FOREIGN KEY (student_id) REFERENCES students (id);
    END IF;

    -- 2. app_users.teacher_id
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'app_users' AND COLUMN_NAME = 'teacher_id'
    ) THEN
        ALTER TABLE app_users
            ADD COLUMN teacher_id INT NULL,
            ADD CONSTRAINT uk_app_users_teacher_id UNIQUE (teacher_id),
            ADD CONSTRAINT fk_app_users_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id);
    END IF;

    -- 3. profile_invitations table
    CREATE TABLE IF NOT EXISTS profile_invitations (
        id BIGINT NOT NULL AUTO_INCREMENT,
        invitation_code VARCHAR(100) NOT NULL,
        role ENUM('ADMIN', 'STUDENT', 'TEACHER') NOT NULL,
        email VARCHAR(255) NOT NULL,
        student_id BIGINT NULL,
        teacher_id INT NULL,
        used BIT(1) NOT NULL DEFAULT b'0',
        used_at DATETIME(6) NULL,
        expires_at DATETIME(6) NOT NULL,
        created_at DATETIME(6) NOT NULL,
        created_by_email VARCHAR(255) NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uk_profile_invitations_code (invitation_code),
        KEY idx_profile_invitations_email_role (email, role),
        CONSTRAINT fk_profile_invitations_student FOREIGN KEY (student_id) REFERENCES students (id),
        CONSTRAINT fk_profile_invitations_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

    -- 4. attendance audit columns
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND COLUMN_NAME = 'created_at'
    ) THEN
        ALTER TABLE attendance ADD COLUMN created_at DATETIME(6) NULL;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND COLUMN_NAME = 'updated_at'
    ) THEN
        ALTER TABLE attendance ADD COLUMN updated_at DATETIME(6) NULL;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND COLUMN_NAME = 'created_by'
    ) THEN
        ALTER TABLE attendance ADD COLUMN created_by VARCHAR(255) NULL;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND COLUMN_NAME = 'updated_by'
    ) THEN
        ALTER TABLE attendance ADD COLUMN updated_by VARCHAR(255) NULL;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance' AND INDEX_NAME = 'idx_attendance_date'
    ) THEN
        ALTER TABLE attendance ADD INDEX idx_attendance_date (attendance_date);
    END IF;
END $$

DELIMITER ;

CALL migrate_phase7_to_10();
DROP PROCEDURE IF EXISTS migrate_phase7_to_10;
