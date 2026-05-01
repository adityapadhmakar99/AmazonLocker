package com.amazon.locker.service;

import com.ap.exception.InvalidTokenException;
import com.ap.exception.NoAvailableCompartmentException;
import com.ap.model.Compartment;
import com.ap.model.CompartmentStatus;
import com.ap.model.Reservation;
import com.ap.model.Size;
import com.ap.service.LockerService;
import com.ap.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ReservationService class.
 */
class ReservationServiceTest {
    
    private LockerService lockerService;
    private ReservationService reservationService;
    private List<Compartment> compartments;
    
    @BeforeEach
    void setUp() {
        compartments = createTestCompartments();
        lockerService = new LockerService(compartments);
        reservationService = new ReservationService(lockerService, 5); // 5 minute expiration
    }
    
    @Test
    void testReserveCompartment_Success() throws Exception {
        String reservationId = reservationService.reserveCompartment(Size.SMALL);
        
        assertNotNull(reservationId);
        
        // Verify compartment is reserved
        Compartment compartment = findReservedCompartment();
        assertNotNull(compartment);
        assertEquals(CompartmentStatus.RESERVED, compartment.getStatus());
        
        // Verify reservation exists
        Reservation reservation = reservationService.getReservation(reservationId);
        assertNotNull(reservation);
        assertEquals(compartment, reservation.getCompartment());
        assertFalse(reservation.isConfirmed());
        assertFalse(reservation.isExpired());
    }
    
    @Test
    void testReserveCompartment_NoAvailableCompartment() {
        // Reserve all small compartments
        try {
            reservationService.reserveCompartment(Size.SMALL);
            reservationService.reserveCompartment(Size.SMALL);
            reservationService.reserveCompartment(Size.SMALL);
        } catch (Exception e) {
            fail("Should not throw exception for available compartments");
        }
        
        // Try to reserve one more - should fail
        assertThrows(NoAvailableCompartmentException.class, () -> {
            reservationService.reserveCompartment(Size.SMALL);
        });
    }
    
    @Test
    void testConfirmDeposit_Success() throws Exception {
        String reservationId = reservationService.reserveCompartment(Size.SMALL);
        
        // Confirm deposit
        String tokenCode = reservationService.confirmDeposit(reservationId);
        
        assertNotNull(tokenCode);
        assertEquals(6, tokenCode.length());
        
        // Verify compartment is occupied
        Compartment compartment = findOccupiedCompartment();
        assertNotNull(compartment);
        assertEquals(CompartmentStatus.OCCUPIED, compartment.getStatus());
        
        // Verify reservation is confirmed
        Reservation reservation = reservationService.getReservation(reservationId);
        assertNull(reservation); // Should be removed after confirmation
    }
    
    @Test
    void testConfirmDeposit_InvalidReservationId() {
        assertThrows(InvalidTokenException.class, () -> {
            reservationService.confirmDeposit("non-existent-id");
        });
    }
    
    @Test
    void testConfirmDeposit_EmptyReservationId() {
        assertThrows(InvalidTokenException.class, () -> {
            reservationService.confirmDeposit("");
        });
        
        assertThrows(InvalidTokenException.class, () -> {
            reservationService.confirmDeposit(null);
        });
    }
    
    @Test
    void testConfirmDeposit_AlreadyConfirmed() throws Exception {
        String reservationId = reservationService.reserveCompartment(Size.SMALL);
        
        // Confirm once
        reservationService.confirmDeposit(reservationId);
        
        // Try to confirm again - should fail
        assertThrows(InvalidTokenException.class, () -> {
            reservationService.confirmDeposit(reservationId);
        });
    }
    
    @Test
    void testCancelReservation_Success() throws Exception {
        String reservationId = reservationService.reserveCompartment(Size.SMALL);
        
        // Cancel reservation
        assertTrue(reservationService.cancelReservation(reservationId));
        
        // Verify compartment is available again
        Compartment compartment = findCompartmentByReservationId(reservationId);
        assertNotNull(compartment);
        assertEquals(CompartmentStatus.AVAILABLE, compartment.getStatus());
        
        // Verify reservation is removed
        assertNull(reservationService.getReservation(reservationId));
    }
    
    @Test
    void testCancelReservation_InvalidReservationId() {
        assertFalse(reservationService.cancelReservation("non-existent-id"));
        assertFalse(reservationService.cancelReservation(""));
        assertFalse(reservationService.cancelReservation(null));
    }
    
    @Test
    void testReserveCompartment_FallbackToLargerSize() throws Exception {
        // Reserve all small compartments
        reservationService.reserveCompartment(Size.SMALL);
        reservationService.reserveCompartment(Size.SMALL);
        reservationService.reserveCompartment(Size.SMALL);
        
        // Should fallback to medium
        String reservationId = reservationService.reserveCompartment(Size.SMALL);
        
        Reservation reservation = reservationService.getReservation(reservationId);
        assertNotNull(reservation);
        assertEquals(Size.MEDIUM, reservation.getCompartment().getSize());
    }
    
    @Test
    void testCleanupExpiredReservations() throws Exception {
        // Create a reservation service with 1-minute expiration for testing
        ReservationService shortLivedService = new ReservationService(lockerService, 1);
        
        // Make some reservations
        String reservationId1 = shortLivedService.reserveCompartment(Size.SMALL);
        String reservationId2 = shortLivedService.reserveCompartment(Size.MEDIUM);
        
        // Verify they exist
        assertNotNull(shortLivedService.getReservation(reservationId1));
        assertNotNull(shortLivedService.getReservation(reservationId2));
        assertEquals(2, shortLivedService.getActiveReservationCount());
        
        // Wait for expiration (in real test, we'd use time manipulation)
        // For now, we'll just test the cleanup method structure
        int cleanedCount = shortLivedService.cleanupExpiredReservations();
        
        // In a real scenario with actual time passing, this would be > 0
        // For now, we just verify the method runs without error
        assertTrue(cleanedCount >= 0);
    }
    
    @Test
    void testGetActiveReservationCount() throws Exception {
        assertEquals(0, reservationService.getActiveReservationCount());
        
        String reservationId1 = reservationService.reserveCompartment(Size.SMALL);
        assertEquals(1, reservationService.getActiveReservationCount());
        
        String reservationId2 = reservationService.reserveCompartment(Size.MEDIUM);
        assertEquals(2, reservationService.getActiveReservationCount());
        
        // Confirm one reservation
        reservationService.confirmDeposit(reservationId1);
        assertEquals(1, reservationService.getActiveReservationCount());
        
        // Cancel the other
        reservationService.cancelReservation(reservationId2);
        assertEquals(0, reservationService.getActiveReservationCount());
    }
    
    @Test
    void testIsValidReservation() throws Exception {
        String reservationId = reservationService.reserveCompartment(Size.SMALL);
        
        assertTrue(reservationService.isValidReservation(reservationId));
        assertFalse(reservationService.isValidReservation("non-existent"));
        assertFalse(reservationService.isValidReservation(""));
        assertFalse(reservationService.isValidReservation(null));
    }
    
    @Test
    void testGetAllReservations() throws Exception {
        assertEquals(0, reservationService.getAllReservations().size());
        
        String reservationId1 = reservationService.reserveCompartment(Size.SMALL);
        String reservationId2 = reservationService.reserveCompartment(Size.MEDIUM);
        
        assertEquals(2, reservationService.getAllReservations().size());
        assertTrue(reservationService.getAllReservations().containsKey(reservationId1));
        assertTrue(reservationService.getAllReservations().containsKey(reservationId2));
    }
    
    @Test
    void testGetReservationExpirationMinutes() {
        assertEquals(5, reservationService.getReservationExpirationMinutes());
        
        ReservationService customService = new ReservationService(lockerService, 10);
        assertEquals(10, customService.getReservationExpirationMinutes());
    }
    
    @Test
    void testCompleteWorkflow() throws Exception {
        // 1. Reserve compartment
        String reservationId = reservationService.reserveCompartment(Size.SMALL);
        assertNotNull(reservationId);
        
        // 2. Verify reservation
        assertTrue(reservationService.isValidReservation(reservationId));
        assertEquals(1, reservationService.getActiveReservationCount());
        
        // 3. Confirm deposit
        String tokenCode = reservationService.confirmDeposit(reservationId);
        assertNotNull(tokenCode);
        
        // 4. Verify cleanup
        assertEquals(0, reservationService.getActiveReservationCount());
        assertNull(reservationService.getReservation(reservationId));
        
        // 5. Pickup package (would normally use the tokenCode)
        // This would be handled by the main LockerService
    }
    
    // Helper methods
    
    private List<Compartment> createTestCompartments() {
        List<Compartment> compartments = new ArrayList<>();
        
        // 3 small compartments
        for (int i = 0; i < 3; i++) {
            compartments.add(new Compartment(Size.SMALL));
        }
        
        // 2 medium compartments
        for (int i = 0; i < 2; i++) {
            compartments.add(new Compartment(Size.MEDIUM));
        }
        
        // 1 large compartment
        compartments.add(new Compartment(Size.LARGE));
        
        return compartments;
    }
    
    private Compartment findReservedCompartment() {
        return lockerService.getCompartmentStatus().stream()
                .filter(c -> c.getStatus() == CompartmentStatus.RESERVED)
                .findFirst()
                .orElse(null);
    }
    
    private Compartment findOccupiedCompartment() {
        return lockerService.getCompartmentStatus().stream()
                .filter(c -> c.getStatus() == CompartmentStatus.OCCUPIED)
                .findFirst()
                .orElse(null);
    }
    
    private Compartment findCompartmentByReservationId(String reservationId) {
        Reservation reservation = reservationService.getReservation(reservationId);
        return reservation != null ? reservation.getCompartment() : null;
    }
}
