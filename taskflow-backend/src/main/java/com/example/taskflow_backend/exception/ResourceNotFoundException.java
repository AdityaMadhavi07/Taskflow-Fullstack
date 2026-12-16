package com.example.taskflow_backend.exception;

// when we extend RuntimeException, we need not write 'throws' on each method
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message); // passes error message to parent RuntimeException
    }
}
