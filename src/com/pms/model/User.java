package com.pms.model;

/**
 * Abstract Base Class: User
 * Demonstrates: OOP Concepts (Course Syllabus Unit 1)
 * - Abstraction (abstract class and abstract method)
 * - Encapsulation (private fields with public getters and setters)
 * - Use of 'this' keyword
 */
public abstract class User {

    private int userId;
    private String name;
    private String username;
    private String password;
    private String role;

    // Default constructor
    public User() {
    }

    // Parameterized constructor using 'this' keyword
    public User(int userId, String name, String username, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Abstract method to be overridden by subclasses (Polymorphism & Abstraction)
    public abstract void displayRoleInfo();

    // Getters and Setters (Encapsulation)
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return String.format("User [ID: %d, Name: %s, Username: %s, Role: %s]", 
                             userId, name, username, role);
    }
}
