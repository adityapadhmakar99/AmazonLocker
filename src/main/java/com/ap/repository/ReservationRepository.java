package com.ap.repository;

import com.ap.model.Reservation;

import java.util.List;
import java.util.Map;

/**
 * Repository interface for reservation data access operations.
 * Provides abstraction for reservation storage and retrieval.
 */
public interface ReservationRepository {
    
    /**
     * Saves a reservation.
     * 
     * @param reservation The reservation to save
     */
    void save(Reservation reservation);
    
    /**
     * Finds a reservation by its ID.
     * 
     * @param reservationId The reservation ID
     * @return The reservation or null if not found
     */
    Reservation findById(String reservationId);
    
    /**
     * Removes a reservation by its ID.
     * 
     * @param reservationId The reservation ID
     * @return true if removed, false if not found
     */
    boolean removeById(String reservationId);
    
    /**
     * Retrieves all reservations.
     * 
     * @return Map of reservation ID to reservation
     */
    Map<String, Reservation> findAll();
    
    /**
     * Retrieves all expired reservations.
     * 
     * @return List of expired reservations
     */
    List<Reservation> findExpired();
    
    /**
     * Gets the count of active (non-expired) reservations.
     * 
     * @return Number of active reservations
     */
    int getActiveReservationCount();
    
    /**
     * Checks if a reservation ID exists.
     * 
     * @param reservationId The reservation ID
     * @return true if exists, false otherwise
     */
    boolean existsById(String reservationId);
    
    /**
     * Clears all reservations.
     */
    void clearAll();
    
    /**
     * Removes all expired reservations.
     * 
     * @return Number of reservations removed
     */
    int removeExpired();
}
