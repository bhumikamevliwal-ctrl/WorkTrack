package com.pms.exception;

/**
 * Custom Exception: DatabaseOperationException
 * Demonstrates: Exception Handling (Course Syllabus Unit 3)
 * - Custom checked/unchecked exception handling
 * - Wrapping and propagating underlying SQL exceptions with meaningful messages
 */
public class DatabaseOperationException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;

    public DatabaseOperationException(String message) {
        super(message);
    }

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
