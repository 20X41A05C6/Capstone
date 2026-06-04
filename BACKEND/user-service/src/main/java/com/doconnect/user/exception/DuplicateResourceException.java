package com.doconnect.user.exception;

// Custom exception thrown when attempting to create a duplicate resource
public class DuplicateResourceException extends RuntimeException {

    // Passes the custom error message to the parent RuntimeException class
    public DuplicateResourceException(String message) {
        super(message);
    }
}