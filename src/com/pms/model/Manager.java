package com.pms.model;

/**
 * Model Class: Manager
 * Demonstrates: Inheritance & Polymorphism (Course Syllabus Unit 1)
 * - Extends base class User
 * - Uses super() constructor
 * - Overrides displayRoleInfo()
 */
public class Manager extends User {

    public Manager() {
        super();
    }

    public Manager(int userId, String name, String username, String password) {
        super(userId, name, username, password, "Manager");
    }

    @Override
    public void displayRoleInfo() {
        System.out.println("Role: Project Manager");
        System.out.println("Permissions: Create Projects, View Projects, Assign Developers, Delete Projects.");
    }
}
