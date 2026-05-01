package com.ap.exception;

/**
 * Exception thrown when an access token is invalid.
 */
public class InvalidTokenException extends LockerException {
    
    public InvalidTokenException() {
        super("Invalid access token code");
    }
    
    public InvalidTokenException(String message) {
        super(message);
    }
}
