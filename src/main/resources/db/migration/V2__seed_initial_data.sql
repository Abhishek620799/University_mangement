-- =====================================================================
-- University Management System - V2 Seed Reference Data
-- =====================================================================

INSERT INTO roles (name, description) VALUES
    ('SUPER_ADMIN', 'Full system access, admin management, and university settings'),
    ('ADMIN', 'Manages students, faculty, departments, courses, semesters, and timetable'),
    ('FACULTY', 'Manages assigned courses, attendance, marks, assignments, and announcements'),
    ('STUDENT', 'Enrolls in courses and views own attendance, marks, timetable, and assignments');

INSERT INTO departments (name, code, description, active, deleted, created_at, updated_at, created_by, updated_by) VALUES
    ('Computer Science', 'CSE', 'Software engineering, algorithms, AI, and distributed systems', TRUE, FALSE, NOW(6), NOW(6), 'system', 'system'),
    ('Mechanical Engineering', 'ME', 'Thermodynamics, manufacturing, robotics, and CAD', TRUE, FALSE, NOW(6), NOW(6), 'system', 'system'),
    ('Electrical Engineering', 'EE', 'Power systems, electronics, control systems, and signal processing', TRUE, FALSE, NOW(6), NOW(6), 'system', 'system'),
    ('Civil Engineering', 'CE', 'Structural engineering, transportation, and geotechnical design', TRUE, FALSE, NOW(6), NOW(6), 'system', 'system'),
    ('Data Science', 'DS', 'Statistics, machine learning, big data analytics, and visualization', TRUE, FALSE, NOW(6), NOW(6), 'system', 'system');

INSERT INTO academic_sessions (name, start_date, end_date, active, deleted, created_at, updated_at, created_by, updated_by) VALUES
    ('2026-2027', '2026-07-01', '2027-06-30', TRUE, FALSE, NOW(6), NOW(6), 'system', 'system');

INSERT INTO semesters (number, name, academic_session_id, start_date, end_date, active, deleted, created_at, updated_at, created_by, updated_by)
SELECT 1, 'Semester 1 (Fall 2026)', id, '2026-07-15', '2026-12-15', TRUE, FALSE, NOW(6), NOW(6), 'system', 'system'
FROM academic_sessions WHERE name = '2026-2027';

INSERT INTO semesters (number, name, academic_session_id, start_date, end_date, active, deleted, created_at, updated_at, created_by, updated_by)
SELECT 2, 'Semester 2 (Spring 2027)', id, '2027-01-10', '2027-05-30', TRUE, FALSE, NOW(6), NOW(6), 'system', 'system'
FROM academic_sessions WHERE name = '2026-2027';

INSERT INTO university_settings (setting_key, setting_value, description, updated_at, updated_by) VALUES
    ('university.name', 'Apex Institute of Technology', 'Official university name used in reports and PDF transcripts', NOW(6), 'system'),
    ('university.passing_percentage', '40.0', 'Minimum percentage required to pass a course', NOW(6), 'system'),
    ('university.min_attendance_percentage', '75.0', 'Minimum attendance percentage required for exam eligibility', NOW(6), 'system'),
    ('university.max_credits_per_semester', '24', 'Maximum credits a student may enroll in per semester', NOW(6), 'system');
