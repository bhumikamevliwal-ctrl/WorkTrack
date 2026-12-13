package com.pms.console;

import com.pms.exception.AuthenticationException;
import com.pms.exception.DatabaseOperationException;
import com.pms.model.Developer;
import com.pms.model.Manager;
import com.pms.model.ProductOwner;
import com.pms.model.User;
import com.pms.service.UserService;

import java.util.Scanner;

/**
 * Console UI: LoginConsole
 * Demonstrates:
 * - Application Authentication Flow
 * - Exception Handling (Checked AuthenticationException & Unchecked DatabaseOperationException) (Unit 3)
 * - Polymorphism via User hierarchy and dynamic dashboard routing (Unit 1)
 */
public class LoginConsole {

    private final UserService userService = new UserService();
    private final Scanner scanner;

    public LoginConsole(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start() {
        boolean active = true;

        while (active) {
            System.out.println("\n=======================================================");
            System.out.println("     PROJECT MANAGEMENT SYSTEM - LOGIN PORTAL          ");
            System.out.println("=======================================================");
            System.out.println("1. Login to Account");
            System.out.println("2. Exit Application");
            System.out.println("=======================================================");
            System.out.print("Please enter your choice (1 or 2): ");

            String input = scanner.nextLine().trim();

            if ("1".equals(input)) {
                handleLogin();
            } else if ("2".equals(input)) {
                System.out.println("\nThank you for using Project Management System. Goodbye!");
                active = false;
            } else {
                System.out.println("[ERROR] Invalid selection! Please enter 1 to Login or 2 to Exit.");
            }
        }
    }

    private void handleLogin() {
        System.out.println("\n--- [User Login] ---");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("[ERROR] Username and password cannot be empty.");
            return;
        }

        try {
            // Authenticate user against MySQL database using UserService
            User user = userService.login(username, password);

            System.out.println("\n[SUCCESS] Login Successful!");
            System.out.println("Welcome, " + user.getName() + "!");
            
            // Polymorphic method call (Demonstrating OOP Abstraction & Polymorphism)
            user.displayRoleInfo();

            // Open the appropriate dashboard based on polymorphic sub-type
            if (user instanceof Manager) {
                ManagerDashboard dashboard = new ManagerDashboard((Manager) user, scanner);
                dashboard.displayMenu();
            } else if (user instanceof ProductOwner) {
                ProductOwnerDashboard dashboard = new ProductOwnerDashboard((ProductOwner) user, scanner);
                dashboard.displayMenu();
            } else if (user instanceof Developer) {
                DeveloperDashboard dashboard = new DeveloperDashboard((Developer) user, scanner);
                dashboard.displayMenu();
            }

            System.out.println("\n[INFO] You have been logged out. Returning to Login Portal...");

        } catch (AuthenticationException e) {
            System.err.println("[LOGIN FAILED] " + e.getMessage());
        } catch (DatabaseOperationException e) {
            System.err.println("[DATABASE ERROR] Could not complete login operation.");
            System.err.println("Details: " + e.getMessage());
            System.err.println("Please ensure MySQL service is running and DB credentials in DBConnection.java are correct.");
        }
    }
}
