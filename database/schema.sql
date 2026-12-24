CREATE DATABASE IF NOT EXISTS employee_db CHARACTER SET utf8mb4;

USE employee_db;

CREATE TABLE IF NOT EXISTS employees (
    id            BIGINT         NOT NULL AUTO_INCREMENT,
    name          VARCHAR(250)   NOT NULL,
    email         VARCHAR(150)   NULL,
    mobile_number VARCHAR(15)    NULL,
    department    VARCHAR(100)   NULL,
    designation   VARCHAR(100)   NULL,
    salary        DECIMAL(12, 2) NULL,
    joining_date  DATE           NULL,
    status        VARCHAR(10)    NULL,
    created_at    DATETIME(6)    NOT NULL,
    updated_at    DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_employees_email UNIQUE (email),
    CONSTRAINT chk_employees_salary CHECK (salary > 0),
    CONSTRAINT chk_employees_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    INDEX idx_employees_name (name),
    INDEX idx_employees_department (department),
    INDEX idx_employees_status (status)
);
