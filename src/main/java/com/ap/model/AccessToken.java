package com.ap.model;

import java.time.LocalDateTime;

/**
 * Represents an access token for package pickup in the Amazon Locker system.
 * Each token has a unique code, expiration time, and associated compartment.
 */
public class AccessToken {
    private final String code;
    private final LocalDateTime expiration;
    private final Compartment compartment;
    private boolean used;

    /**
     * Creates a new access token.
     * 
     * @param code The 6-digit access code
     * @param expiration The expiration time
     * @param compartment The associated compartment
     */
    public AccessToken(String code, LocalDateTime expiration, Compartment compartment) {
        this.code = code;
        this.expiration = expiration;
        this.compartment = compartment;
        this.used = false;
    }

    /**
     * Gets the access code.
     * 
     * @return The 6-digit access code
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets the expiration time.
     * 
     * @return The expiration time
     */
    public LocalDateTime getExpiration() {
        return expiration;
    }

    /**
     * Gets the associated compartment.
     * 
     * @return The compartment
     */
    public Compartment getCompartment() {
        return compartment;
    }

    /**
     * Checks if the token has been used.
     * 
     * @return true if used, false otherwise
     */
    public boolean isUsed() {
        return used;
    }

    /**
     * Marks the token as used.
     */
    public void markUsed() {
        this.used = true;
    }

    /**
     * Checks if the token is expired.
     * 
     * @return true if expired, false otherwise
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiration);
    }

    /**
     * Checks if the token is valid (not expired and not used).
     * 
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return !isExpired() && !isUsed();
    }

    @Override
    public String toString() {
        return "AccessToken{" +
                "code='" + code + '\'' +
                ", expiration=" + expiration +
                ", used=" + used +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AccessToken that = (AccessToken) o;
        return code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
