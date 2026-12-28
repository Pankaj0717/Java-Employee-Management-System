-- Apply as a MySQL administrator. No application credentials are stored here.
CREATE DATABASE IF NOT EXISTS employee_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE employee_db;

CREATE TABLE IF NOT EXISTS department (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL,
    dept_head VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS employee (
    emp_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(40),
    dept_id INT NOT NULL,
    position VARCHAR(100),
    salary DECIMAL(12,2) NOT NULL DEFAULT 0,
    date_of_joining DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'Active',
    CONSTRAINT fk_employee_department FOREIGN KEY (dept_id)
        REFERENCES department(dept_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    check_in_time TIME,
    check_out_time TIME,
    remarks VARCHAR(255),
    UNIQUE KEY uq_employee_attendance_date (emp_id, attendance_date),
    CONSTRAINT fk_attendance_employee FOREIGN KEY (emp_id)
        REFERENCES employee(emp_id) ON DELETE CASCADE
);
