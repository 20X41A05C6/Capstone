package com.doconnect.admin.exception;

// Custom exception thrown when a duplicate resource is found
public class DuplicateResourceException extends RuntimeException {

    // Passes custom error message to parent RuntimeException class
    public DuplicateResourceException(String message) {
        super(message);
    }
}