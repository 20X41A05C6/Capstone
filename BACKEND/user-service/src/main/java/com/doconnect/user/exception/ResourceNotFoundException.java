package com.doconnect.user.exception;

// Custom exception thrown when a requested resource is not found
public class ResourceNotFoundException extends RuntimeException {

    // Creates an exception with a custom error message
    public ResourceNotFoundException(String message) {
        super(message);
    }

    // Creates an exception with resource name and id details
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id: " + id);
    }
}