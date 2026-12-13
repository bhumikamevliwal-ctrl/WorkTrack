package com.pms.model;

/**
 * Model Class: Developer
 * Demonstrates: Inheritance & Polymorphism (Course Syllabus Unit 1)
 * - Extends base class User
 * - Uses super() constructor
 * - Overrides displayRoleInfo()
 */
public class Developer extends User {

    public Developer() {
        super();
    }

    public Developer(int userId, String name, String username, String password) {
        super(userId, name, username, password, "Developer");
    }

    @Override
    public void displayRoleInfo() {
        System.out.println("Role: Software Developer");
        System.out.println("Permissions: View Assigned Tasks, Update Task Status, Update Task Progress Percentage.");
    }
}
