package com.ap.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a reservation for a compartment before actual package deposit.
 * This ensures packages are actually deposited before generating access tokens.
 */
public class Reservation {
    private final String id;
    private final Compartment compartment;
    private final LocalDateTime createdTime;
    private final LocalDateTime expiration;
    private boolean confirmed;

    /**
     * Creates a new reservation for a compartment.
     * 
     * @param compartment The compartment being reserved
     * @param expiration The expiration time for the reservation
     */
    public Reservation(Compartment compartment, LocalDateTime expiration) {
        this.id = UUID.randomUUID().toString();
        this.compartment = compartment;
        this.createdTime = LocalDateTime.now();
        this.expiration = expiration;
        this.confirmed = false;
    }

    /**
     * Gets the unique reservation ID.
     * 
     * @return The reservation ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the reserved compartment.
     * 
     * @return The compartment
     */
    public Compartment getCompartment() {
        return compartment;
    }

    /**
     * Gets the creation time.
     * 
     * @return The creation time
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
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
     * Checks if the reservation has been confirmed.
     * 
     * @return true if confirmed, false otherwise
     */
    public boolean isConfirmed() {
        return confirmed;
    }

    /**
     * Marks the reservation as confirmed.
     */
    public void markConfirmed() {
        this.confirmed = true;
    }

    /**
     * Checks if the reservation is expired.
     * 
     * @return true if expired, false otherwise
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiration);
    }

    /**
     * Checks if the reservation is valid (not expired and not confirmed).
     * 
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return !isExpired() && !isConfirmed();
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "id='" + id + '\'' +
                ", compartmentId=" + compartment.getId() +
                ", created=" + createdTime +
                ", expiration=" + expiration +
                ", confirmed=" + confirmed +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Reservation that = (Reservation) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
