package com.its.projectservice.exception;

/** Signals that a requested project does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
