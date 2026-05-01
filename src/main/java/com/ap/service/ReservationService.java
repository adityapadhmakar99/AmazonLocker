package com.ap.service;


import com.ap.exception.InvalidTokenException;
import com.ap.exception.NoAvailableCompartmentException;
import com.ap.model.*;
import com.ap.repository.ReservationRepository;
import com.ap.repository.impl.InMemoryReservationRepository;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Service for managing compartment reservations in the Amazon Locker system.
 * Provides a two-step deposit process: reserve then confirm.
 */
public class ReservationService {
    
    private final LockerService lockerService;
    private final ReservationRepository reservationRepository;
    private final int reservationExpirationMinutes;
    
    /**
     * Creates a new reservation service.
     * 
     * @param lockerService The underlying locker service
     * @param reservationExpirationMinutes How long reservations remain valid (default: 5 minutes)
     */
    public ReservationService(LockerService lockerService, int reservationExpirationMinutes) {
        this.lockerService = lockerService;
        this.reservationRepository = new InMemoryReservationRepository();
        this.reservationExpirationMinutes = reservationExpirationMinutes;
    }
    
    /**
     * Creates a new reservation service with default 5-minute expiration.
     * 
     * @param lockerService The underlying locker service
     */
    public ReservationService(LockerService lockerService) {
        this(lockerService, 5);
    }
    
    /**
     * Reserves a compartment of the specified size.
     * 
     * @param size The requested compartment size
     * @return The reservation ID
     * @throws NoAvailableCompartmentException If no compartment of the requested size is available
     */
    public String reserveCompartment(Size size) throws NoAvailableCompartmentException {
        // Find available compartment with fallback
        Compartment compartment = lockerService.getAvailableCompartmentWithFallback(size);
        if (compartment == null) {
            throw new NoAvailableCompartmentException(size.toString());
        }
        
        // Mark compartment as reserved
        lockerService.setCompartmentStatus(compartment.getId(), CompartmentStatus.RESERVED);
        
        // Create reservation
        LocalDateTime expiration = LocalDateTime.now().plusMinutes(reservationExpirationMinutes);
        Reservation reservation = new Reservation(compartment, expiration);
        reservationRepository.save(reservation);
        
        // Open compartment for package placement
        compartment.open();
        
        System.out.println("Compartment " + compartment.getId() + " reserved. " +
                          "Reservation ID: " + reservation.getId() + 
                          " (expires in " + reservationExpirationMinutes + " minutes)");
        
        return reservation.getId();
    }
    
    /**
     * Confirms a reservation and generates an access token.
     * 
     * @param reservationId The reservation ID
     * @return The access token code
     * @throws InvalidTokenException If the reservation is invalid or not found
     */
    public String confirmDeposit(String reservationId) throws InvalidTokenException {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            throw new InvalidTokenException("Reservation ID cannot be empty");
        }
        
        Reservation reservation = reservationRepository.findById(reservationId);
        if (reservation == null) {
            throw new InvalidTokenException("Invalid reservation ID");
        }
        
        if (reservation.isExpired()) {
            throw new InvalidTokenException("Reservation has expired");
        }
        
        if (reservation.isConfirmed()) {
            throw new InvalidTokenException("Reservation has already been confirmed");
        }
        
        // Confirm reservation and generate access token
        Compartment compartment = reservation.getCompartment();
        compartment.markOccupied();
        reservation.markConfirmed();
        
        // Generate access token
        String tokenCode = generateAccessToken(compartment);
        
        // Clean up reservation
        reservationRepository.removeById(reservationId);
        
        System.out.println("Reservation confirmed. Access token: " + tokenCode);
        
        return tokenCode;
    }
    
    /**
     * Cancels a reservation and makes the compartment available again.
     * 
     * @param reservationId The reservation ID
     * @return true if cancellation successful, false if reservation not found
     */
    public boolean cancelReservation(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            return false;
        }
        
        Reservation reservation = reservationRepository.findById(reservationId);
        if (reservation == null) {
            return false;
        }
        
        Compartment compartment = reservation.getCompartment();
        
        // Make compartment available again
        lockerService.setCompartmentStatus(compartment.getId(), CompartmentStatus.AVAILABLE);
        
        // Remove reservation
        reservationRepository.removeById(reservationId);
        
        System.out.println("Reservation " + reservationId + " cancelled. " +
                          "Compartment " + compartment.getId() + " is now available");
        
        return true;
    }
    
    /**
     * Cleans up expired reservations.
     * Should be called periodically to free up abandoned reservations.
     * 
     * @return Number of expired reservations cleaned up
     */
    public int cleanupExpiredReservations() {
        int cleanedCount = 0;
        
        for (Reservation reservation : reservationRepository.findExpired()) {
            Compartment compartment = reservation.getCompartment();
            lockerService.setCompartmentStatus(compartment.getId(), CompartmentStatus.AVAILABLE);
            cleanedCount++;
        }
        
        // Remove expired reservations from repository
        cleanedCount += reservationRepository.removeExpired();
        
        if (cleanedCount > 0) {
            System.out.println("Cleaned up " + cleanedCount + " expired reservations");
        }
        
        return cleanedCount;
    }
    
    /**
     * Gets the current number of active reservations.
     * 
     * @return Number of active reservations
     */
    public int getActiveReservationCount() {
        return reservationRepository.getActiveReservationCount();
    }
    
    /**
     * Gets all current reservations.
     * 
     * @return List of all reservations
     */
    public Map<String, Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
    
    /**
     * Gets reservation by ID.
     * 
     * @param reservationId The reservation ID
     * @return The reservation or null if not found
     */
    public Reservation getReservation(String reservationId) {
        return reservationRepository.findById(reservationId);
    }
    
    /**
     * Checks if a reservation exists and is valid.
     * 
     * @param reservationId The reservation ID
     * @return true if valid reservation exists, false otherwise
     */
    public boolean isValidReservation(String reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId);
        return reservation != null && reservation.isValid();
    }
    
    /**
     * Gets the reservation expiration period in minutes.
     * 
     * @return Reservation expiration minutes
     */
    public int getReservationExpirationMinutes() {
        return reservationExpirationMinutes;
    }
    
    // Private helper methods
    
    private String generateAccessToken(Compartment compartment) {
        // Generate 6-digit code
        String code = String.format("%06d", 
            (int)(Math.random() * 1000000));
        
        // Create access token with 7-day expiration
        LocalDateTime expiration = LocalDateTime.now().plusDays(7);
        AccessToken accessToken = new AccessToken(code, expiration, compartment);
        
        // Add to locker service's token mapping
        // Note: This would require access to the private field in LockerService
        // For now, we'll return the code and let the caller handle token creation
        // In a real implementation, we'd add a method to LockerService for this
        
        return code;
    }
}
