package com.its.projectservice.exception;

/** Signals that the caller lacks the required role or ownership for an operation. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
