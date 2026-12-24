-- =====================================================================
-- University Management System - V1 Initial Normalized Schema (MySQL 8)
-- =====================================================================

CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL,
    description VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_roles_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NULL,
    role_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id),
    INDEX idx_users_role (role_id),
    INDEX idx_users_status (status),
    INDEX idx_users_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE departments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    code VARCHAR(20) NOT NULL,
    description VARCHAR(500) NULL,
    head_id BIGINT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_departments_name UNIQUE (name),
    CONSTRAINT uk_departments_code UNIQUE (code),
    INDEX idx_departments_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE academic_sessions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_academic_sessions_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE semesters (
    id BIGINT NOT NULL AUTO_INCREMENT,
    number INT NOT NULL,
    name VARCHAR(50) NOT NULL,
    academic_session_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_semesters_session_number UNIQUE (academic_session_id, number),
    CONSTRAINT fk_semesters_session FOREIGN KEY (academic_session_id) REFERENCES academic_sessions (id),
    INDEX idx_semesters_session (academic_session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE faculty (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    employee_code VARCHAR(40) NOT NULL,
    department_id BIGINT NULL,
    qualification VARCHAR(150) NULL,
    experience_years INT NOT NULL DEFAULT 0,
    designation VARCHAR(100) NULL,
    joining_date DATE NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_faculty_user UNIQUE (user_id),
    CONSTRAINT uk_faculty_employee_code UNIQUE (employee_code),
    CONSTRAINT fk_faculty_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_faculty_department FOREIGN KEY (department_id) REFERENCES departments (id),
    INDEX idx_faculty_department (department_id),
    INDEX idx_faculty_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE departments
    ADD CONSTRAINT fk_departments_head FOREIGN KEY (head_id) REFERENCES faculty (id) ON DELETE SET NULL;

CREATE TABLE students (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    enrollment_number VARCHAR(40) NOT NULL,
    department_id BIGINT NULL,
    address VARCHAR(300) NULL,
    date_of_birth DATE NULL,
    admission_year INT NOT NULL,
    current_semester INT NOT NULL DEFAULT 1,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_students_user UNIQUE (user_id),
    CONSTRAINT uk_students_enrollment_number UNIQUE (enrollment_number),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_students_department FOREIGN KEY (department_id) REFERENCES departments (id),
    INDEX idx_students_department (department_id),
    INDEX idx_students_semester (current_semester),
    INDEX idx_students_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE courses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(500) NULL,
    credits INT NOT NULL,
    capacity INT NOT NULL DEFAULT 60,
    department_id BIGINT NOT NULL,
    semester_id BIGINT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_courses_code UNIQUE (code),
    CONSTRAINT fk_courses_department FOREIGN KEY (department_id) REFERENCES departments (id),
    CONSTRAINT fk_courses_semester FOREIGN KEY (semester_id) REFERENCES semesters (id),
    INDEX idx_courses_department (department_id),
    INDEX idx_courses_semester (semester_id),
    INDEX idx_courses_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE faculty_courses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    faculty_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    assigned_date DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_faculty_course UNIQUE (faculty_id, course_id),
    CONSTRAINT fk_fc_faculty FOREIGN KEY (faculty_id) REFERENCES faculty (id),
    CONSTRAINT fk_fc_course FOREIGN KEY (course_id) REFERENCES courses (id),
    INDEX idx_fc_faculty (faculty_id),
    INDEX idx_fc_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE enrollments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    semester_id BIGINT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ENROLLED',
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_enrollment_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT fk_enrollment_semester FOREIGN KEY (semester_id) REFERENCES semesters (id),
    INDEX idx_enrollments_student (student_id),
    INDEX idx_enrollments_course (course_id),
    INDEX idx_enrollments_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE attendance (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    marked_by_faculty_id BIGINT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    remarks VARCHAR(255) NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_attendance_student_course_date UNIQUE (student_id, course_id, attendance_date),
    CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_attendance_course FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT fk_attendance_faculty FOREIGN KEY (marked_by_faculty_id) REFERENCES faculty (id),
    INDEX idx_attendance_course_date (course_id, attendance_date),
    INDEX idx_attendance_student_course (student_id, course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE marks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    semester_id BIGINT NULL,
    internal_marks DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    assignment_marks DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    mid_semester_marks DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    final_exam_marks DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    max_total_marks DECIMAL(5,2) NOT NULL DEFAULT 100.00,
    total_marks DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    percentage DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    grade VARCHAR(5) NOT NULL DEFAULT 'F',
    result_status VARCHAR(20) NOT NULL DEFAULT 'FAIL',
    updated_by_faculty_id BIGINT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_marks_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_marks_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_marks_course FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT fk_marks_semester FOREIGN KEY (semester_id) REFERENCES semesters (id),
    CONSTRAINT fk_marks_faculty FOREIGN KEY (updated_by_faculty_id) REFERENCES faculty (id),
    INDEX idx_marks_student (student_id),
    INDEX idx_marks_course (course_id),
    INDEX idx_marks_semester (semester_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE marks_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    marks_id BIGINT NOT NULL,
    previous_internal DECIMAL(5,2) NULL,
    new_internal DECIMAL(5,2) NULL,
    previous_assignment DECIMAL(5,2) NULL,
    new_assignment DECIMAL(5,2) NULL,
    previous_mid_sem DECIMAL(5,2) NULL,
    new_mid_sem DECIMAL(5,2) NULL,
    previous_final DECIMAL(5,2) NULL,
    new_final DECIMAL(5,2) NULL,
    previous_total DECIMAL(5,2) NULL,
    new_total DECIMAL(5,2) NULL,
    changed_by_email VARCHAR(150) NOT NULL,
    reason VARCHAR(255) NULL,
    changed_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_marks_history_marks FOREIGN KEY (marks_id) REFERENCES marks (id),
    INDEX idx_marks_history_marks (marks_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE assignments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    faculty_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NULL,
    deadline DATETIME(6) NOT NULL,
    max_marks DECIMAL(5,2) NOT NULL DEFAULT 10.00,
    attachment_path VARCHAR(500) NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_assignments_course FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT fk_assignments_faculty FOREIGN KEY (faculty_id) REFERENCES faculty (id),
    INDEX idx_assignments_course (course_id),
    INDEX idx_assignments_deadline (deadline)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE submissions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    assignment_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    content_text TEXT NULL,
    file_path VARCHAR(500) NULL,
    submitted_at DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED',
    marks_obtained DECIMAL(5,2) NULL,
    feedback VARCHAR(1000) NULL,
    evaluated_at DATETIME(6) NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_submission_assignment_student UNIQUE (assignment_id, student_id),
    CONSTRAINT fk_submissions_assignment FOREIGN KEY (assignment_id) REFERENCES assignments (id),
    CONSTRAINT fk_submissions_student FOREIGN KEY (student_id) REFERENCES students (id),
    INDEX idx_submissions_assignment (assignment_id),
    INDEX idx_submissions_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE timetable (
    id BIGINT NOT NULL AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    faculty_id BIGINT NOT NULL,
    classroom VARCHAR(50) NOT NULL,
    day_of_week VARCHAR(15) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_timetable_course FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT fk_timetable_faculty FOREIGN KEY (faculty_id) REFERENCES faculty (id),
    INDEX idx_timetable_faculty_day (faculty_id, day_of_week),
    INDEX idx_timetable_room_day (classroom, day_of_week),
    INDEX idx_timetable_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE announcements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    author_user_id BIGINT NOT NULL,
    course_id BIGINT NULL,
    target_role VARCHAR(30) NULL,
    published_at DATETIME(6) NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by VARCHAR(150) NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_announcements_author FOREIGN KEY (author_user_id) REFERENCES users (id),
    CONSTRAINT fk_announcements_course FOREIGN KEY (course_id) REFERENCES courses (id),
    INDEX idx_announcements_course (course_id),
    INDEX idx_announcements_published (published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(512) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_token UNIQUE (token),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_refresh_tokens_user (user_id),
    INDEX idx_refresh_tokens_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(255) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_password_reset_token UNIQUE (token),
    CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_password_reset_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_email VARCHAR(150) NOT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(50) NULL,
    details VARCHAR(1000) NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_audit_logs_actor (actor_email),
    INDEX idx_audit_logs_entity (entity_type, entity_id),
    INDEX idx_audit_logs_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE university_settings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    setting_key VARCHAR(100) NOT NULL,
    setting_value VARCHAR(500) NOT NULL,
    description VARCHAR(255) NULL,
    updated_at DATETIME(6) NOT NULL,
    updated_by VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_university_settings_key UNIQUE (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
