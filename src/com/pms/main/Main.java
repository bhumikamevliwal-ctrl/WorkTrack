package com.pms.main;

import com.pms.console.LoginConsole;
import com.pms.utilities.AutoBackupThread;

import java.util.Scanner;

/**
 * Application Entry Point: Main
 * Project: ProjectManagementSystemJDBC
 * Course Syllabus: 25CSE0202 Programming in Java
 *
 * Demonstrates:
 * - Application bootstrap and console lifecycle
 * - Proper resource management with Scanner
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("*************************************************************");
        System.out.println("*                                                           *");
        System.out.println("*       WELCOME TO PROJECT MANAGEMENT SYSTEM (JDBC)         *");
        System.out.println("*             Database-Driven Console Application           *");
        System.out.println("*                                                           *");
        System.out.println("*************************************************************");
       
        // Start background daemon thread
        new AutoBackupThread().start();
        
        // Scanner instance shared across console views
        Scanner scanner = new Scanner(System.in);
        
        try {
            LoginConsole loginConsole = new LoginConsole(scanner);
            loginConsole.start();
        } catch (Exception e) {
            System.err.println("\n[FATAL ERROR] An unexpected error occurred in application execution:");
            e.printStackTrace();
        } finally {
            scanner.close();
            System.out.println("[APPLICATION TERMINATED]");
        }
    }
}
