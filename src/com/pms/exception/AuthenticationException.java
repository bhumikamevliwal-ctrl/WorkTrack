package com.pms.exception;

/**
 * Custom Exception: AuthenticationException
 * Demonstrates: Exception Handling (Course Syllabus Unit 3)
 * - Thrown when invalid credentials are provided during login
 */
public class AuthenticationException extends Exception {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
