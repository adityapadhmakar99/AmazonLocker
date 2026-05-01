package com.ap.repository;

import com.ap.model.Compartment;
import com.ap.model.Size;
import com.ap.model.CompartmentStatus;

import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Repository interface for compartment data access operations.
 * Provides abstraction for compartment storage and retrieval.
 */
public interface CompartmentRepository {
    
    /**
     * Finds an available compartment of the specified size.
     * 
     * @param size The compartment size
     * @return An available compartment or null if none found
     */
    Compartment findAvailableCompartment(Size size);
    
    /**
     * Finds an available compartment with fallback to larger sizes.
     * 
     * @param requestedSize The requested size
     * @return An available compartment or null if none found
     */
    Compartment findAvailableCompartmentWithFallback(Size requestedSize);
    
    /**
     * Retrieves a compartment by its ID.
     * 
     * @param compartmentId The compartment ID
     * @return The compartment or null if not found
     */
    Compartment findById(String compartmentId);
    
    /**
     * Retrieves all compartments.
     * 
     * @return List of all compartments
     */
    List<Compartment> findAll();
    
    /**
     * Updates the status of a compartment.
     * 
     * @param compartmentId The compartment ID
     * @param status The new status
     * @return true if successful, false if compartment not found
     */
    boolean updateStatus(String compartmentId, CompartmentStatus status);
    
    /**
     * Gets the count of available compartments by size.
     * 
     * @return Map of size to available count
     */
    Map<Size, Integer> getAvailableCountBySize();
    
    /**
     * Gets the queue of available compartments for a specific size.
     * 
     * @param size The compartment size
     * @return Queue of available compartments
     */
    Queue<Compartment> getAvailableQueue(Size size);
    
    /**
     * Adds a compartment to the available queue for its size.
     * 
     * @param compartment The compartment to add
     */
    void addToAvailableQueue(Compartment compartment);
    
    /**
     * Removes a compartment from the available queue for its size.
     * 
     * @param compartment The compartment to remove
     */
    void removeFromAvailableQueue(Compartment compartment);
    
    /**
     * Initializes the repository with a list of compartments.
     * 
     * @param compartments The compartments to initialize with
     */
    void initialize(List<Compartment> compartments);
}
