package com.camsen.service;

/** Raised when a sign-in attempt fails. */
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
