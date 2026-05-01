package com.ap.exception;

/**
 * Exception thrown when no available compartment of the requested size is found.
 */
public class NoAvailableCompartmentException extends LockerException {
    
    public NoAvailableCompartmentException(String size) {
        super("No available compartment of size " + size);
    }
}
