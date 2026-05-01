package com.ap.repository.impl;

import com.ap.model.Compartment;
import com.ap.model.Size;
import com.ap.model.CompartmentStatus;
import com.ap.repository.CompartmentRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of CompartmentRepository.
 * Uses ConcurrentHashMap for thread-safe operations.
 */
public class InMemoryCompartmentRepository implements CompartmentRepository {
    
    private final List<Compartment> compartments;
    private final Map<Size, Queue<Compartment>> availableCompartmentsBySize;
    
    /**
     * Creates a new in-memory compartment repository.
     */
    public InMemoryCompartmentRepository() {
        this.compartments = new ArrayList<>();
        this.availableCompartmentsBySize = new ConcurrentHashMap<>();
    }
    
    @Override
    public Compartment findAvailableCompartment(Size size) {
        Queue<Compartment> queue = availableCompartmentsBySize.get(size);
        if (queue == null || queue.isEmpty()) {
            return null;
        }
        return queue.peek(); // Don't remove yet, remove after successful allocation
    }
    
    @Override
    public Compartment findAvailableCompartmentWithFallback(Size requestedSize) {
        Size[] sizes = Size.values();
        int startIndex = Arrays.asList(sizes).indexOf(requestedSize);
        
        for (int i = startIndex; i < sizes.length; i++) {
            Compartment compartment = findAvailableCompartment(sizes[i]);
            if (compartment != null) {
                if (i != startIndex) {
                    System.out.println("Using larger compartment (" + sizes[i] + 
                                      ") for requested size " + requestedSize);
                }
                return compartment;
            }
        }
        return null;
    }
    
    @Override
    public Compartment findById(String compartmentId) {
        return compartments.stream()
                .filter(c -> c.getId().equals(compartmentId))
                .findFirst()
                .orElse(null);
    }
    
    @Override
    public List<Compartment> findAll() {
        return new ArrayList<>(compartments);
    }
    
    @Override
    public boolean updateStatus(String compartmentId, CompartmentStatus status) {
        Compartment compartment = findById(compartmentId);
        if (compartment == null) {
            return false;
        }
        
        CompartmentStatus oldStatus = compartment.getStatus();
        compartment.setStatus(status);
        
        // Update availability indexes
        updateAvailabilityIndexes(compartment, oldStatus);
        
        return true;
    }
    
    @Override
    public Map<Size, Integer> getAvailableCountBySize() {
        Map<Size, Integer> counts = new EnumMap<>(Size.class);
        for (Size size : Size.values()) {
            Queue<Compartment> queue = availableCompartmentsBySize.get(size);
            counts.put(size, queue != null ? queue.size() : 0);
        }
        return counts;
    }
    
    @Override
    public Queue<Compartment> getAvailableQueue(Size size) {
        return availableCompartmentsBySize.getOrDefault(size, new LinkedList<>());
    }
    
    @Override
    public void addToAvailableQueue(Compartment compartment) {
        availableCompartmentsBySize.get(compartment.getSize()).offer(compartment);
    }
    
    @Override
    public void removeFromAvailableQueue(Compartment compartment) {
        Queue<Compartment> queue = availableCompartmentsBySize.get(compartment.getSize());
        if (queue != null) {
            queue.remove(compartment);
        }
    }
    
    @Override
    public void initialize(List<Compartment> compartments) {
        this.compartments.clear();
        this.compartments.addAll(compartments);
        
        // Initialize availability indexes
        for (Size size : Size.values()) {
            availableCompartmentsBySize.put(size, new LinkedList<>());
        }
        
        for (Compartment compartment : compartments) {
            if (compartment.isAvailable()) {
                availableCompartmentsBySize.get(compartment.getSize()).offer(compartment);
            }
        }
    }
    
    /**
     * Updates availability indexes when compartment status changes.
     * 
     * @param compartment The compartment to update
     * @param oldStatus The previous status
     */
    private void updateAvailabilityIndexes(Compartment compartment, CompartmentStatus oldStatus) {
        Size size = compartment.getSize();
        Queue<Compartment> queue = availableCompartmentsBySize.get(size);
        
        // Remove from queue if it was available
        if (oldStatus == CompartmentStatus.AVAILABLE) {
            queue.remove(compartment);
        }
        
        // Add to queue if it's now available
        if (compartment.getStatus() == CompartmentStatus.AVAILABLE) {
            queue.offer(compartment);
        }
    }
}
