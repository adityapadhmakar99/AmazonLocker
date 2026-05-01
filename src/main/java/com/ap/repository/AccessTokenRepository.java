package com.ap.repository;

import com.ap.model.AccessToken;

import java.util.List;
import java.util.Map;

/**
 * Repository interface for access token data access operations.
 * Provides abstraction for token storage and retrieval.
 */
public interface AccessTokenRepository {
    
    /**
     * Saves an access token.
     * 
     * @param accessToken The access token to save
     */
    void save(AccessToken accessToken);
    
    /**
     * Finds an access token by its code.
     * 
     * @param tokenCode The token code
     * @return The access token or null if not found
     */
    AccessToken findByCode(String tokenCode);
    
    /**
     * Removes an access token by its code.
     * 
     * @param tokenCode The token code
     * @return true if removed, false if not found
     */
    boolean removeByCode(String tokenCode);
    
    /**
     * Retrieves all access tokens.
     * 
     * @return List of all access tokens
     */
    List<AccessToken> findAll();
    
    /**
     * Retrieves all expired access tokens.
     * 
     * @return List of expired access tokens
     */
    List<AccessToken> findExpired();
    
    /**
     * Gets the count of active (non-expired) access tokens.
     * 
     * @return Number of active tokens
     */
    int getActiveTokenCount();
    
    /**
     * Checks if a token code exists.
     * 
     * @param tokenCode The token code
     * @return true if exists, false otherwise
     */
    boolean existsByCode(String tokenCode);
    
    /**
     * Clears all access tokens.
     */
    void clearAll();
}
