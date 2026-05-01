package com.ap.exception;

/**
 * Exception thrown when an access token has expired.
 */
public class ExpiredTokenException extends LockerException {
    
    public ExpiredTokenException() {
        super("Access token has expired");
    }
}
