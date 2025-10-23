-- Employment Management System (EEMS) Database Schema
-- PostgreSQL CREATE TABLE statements

-- Department table - organizational units
CREATE TABLE Department (
    department_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(100) NOT NULL,
    annual_budget DECIMAL(15,2) NOT NULL
);

-- Employee table - workforce members  
CREATE TABLE Employee (
    employee_id SERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    title VARCHAR(50) NOT NULL,
    hire_date DATE NOT NULL,
    salary DECIMAL(10,2) NOT NULL,
    department_id INTEGER NOT NULL,
    FOREIGN KEY (department_id) REFERENCES Department(department_id)
);

-- Project table - operational tasks
CREATE TABLE Project (
    project_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    budget DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('Active', 'Completed', 'Pending', 'Cancelled'))
);

-- Client table - external relationships
CREATE TABLE Client (
    client_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    industry VARCHAR(50) NOT NULL,
    contact_person_name VARCHAR(100) NOT NULL,
    contact_phone VARCHAR(20),
    contact_email VARCHAR(100)
);

-- Junction table - Employee to Project (M:N with time allocation)
CREATE TABLE Employee_Project (
    employee_id INTEGER NOT NULL,
    project_id INTEGER NOT NULL,
    allocation_percentage DECIMAL(5,2) NOT NULL CHECK (allocation_percentage >= 0 AND allocation_percentage <= 100),
    PRIMARY KEY (employee_id, project_id),
    FOREIGN KEY (employee_id) REFERENCES Employee(employee_id) ON DELETE CASCADE,
    FOREIGN KEY (project_id) REFERENCES Project(project_id) ON DELETE CASCADE
);

-- Junction table - Department to Project (M:N)
CREATE TABLE Department_Project (
    department_id INTEGER NOT NULL,
    project_id INTEGER NOT NULL,
    PRIMARY KEY (department_id, project_id),
    FOREIGN KEY (department_id) REFERENCES Department(department_id) ON DELETE CASCADE,
    FOREIGN KEY (project_id) REFERENCES Project(project_id) ON DELETE CASCADE
);

-- Junction table - Client to Project (M:N)
CREATE TABLE Client_Project (
    client_id INTEGER NOT NULL,
    project_id INTEGER NOT NULL,
    PRIMARY KEY (client_id, project_id),
    FOREIGN KEY (client_id) REFERENCES Client(client_id) ON DELETE CASCADE,
    FOREIGN KEY (project_id) REFERENCES Project(project_id) ON DELETE CASCADE
);

-- Sample data insertions (5 records per table)

-- Department sample data
INSERT INTO Department (name, location, annual_budget) VALUES
('Engineering', 'Building A', 2500000.00),
('Marketing', 'Building B', 1200000.00),
('Sales', 'Building C', 1800000.00),
('HR', 'Building A', 800000.00),
('Finance', 'Building B', 1000000.00);

-- Employee sample data
INSERT INTO Employee (full_name, title, hire_date, salary, department_id) VALUES
('John Smith', 'Senior Engineer', '2020-01-15', 95000.00, 1),
('Sarah Johnson', 'Marketing Manager', '2019-03-20', 85000.00, 2),
('Michael Brown', 'Sales Director', '2018-06-10', 110000.00, 3),
('Emily Davis', 'HR Specialist', '2021-09-05', 65000.00, 4),
('David Wilson', 'Financial Analyst', '2020-11-12', 75000.00, 5);

-- Project sample data
INSERT INTO Project (name, description, start_date, end_date, budget, status) VALUES
('Mobile App Development', 'Develop new mobile application for customer engagement', '2024-01-01', '2024-12-31', 500000.00, 'Active'),
('Marketing Campaign Q4', 'Launch comprehensive marketing campaign for Q4', '2024-10-01', '2024-12-31', 200000.00, 'Active'),
('Sales System Upgrade', 'Upgrade CRM and sales tracking systems', '2024-06-01', '2025-03-31', 300000.00, 'Active'),
('Employee Training Program', 'Implement new employee training and development program', '2024-08-01', '2025-01-31', 150000.00, 'Active'),
('Financial Audit 2024', 'Complete annual financial audit and compliance review', '2024-09-01', '2024-11-30', 100000.00, 'Completed');

-- Client sample data
INSERT INTO Client (name, industry, contact_person_name, contact_phone, contact_email) VALUES
('TechCorp Solutions', 'Technology', 'Alice Green', '555-0101', 'alice.green@techcorp.com'),
('Global Retail Inc', 'Retail', 'Bob Martinez', '555-0102', 'bob.martinez@globalretail.com'),
('HealthCare Plus', 'Healthcare', 'Carol White', '555-0103', 'carol.white@healthcareplus.com'),
('Education First', 'Education', 'Dan Lee', '555-0104', 'dan.lee@educationfirst.com'),
('Finance Pro Ltd', 'Financial Services', 'Eva Taylor', '555-0105', 'eva.taylor@financepro.com');

-- Employee_Project junction table sample data
INSERT INTO Employee_Project (employee_id, project_id, allocation_percentage) VALUES
(1, 1, 80.00),
(1, 3, 20.00),
(2, 2, 100.00),
(3, 3, 60.00),
(3, 2, 40.00);

-- Department_Project junction table sample data
INSERT INTO Department_Project (department_id, project_id) VALUES
(1, 1),
(1, 3),
(2, 2),
(3, 2),
(3, 3);

-- Client_Project junction table sample data
INSERT INTO Client_Project (client_id, project_id) VALUES
(1, 1),
(2, 2),
(2, 3),
(3, 4),
(5, 5);