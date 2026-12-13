-- ====================================================================
-- Project Management System (PMS) - Database Creation and Initial Seed
-- Database Name: pms_database
-- ====================================================================

-- 1. Create Database if it does not already exist
CREATE DATABASE IF NOT EXISTS pms_database;
USE pms_database;

-- 2. Create 'users' table
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL
);

-- 3. Create 'projects' table
CREATE TABLE IF NOT EXISTS projects (
    project_id INT PRIMARY KEY,
    project_name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    manager_id INT,
    CONSTRAINT fk_projects_manager FOREIGN KEY (manager_id) 
        REFERENCES users(user_id) 
        ON DELETE SET NULL 
        ON UPDATE CASCADE
);

-- 4. Create 'project_team' table (mapping projects to developers)
CREATE TABLE IF NOT EXISTS project_team (
    project_id INT NOT NULL,
    user_id INT NOT NULL,
    PRIMARY KEY (project_id, user_id),
    CONSTRAINT fk_pt_project FOREIGN KEY (project_id) 
        REFERENCES projects(project_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    CONSTRAINT fk_pt_user FOREIGN KEY (user_id) 
        REFERENCES users(user_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE
);

-- 5. Create 'tasks' table
CREATE TABLE IF NOT EXISTS tasks (
    task_id INT PRIMARY KEY,
    project_id INT NOT NULL,
    task_name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    assigned_to INT NOT NULL,
    status VARCHAR(30) DEFAULT 'To Do',
    progress INT DEFAULT 0,
    CONSTRAINT fk_tasks_project FOREIGN KEY (project_id) 
        REFERENCES projects(project_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    CONSTRAINT fk_tasks_user FOREIGN KEY (assigned_to) 
        REFERENCES users(user_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE
);

-- 6. Create 'requirements' table
CREATE TABLE IF NOT EXISTS requirements (
    requirement_id INT PRIMARY KEY,
    project_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    priority VARCHAR(20) DEFAULT 'Medium',
    acceptance_criteria VARCHAR(500),
    CONSTRAINT fk_req_project FOREIGN KEY (project_id) 
        REFERENCES projects(project_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE
);

-- ====================================================================
-- Initial Data Seeding (Using INSERT IGNORE to avoid duplicate records)
-- ====================================================================

-- Seed Initial Users (Manager, ProductOwner, Developers)
INSERT IGNORE INTO users (user_id, name, username, password, role) VALUES
(101, 'Aditi', 'aditi', 'aditi123', 'Manager'),
(102, 'Rohan', 'rohan', 'rohan123', 'ProductOwner'),
(103, 'Karan', 'karan', 'karan123', 'Developer'),
(104, 'Priya', 'priya', 'priya123', 'Developer'),
(105, 'Rahul', 'rahul', 'rahul123', 'Developer');

-- Seed Initial Project
INSERT IGNORE INTO projects (project_id, project_name, description, manager_id) VALUES
(201, 'College Event Management System', 'System to manage college events, tasks and team members.', 101);

-- Seed Initial Project Team
INSERT IGNORE INTO project_team (project_id, user_id) VALUES
(201, 103),
(201, 104),
(201, 105);

-- Seed Initial Tasks
INSERT IGNORE INTO tasks (task_id, project_id, task_name, description, assigned_to, status, progress) VALUES
(501, 201, 'Create Login Page', 'Design and implement login console and authentication', 103, 'In Progress', 50),
(502, 201, 'Design Event Dashboard', 'Design event display interface and event summary', 104, 'To Do', 0),
(503, 201, 'Implement Event Registration', 'Write registration logic and attendee list storage', 105, 'To Do', 0);

-- Seed Initial Requirements
INSERT IGNORE INTO requirements (requirement_id, project_id, title, description, priority, acceptance_criteria) VALUES
(301, 201, 'Event Registration', 'Students must be able to register for events online', 'High', 'Students can register using student ID and receive confirmation'),
(302, 201, 'Event Feedback', 'Collect feedback and ratings after an event has concluded', 'Medium', 'Attendees can submit a 1-5 rating and optional comments');
