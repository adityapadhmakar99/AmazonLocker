package com.ap.repository.impl;

import com.ap.model.Reservation;
import com.ap.repository.ReservationRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of ReservationRepository.
 * Uses ConcurrentHashMap for thread-safe operations.
 */
public class InMemoryReservationRepository implements ReservationRepository {
    
    private final Map<String, Reservation> reservationMapping;
    
    /**
     * Creates a new in-memory reservation repository.
     */
    public InMemoryReservationRepository() {
        this.reservationMapping = new ConcurrentHashMap<>();
    }
    
    @Override
    public void save(Reservation reservation) {
        reservationMapping.put(reservation.getId(), reservation);
    }
    
    @Override
    public Reservation findById(String reservationId) {
        return reservationMapping.get(reservationId);
    }
    
    @Override
    public boolean removeById(String reservationId) {
        return reservationMapping.remove(reservationId) != null;
    }
    
    @Override
    public Map<String, Reservation> findAll() {
        return new ConcurrentHashMap<>(reservationMapping);
    }
    
    @Override
    public List<Reservation> findExpired() {
        return reservationMapping.values().stream()
                .filter(Reservation::isExpired)
                .toList();
    }
    
    @Override
    public int getActiveReservationCount() {
        return (int) reservationMapping.values().stream()
                .filter(Reservation::isValid)
                .count();
    }
    
    @Override
    public boolean existsById(String reservationId) {
        return reservationMapping.containsKey(reservationId);
    }
    
    @Override
    public void clearAll() {
        reservationMapping.clear();
    }
    
    @Override
    public int removeExpired() {
        int removedCount = 0;
        
        // Find expired reservations
        List<String> expiredIds = reservationMapping.values().stream()
                .filter(Reservation::isExpired)
                .map(Reservation::getId)
                .toList();
        
        // Remove expired reservations
        for (String expiredId : expiredIds) {
            reservationMapping.remove(expiredId);
            removedCount++;
        }
        
        return removedCount;
    }
}
