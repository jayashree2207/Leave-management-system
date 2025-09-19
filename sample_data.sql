CREATE DATABASE leave_management;
USE leave_management;

CREATE TABLE employees (
    emp_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    username VARCHAR(50) UNIQUE,
    password VARCHAR(50),
    role ENUM('employee','manager')
);

CREATE TABLE leave_requests (
    leave_id INT PRIMARY KEY AUTO_INCREMENT,
    emp_id INT,
    start_date DATE,
    end_date DATE,
    status ENUM('Pending','Approved','Rejected') DEFAULT 'Pending',
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id)
);

INSERT INTO employees (name, username, password, role) 
VALUES 
('Alice', 'alice', '1234', 'employee'),
('Bob', 'bob', 'abcd', 'manager');
