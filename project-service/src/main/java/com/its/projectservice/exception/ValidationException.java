package com.its.projectservice.exception;

/** Signals a business-rule validation failure after request-level Bean Validation succeeds. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
