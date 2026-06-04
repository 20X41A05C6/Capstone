package com.doconnect.user.exception;

// Custom exception thrown when a user performs an unauthorized action
public class UnauthorizedException extends RuntimeException {

    // Passes the custom error message to the parent RuntimeException class
    public UnauthorizedException(String message) {
        super(message);
    }
}