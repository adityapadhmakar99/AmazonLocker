package com.ap.service;


import com.ap.exception.ExpiredTokenException;
import com.ap.exception.InvalidTokenException;
import com.ap.exception.NoAvailableCompartmentException;
import com.ap.model.AccessToken;
import com.ap.model.Compartment;
import com.ap.model.CompartmentStatus;
import com.ap.model.Size;
import com.ap.repository.AccessTokenRepository;
import com.ap.repository.CompartmentRepository;
import com.ap.repository.impl.InMemoryAccessTokenRepository;
import com.ap.repository.impl.InMemoryCompartmentRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Main service class for the Amazon Locker system.
 * Manages compartments, access tokens, and all locker operations.
 */
public class LockerService {
    
    private final CompartmentRepository compartmentRepository;
    private final AccessTokenRepository accessTokenRepository;
    
    /**
     * Creates a new locker service with the specified compartments.
     * 
     * @param compartments List of compartments to initialize the locker with
     */
    public LockerService(List<Compartment> compartments) {
        this.compartmentRepository = new InMemoryCompartmentRepository();
        this.accessTokenRepository = new InMemoryAccessTokenRepository();
        
        // Initialize repositories
        compartmentRepository.initialize(compartments);
    }
    
    /**
     * Creates a new locker service with custom repositories.
     * Useful for testing with mock repositories.
     * 
     * @param compartmentRepository The compartment repository
     * @param accessTokenRepository The access token repository
     */
    public LockerService(CompartmentRepository compartmentRepository, AccessTokenRepository accessTokenRepository) {
        this.compartmentRepository = compartmentRepository;
        this.accessTokenRepository = accessTokenRepository;
    }
    
    /**
     * Deposits a package of the specified size and returns an access token.
     * 
     * @param size The size of the package
     * @return The 6-digit access token code
     * @throws NoAvailableCompartmentException If no compartment of the requested size is available
     */
    public String depositPackage(Size size) throws NoAvailableCompartmentException {
        Compartment compartment = compartmentRepository.findAvailableCompartmentWithFallback(size);
        if (compartment == null) {
            throw new NoAvailableCompartmentException(size.toString());
        }
        
        // Open compartment for package placement
        compartment.open();
        compartment.markOccupied();
        
        // Generate and store access token
        AccessToken accessToken = generateAccessToken(compartment);
        accessTokenRepository.save(accessToken);
        
        // Remove from available queue
        compartmentRepository.removeFromAvailableQueue(compartment);
        
        System.out.println("Package deposited in compartment " + compartment.getId() + 
                          ". Access token: " + accessToken.getCode());
        
        return accessToken.getCode();
    }
    
    /**
     * Retrieves a package using the provided access token.
     * 
     * @param tokenCode The 6-digit access token
     * @throws InvalidTokenException If the token is invalid or not found
     * @throws ExpiredTokenException If the token has expired
     */
    public void pickup(String tokenCode) throws InvalidTokenException, ExpiredTokenException {
        if (tokenCode == null || tokenCode.trim().isEmpty()) {
            throw new InvalidTokenException("Access token code cannot be empty");
        }
        
        AccessToken accessToken = accessTokenRepository.findByCode(tokenCode);
        if (accessToken == null) {
            throw new InvalidTokenException();
        }
        
        if (accessToken.isExpired()) {
            throw new ExpiredTokenException();
        }
        
        if (accessToken.isUsed()) {
            throw new InvalidTokenException("Access token has already been used");
        }
        
        // Valid pickup - open compartment and cleanup
        Compartment compartment = accessToken.getCompartment();
        compartment.open();
        clearDeposit(accessToken);
        
        System.out.println("Package retrieved from compartment " + compartment.getId() + 
                          " using token " + tokenCode);
    }
    
    /**
     * Opens all compartments with expired tokens for staff maintenance.
     */
    public void openExpiredCompartments() {
        System.out.println("Opening expired compartments for staff maintenance...");
        
        for (AccessToken accessToken : accessTokenRepository.findExpired()) {
            Compartment compartment = accessToken.getCompartment();
            compartment.open();
            System.out.println("Opened expired compartment: " + compartment.getId());
        }
    }
    
    /**
     * Sets the status of a specific compartment (for maintenance).
     * 
     * @param compartmentId The ID of the compartment
     * @param status The new status
     * @return true if successful, false if compartment not found
     */
    public boolean setCompartmentStatus(String compartmentId, CompartmentStatus status) {
        return compartmentRepository.updateStatus(compartmentId, status);
    }
    
    /**
     * Gets an available compartment of the specified size with fallback to larger sizes.
     * 
     * @param requestedSize The requested size
     * @return An available compartment or null if none available
     */
    public Compartment getAvailableCompartmentWithFallback(Size requestedSize) {
        return compartmentRepository.findAvailableCompartmentWithFallback(requestedSize);
    }
    
    /**
     * Gets the current status of all compartments.
     * 
     * @return List of all compartments with their status
     */
    public List<Compartment> getCompartmentStatus() {
        return compartmentRepository.findAll();
    }
    
    /**
     * Gets the count of active (non-expired) access tokens.
     * 
     * @return Number of active tokens
     */
    public int getActiveTokenCount() {
        return accessTokenRepository.getActiveTokenCount();
    }
    
    /**
     * Gets the count of available compartments by size.
     * 
     * @return Map of size to available count
     */
    public Map<Size, Integer> getAvailableCompartmentCount() {
        return compartmentRepository.getAvailableCountBySize();
    }
    
    // Private helper methods
    
        
    private AccessToken generateAccessToken(Compartment compartment) {
        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1000000));
        LocalDateTime expiration = LocalDateTime.now().plusDays(7);
        return new AccessToken(code, expiration, compartment);
    }
    
    private void clearDeposit(AccessToken accessToken) {
        Compartment compartment = accessToken.getCompartment();
        compartment.markAvailable();
        accessToken.markUsed();
        accessTokenRepository.removeByCode(accessToken.getCode());
        
        // Add back to available queue
        compartmentRepository.addToAvailableQueue(compartment);
    }
}
