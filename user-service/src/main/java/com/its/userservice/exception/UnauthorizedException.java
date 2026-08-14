package com.its.userservice.exception;

/** Signals an authentication failure caused by invalid login credentials. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
