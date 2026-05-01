package com.ap.exception;

/**
 * Base exception class for the Amazon Locker system.
 */
public class LockerException extends Exception {
    
    public LockerException(String message) {
        super(message);
    }
    
    public LockerException(String message, Throwable cause) {
        super(message, cause);
    }
}
