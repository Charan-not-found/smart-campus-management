#SHOW databases;

CREATE DATABASE student_management_system;
USE student_management_system;

CREATE TABLE students (
    usn VARCHAR(12) PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    phone_number VARCHAR(15) UNIQUE,
    email VARCHAR(254) UNIQUE,
    date_of_birth DATE,
    gender ENUM('Male', 'Female', 'Other'),
    department VARCHAR(64),
    semester TINYINT UNSIGNED,
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_semester
        CHECK (semester BETWEEN 1 AND 8)
);
DESCRIBE students;
SELECT * FROM students;
DELETE FROM students;