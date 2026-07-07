CREATE DATABASE IF NOT EXISTS student_management_system;
USE student_management_system;

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS users_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_users_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_users_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE IF NOT EXISTS admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_admin_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL UNIQUE,
    code VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    credits INT NOT NULL,
    department_id BIGINT NOT NULL,
    CONSTRAINT fk_course_department FOREIGN KEY (department_id) REFERENCES department(id)
);

CREATE TABLE IF NOT EXISTS student (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admission_number VARCHAR(30) NOT NULL UNIQUE,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    gender VARCHAR(20) NOT NULL,
    date_of_birth DATE NOT NULL,
    address VARCHAR(500),
    enrollment_date DATE NOT NULL,
    department_id BIGINT NOT NULL,
    CONSTRAINT fk_student_department FOREIGN KEY (department_id) REFERENCES department(id)
);

CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    remarks VARCHAR(255),
    CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_attendance_course FOREIGN KEY (course_id) REFERENCES course(id)
);

CREATE TABLE IF NOT EXISTS marks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    exam_name VARCHAR(100) NOT NULL,
    marks_obtained DECIMAL(6,2) NOT NULL,
    max_marks DECIMAL(6,2) NOT NULL,
    grade VARCHAR(5),
    CONSTRAINT fk_marks_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_marks_course FOREIGN KEY (course_id) REFERENCES course(id)
);

CREATE TABLE IF NOT EXISTS fee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    paid_amount DECIMAL(10,2) NOT NULL,
    balance_amount DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_mode VARCHAR(30) NOT NULL,
    notes VARCHAR(255),
    CONSTRAINT fk_fee_student FOREIGN KEY (student_id) REFERENCES student(id)
);

INSERT IGNORE INTO roles (id, name) VALUES (1, 'ROLE_ADMIN');
INSERT IGNORE INTO users (id, username, password, enabled)
VALUES (1, 'admin', '$2y$10$XcLI/2fsIQzmMV7TIb2lYOXXb5pUjNLyYiKDtd6u87L7kof/TWgdO', TRUE);
INSERT IGNORE INTO users_roles (user_id, role_id) VALUES (1, 1);
INSERT IGNORE INTO admin (id, full_name, email, user_id) VALUES (1, 'System Administrator', 'admin@example.com', 1);

INSERT IGNORE INTO department (id, name, code, description) VALUES
(1, 'Computer Science', 'CSE', 'Software engineering, algorithms, and systems.'),
(2, 'Business Administration', 'BBA', 'Management, accounting, and entrepreneurship.');

INSERT IGNORE INTO course (id, title, code, credits, department_id) VALUES
(1, 'Java Full Stack Development', 'CSE401', 4, 1),
(2, 'Database Management Systems', 'CSE302', 3, 1),
(3, 'Business Analytics', 'BBA201', 3, 2);

INSERT IGNORE INTO student (id, admission_number, first_name, last_name, email, phone, gender, date_of_birth, address, enrollment_date, department_id) VALUES
(1, 'ADM2026001', 'Aarav', 'Sharma', 'aarav.sharma@example.com', '9876543210', 'Male', '2005-04-12', 'Hyderabad', '2026-06-01', 1),
(2, 'ADM2026002', 'Meera', 'Iyer', 'meera.iyer@example.com', '9876543211', 'Female', '2005-08-22', 'Bengaluru', '2026-06-01', 2);

INSERT IGNORE INTO attendance (id, student_id, course_id, attendance_date, status, remarks) VALUES
(1, 1, 1, '2026-07-01', 'PRESENT', 'On time'),
(2, 1, 2, '2026-07-02', 'PRESENT', ''),
(3, 2, 3, '2026-07-01', 'ABSENT', 'Medical leave');

INSERT IGNORE INTO marks (id, student_id, course_id, exam_name, marks_obtained, max_marks, grade) VALUES
(1, 1, 1, 'Mid Term', 86, 100, 'A'),
(2, 2, 3, 'Mid Term', 74, 100, 'B');

INSERT IGNORE INTO fee (id, student_id, total_amount, paid_amount, balance_amount, payment_date, payment_mode, notes) VALUES
(1, 1, 75000, 50000, 25000, '2026-07-03', 'UPI', 'First installment'),
(2, 2, 65000, 65000, 0, '2026-07-03', 'CARD', 'Paid in full');
