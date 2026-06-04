package com.doconnect.user.exception;

// Custom exception thrown when an operation is attempted on a closed question
public class QuestionClosedException extends RuntimeException {

    // Passes the custom error message to the parent RuntimeException class
    public QuestionClosedException(String message) {
        super(message);
    }
}