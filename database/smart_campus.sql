-- Smart Campus Management System schema for MySQL 8.0.
CREATE DATABASE IF NOT EXISTS smart_campus
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;
USE smart_campus;

CREATE TABLE IF NOT EXISTS students (
    usn VARCHAR(12) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone_no VARCHAR(15) NULL,
    department VARCHAR(100) NOT NULL,
    year_of_study TINYINT UNSIGNED NULL,
    PRIMARY KEY (usn),
    UNIQUE KEY uq_students_email (email),
    CONSTRAINT chk_students_year
        CHECK (year_of_study IS NULL OR year_of_study BETWEEN 1 AND 4)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS faculty (
    faculty_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone_no VARCHAR(15) NULL,
    department VARCHAR(100) NOT NULL,
    designation VARCHAR(50) NOT NULL,
    PRIMARY KEY (faculty_id),
    UNIQUE KEY uq_faculty_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clubs (
    club_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    club_name VARCHAR(100) NOT NULL,
    club_category VARCHAR(50) NOT NULL,
    description VARCHAR(255) NULL,
    faculty_coordinator_id INT UNSIGNED NULL,
    established_date DATE NULL,
    status ENUM('Active', 'Inactive') NOT NULL DEFAULT 'Active',
    PRIMARY KEY (club_id),
    UNIQUE KEY uq_clubs_name (club_name),
    CONSTRAINT fk_clubs_faculty_coordinator
        FOREIGN KEY (faculty_coordinator_id)
        REFERENCES faculty (faculty_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS club_members (
    club_id INT UNSIGNED NOT NULL,
    usn VARCHAR(12) NOT NULL,
    role VARCHAR(50) NOT NULL,
    joined_date DATE NULL,
    membership_status ENUM('Active', 'Inactive', 'Suspended')
        NOT NULL DEFAULT 'Active',
    responsibilities VARCHAR(255) NULL,
    PRIMARY KEY (club_id, usn),
    CONSTRAINT fk_club_members_club
        FOREIGN KEY (club_id)
        REFERENCES clubs (club_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_club_members_student
        FOREIGN KEY (usn)
        REFERENCES students (usn)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS courses (
    course_code VARCHAR(20) NOT NULL,
    course_name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    credits TINYINT UNSIGNED NOT NULL,
    faculty_id INT UNSIGNED NULL,
    PRIMARY KEY (course_code),
    CONSTRAINT chk_courses_credits CHECK (credits > 0),
    CONSTRAINT fk_courses_faculty
        FOREIGN KEY (faculty_id)
        REFERENCES faculty (faculty_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS classrooms (
    room_number VARCHAR(20) NOT NULL,
    building_name ENUM('Old Building', 'New Building') NOT NULL,
    floor_number INT UNSIGNED NOT NULL,
    capacity SMALLINT UNSIGNED NOT NULL,
    room_type VARCHAR(50) NOT NULL,
    status ENUM('Available', 'Unavailable', 'Maintenance')
        NOT NULL DEFAULT 'Available',
    description VARCHAR(255) NULL,
    PRIMARY KEY (room_number, building_name, floor_number),
    CONSTRAINT chk_classrooms_floor CHECK (floor_number >= 0),
    CONSTRAINT chk_classrooms_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS equipment (
    equipment_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    equipment_name VARCHAR(100) NOT NULL,
    equipment_type VARCHAR(50) NOT NULL,
    building_name ENUM('Old Building', 'New Building') NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    floor_number INT UNSIGNED NOT NULL,
    status ENUM('Available', 'In Use', 'Maintenance', 'Unavailable')
        NOT NULL DEFAULT 'Available',
    description VARCHAR(255) NULL,
    PRIMARY KEY (equipment_id),
    KEY ix_equipment_classroom (room_number, building_name, floor_number),
    CONSTRAINT fk_equipment_classroom
        FOREIGN KEY (room_number, building_name, floor_number)
        REFERENCES classrooms (room_number, building_name, floor_number)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS campus_activities (
    activity_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    activity_name VARCHAR(100) NOT NULL,
    activity_type VARCHAR(50) NOT NULL,
    description VARCHAR(255) NULL,
    activity_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    location VARCHAR(150) NOT NULL,
    status ENUM('Scheduled', 'Ongoing', 'Completed', 'Cancelled')
        NOT NULL DEFAULT 'Scheduled',
    organizer_usn VARCHAR(12) NULL,
    PRIMARY KEY (activity_id),
    CONSTRAINT chk_activities_time CHECK (end_time > start_time),
    CONSTRAINT fk_activities_organizer
        FOREIGN KEY (organizer_usn)
        REFERENCES students (usn)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS resource_bookings (
    booking_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    faculty_id INT UNSIGNED NULL,
    club_id INT UNSIGNED NULL,
    usn VARCHAR(12) NULL,
    resource_type ENUM('Classroom', 'Equipment') NOT NULL,
    room_number VARCHAR(20) NULL,
    building_name ENUM('Old Building', 'New Building') NULL,
    floor_number INT UNSIGNED NULL,
    equipment_id INT UNSIGNED NULL,
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    purpose VARCHAR(255) NOT NULL,
    booking_status ENUM('Pending', 'Approved', 'Rejected', 'Cancelled')
        NOT NULL DEFAULT 'Pending',
    PRIMARY KEY (booking_id),
    KEY ix_bookings_date_status (booking_date, booking_status),
    KEY ix_bookings_classroom
        (resource_type, room_number, building_name, floor_number, booking_date),
    KEY ix_bookings_equipment (resource_type, equipment_id, booking_date),
    CONSTRAINT chk_bookings_owner CHECK (
        (faculty_id IS NOT NULL AND club_id IS NULL AND usn IS NULL)
        OR
        (faculty_id IS NULL AND club_id IS NOT NULL AND usn IS NOT NULL)
    ),
    CONSTRAINT chk_bookings_resource CHECK (
        (
            resource_type = 'Classroom'
            AND room_number IS NOT NULL
            AND building_name IS NOT NULL
            AND floor_number IS NOT NULL
            AND equipment_id IS NULL
        )
        OR
        (
            resource_type = 'Equipment'
            AND equipment_id IS NOT NULL
            AND room_number IS NULL
            AND building_name IS NULL
            AND floor_number IS NULL
        )
    ),
    CONSTRAINT chk_bookings_time CHECK (end_time > start_time),
    CONSTRAINT fk_bookings_faculty
        FOREIGN KEY (faculty_id)
        REFERENCES faculty (faculty_id),
    CONSTRAINT fk_bookings_membership
        FOREIGN KEY (club_id, usn)
        REFERENCES club_members (club_id, usn),
    CONSTRAINT fk_bookings_classroom
        FOREIGN KEY (room_number, building_name, floor_number)
        REFERENCES classrooms (room_number, building_name, floor_number),
    CONSTRAINT fk_bookings_equipment
        FOREIGN KEY (equipment_id)
        REFERENCES equipment (equipment_id)
) ENGINE=InnoDB;

DROP TRIGGER IF EXISTS trg_resource_bookings_before_insert;
DROP TRIGGER IF EXISTS trg_resource_bookings_before_update;

DELIMITER $$

CREATE TRIGGER trg_resource_bookings_before_insert
BEFORE INSERT ON resource_bookings
FOR EACH ROW
BEGIN
    DECLARE v_locked_resource VARCHAR(20);

    IF NEW.booking_status IN ('Pending', 'Approved') THEN
        IF NEW.resource_type = 'Classroom' THEN
            SELECT room_number
              INTO v_locked_resource
              FROM classrooms
             WHERE room_number = NEW.room_number
               AND building_name = NEW.building_name
               AND floor_number = NEW.floor_number
             FOR UPDATE;
        ELSEIF NEW.resource_type = 'Equipment' THEN
            SELECT CAST(equipment_id AS CHAR)
              INTO v_locked_resource
              FROM equipment
             WHERE equipment_id = NEW.equipment_id
             FOR UPDATE;
        END IF;

        IF EXISTS (
            SELECT 1
              FROM resource_bookings rb
             WHERE rb.booking_id <> COALESCE(NEW.booking_id, 0)
               AND rb.booking_date = NEW.booking_date
               AND rb.booking_status IN ('Pending', 'Approved')
               AND (
                    (
                        NEW.resource_type = 'Classroom'
                        AND rb.resource_type = 'Classroom'
                        AND rb.room_number = NEW.room_number
                        AND rb.building_name = NEW.building_name
                        AND rb.floor_number = NEW.floor_number
                    )
                    OR
                    (
                        NEW.resource_type = 'Equipment'
                        AND rb.resource_type = 'Equipment'
                        AND rb.equipment_id = NEW.equipment_id
                    )
               )
               AND NEW.start_time < rb.end_time
               AND NEW.end_time > rb.start_time
        ) THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Resource is already booked for this time slot';
        END IF;
    END IF;
END$$

CREATE TRIGGER trg_resource_bookings_before_update
BEFORE UPDATE ON resource_bookings
FOR EACH ROW
BEGIN
    DECLARE v_locked_resource VARCHAR(20);

    IF NEW.booking_status IN ('Pending', 'Approved') THEN
        IF NEW.resource_type = 'Classroom' THEN
            SELECT room_number
              INTO v_locked_resource
              FROM classrooms
             WHERE room_number = NEW.room_number
               AND building_name = NEW.building_name
               AND floor_number = NEW.floor_number
             FOR UPDATE;
        ELSEIF NEW.resource_type = 'Equipment' THEN
            SELECT CAST(equipment_id AS CHAR)
              INTO v_locked_resource
              FROM equipment
             WHERE equipment_id = NEW.equipment_id
             FOR UPDATE;
        END IF;

        IF EXISTS (
            SELECT 1
              FROM resource_bookings rb
             WHERE rb.booking_id <> NEW.booking_id
               AND rb.booking_date = NEW.booking_date
               AND rb.booking_status IN ('Pending', 'Approved')
               AND (
                    (
                        NEW.resource_type = 'Classroom'
                        AND rb.resource_type = 'Classroom'
                        AND rb.room_number = NEW.room_number
                        AND rb.building_name = NEW.building_name
                        AND rb.floor_number = NEW.floor_number
                    )
                    OR
                    (
                        NEW.resource_type = 'Equipment'
                        AND rb.resource_type = 'Equipment'
                        AND rb.equipment_id = NEW.equipment_id
                    )
               )
               AND NEW.start_time < rb.end_time
               AND NEW.end_time > rb.start_time
        ) THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Resource is already booked for this time slot';
        END IF;
    END IF;
END$$

DELIMITER ;

CREATE OR REPLACE
SQL SECURITY INVOKER
VIEW club_members_details AS
SELECT
    cm.club_id,
    c.club_name,
    cm.usn,
    s.full_name AS student_name,
    cm.role,
    cm.joined_date,
    cm.membership_status,
    cm.responsibilities
FROM club_members cm
JOIN clubs c ON c.club_id = cm.club_id
JOIN students s ON s.usn = cm.usn;

CREATE OR REPLACE
SQL SECURITY INVOKER
VIEW resource_booking_details AS
SELECT
    rb.booking_id,
    CASE
        WHEN rb.faculty_id IS NOT NULL THEN 'Faculty'
        ELSE 'Club'
    END AS booked_by,
    f.full_name AS faculty_name,
    c.club_name,
    rb.usn,
    s.full_name AS student_name,
    rb.resource_type,
    rb.room_number,
    rb.building_name,
    rb.floor_number,
    rb.equipment_id,
    rb.booking_date,
    rb.start_time,
    rb.end_time,
    rb.purpose,
    rb.booking_status
FROM resource_bookings rb
LEFT JOIN faculty f ON f.faculty_id = rb.faculty_id
LEFT JOIN clubs c ON c.club_id = rb.club_id
LEFT JOIN students s ON s.usn = rb.usn;

-- UPDATE && RESET QUERYS ##

-- select * from students;
-- show databases;
-- drop database smart_campus;