package com.pms.model;

/**
 * Model Class: ProductOwner
 * Demonstrates: Inheritance & Polymorphism (Course Syllabus Unit 1)
 * - Extends base class User
 * - Uses super() constructor
 * - Overrides displayRoleInfo()
 */
public class ProductOwner extends User {

    public ProductOwner() {
        super();
    }

    public ProductOwner(int userId, String name, String username, String password) {
        super(userId, name, username, password, "ProductOwner");
    }

    @Override
    public void displayRoleInfo() {
        System.out.println("Role: Product Owner");
        System.out.println("Permissions: View Requirements, Add Requirements, Set Priority, Update Acceptance Criteria.");
    }
}
