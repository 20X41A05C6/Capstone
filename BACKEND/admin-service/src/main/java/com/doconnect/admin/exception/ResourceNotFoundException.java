package com.doconnect.admin.exception;

// Custom exception thrown when a requested resource is not found
public class ResourceNotFoundException extends RuntimeException {

    // Creates exception with a custom error message
    public ResourceNotFoundException(String message) {
        super(message);
    }

    // Creates exception with resource name and ID
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id: " + id);
    }
}