package com.its.userservice.exception;

/** Signals a request that conflicts with existing user data, such as a duplicate email. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
