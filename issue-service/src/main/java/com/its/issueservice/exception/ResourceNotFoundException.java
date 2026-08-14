package com.its.issueservice.exception;

/** Signals that a requested issue or required downstream resource does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
