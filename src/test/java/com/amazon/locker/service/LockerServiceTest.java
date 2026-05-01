package com.amazon.locker.service;

import com.ap.exception.InvalidTokenException;
import com.ap.exception.NoAvailableCompartmentException;
import com.ap.model.Compartment;
import com.ap.model.CompartmentStatus;
import com.ap.model.Size;
import com.ap.service.LockerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the LockerService class.
 */
class LockerServiceTest {
    
    private LockerService locker;
    private List<Compartment> compartments;
    
    @BeforeEach
    void setUp() {
        compartments = createTestCompartments();
        locker = new LockerService(compartments);
    }
    
    @Test
    void testDepositPackage_Success() throws Exception {
        String token = locker.depositPackage(Size.SMALL);
        
        assertNotNull(token);
        assertEquals(6, token.length());
        assertTrue(token.matches("\\d{6}"));
        
        // Verify compartment is occupied
        assertEquals(2, locker.getAvailableCompartmentCount().get(Size.SMALL));
        assertEquals(1, locker.getActiveTokenCount());
    }
    
    @Test
    void testDepositPackage_NoAvailableCompartment() {
        // Fill all small compartments
        try {
            locker.depositPackage(Size.SMALL);
            locker.depositPackage(Size.SMALL);
            locker.depositPackage(Size.SMALL);
        } catch (Exception e) {
            fail("Should not throw exception for available compartments");
        }
        
        // Try to deposit one more - should fail
        assertThrows(NoAvailableCompartmentException.class, () -> {
            locker.depositPackage(Size.SMALL);
        });
    }
    
    @Test
    void testPickup_Success() throws Exception {
        String token = locker.depositPackage(Size.SMALL);
        
        // Should be able to pickup
        assertDoesNotThrow(() -> locker.pickup(token));
        
        // Verify compartment is available again
        assertEquals(3, locker.getAvailableCompartmentCount().get(Size.SMALL));
        assertEquals(0, locker.getActiveTokenCount());
    }
    
    @Test
    void testPickup_InvalidToken() {
        assertThrows(InvalidTokenException.class, () -> {
            locker.pickup("999999");
        });
    }
    
    @Test
    void testPickup_EmptyToken() {
        assertThrows(InvalidTokenException.class, () -> {
            locker.pickup("");
        });
        
        assertThrows(InvalidTokenException.class, () -> {
            locker.pickup(null);
        });
    }
    
    @Test
    void testPickup_NullToken() {
        assertThrows(InvalidTokenException.class, () -> {
            locker.pickup(null);
        });
    }
    
    @Test
    void testPickup_AlreadyUsedToken() throws Exception {
        String token = locker.depositPackage(Size.SMALL);
        
        // Use token once
        locker.pickup(token);
        
        // Try to use again - should fail
        assertThrows(InvalidTokenException.class, () -> {
            locker.pickup(token);
        });
    }
    
    @Test
    void testDepositAndPickup_MultipleSizes() throws Exception {
        String smallToken = locker.depositPackage(Size.SMALL);
        String mediumToken = locker.depositPackage(Size.MEDIUM);
        String largeToken = locker.depositPackage(Size.LARGE);
        
        assertEquals(2, locker.getAvailableCompartmentCount().get(Size.SMALL));
        assertEquals(1, locker.getAvailableCompartmentCount().get(Size.MEDIUM));
        assertEquals(0, locker.getAvailableCompartmentCount().get(Size.LARGE));
        
        locker.pickup(smallToken);
        locker.pickup(mediumToken);
        locker.pickup(largeToken);
        
        assertEquals(3, locker.getAvailableCompartmentCount().get(Size.SMALL));
        assertEquals(2, locker.getAvailableCompartmentCount().get(Size.MEDIUM));
        assertEquals(1, locker.getAvailableCompartmentCount().get(Size.LARGE));
    }
    
    @Test
    void testSetCompartmentStatus_Success() {
        List<Compartment> allCompartments = locker.getCompartmentStatus();
        String compartmentId = allCompartments.get(0).getId();
        
        assertTrue(locker.setCompartmentStatus(compartmentId, CompartmentStatus.OUT_OF_SERVICE));
        
        Compartment compartment = findCompartmentById(compartmentId);
        assertEquals(CompartmentStatus.OUT_OF_SERVICE, compartment.getStatus());
    }
    
    @Test
    void testSetCompartmentStatus_NotFound() {
        assertFalse(locker.setCompartmentStatus("non-existent-id", CompartmentStatus.OUT_OF_SERVICE));
    }
    
    @Test
    void testSetCompartmentStatus_UpdatesAvailability() {
        List<Compartment> allCompartments = locker.getCompartmentStatus();
        Compartment smallCompartment = allCompartments.stream()
                .filter(c -> c.getSize() == Size.SMALL)
                .findFirst()
                .orElseThrow();
        
        // Set out of service - should reduce available count
        locker.setCompartmentStatus(smallCompartment.getId(), CompartmentStatus.OUT_OF_SERVICE);
        assertEquals(2, locker.getAvailableCompartmentCount().get(Size.SMALL));
        
        // Set back to available - should increase count
        locker.setCompartmentStatus(smallCompartment.getId(), CompartmentStatus.AVAILABLE);
        assertEquals(3, locker.getAvailableCompartmentCount().get(Size.SMALL));
    }
    
    @Test
    void testGetAvailableCompartmentWithFallback_ExactSize() throws Exception {
        Compartment compartment = locker.getAvailableCompartmentWithFallback(Size.SMALL);
        
        assertNotNull(compartment);
        assertEquals(Size.SMALL, compartment.getSize());
        assertEquals(CompartmentStatus.AVAILABLE, compartment.getStatus());
    }
    
    @Test
    void testGetAvailableCompartmentWithFallback_FallbackToLarger() throws Exception {
        // Occupy all small compartments
        locker.depositPackage(Size.SMALL);
        locker.depositPackage(Size.SMALL);
        locker.depositPackage(Size.SMALL);
        
        // Should fallback to medium
        Compartment compartment = locker.getAvailableCompartmentWithFallback(Size.SMALL);
        
        assertNotNull(compartment);
        assertEquals(Size.MEDIUM, compartment.getSize());
    }
    
    @Test
    void testGetAvailableCompartmentWithFallback_NoCompartmentsAvailable() throws Exception {
        // Occupy all compartments
        locker.depositPackage(Size.SMALL);
        locker.depositPackage(Size.SMALL);
        locker.depositPackage(Size.SMALL);
        locker.depositPackage(Size.MEDIUM);
        locker.depositPackage(Size.MEDIUM);
        locker.depositPackage(Size.LARGE);
        
        Compartment compartment = locker.getAvailableCompartmentWithFallback(Size.SMALL);
        assertNull(compartment);
    }
    
    @Test
    void testOpenExpiredCompartments() throws Exception {
        // Deposit some packages
        locker.depositPackage(Size.SMALL);
        locker.depositPackage(Size.MEDIUM);
        
        // This would normally wait for expiration, but we'll just test the method doesn't crash
        assertDoesNotThrow(() -> locker.openExpiredCompartments());
    }
    
    @Test
    void testGetCompartmentStatus() {
        List<Compartment> status = locker.getCompartmentStatus();
        
        assertEquals(6, status.size());
        assertEquals(3, status.stream().filter(c -> c.getSize() == Size.SMALL).count());
        assertEquals(2, status.stream().filter(c -> c.getSize() == Size.MEDIUM).count());
        assertEquals(1, status.stream().filter(c -> c.getSize() == Size.LARGE).count());
    }
    
    @Test
    void testGetActiveTokenCount() throws Exception {
        assertEquals(0, locker.getActiveTokenCount());
        
        locker.depositPackage(Size.SMALL);
        assertEquals(1, locker.getActiveTokenCount());
        
        locker.depositPackage(Size.MEDIUM);
        assertEquals(2, locker.getActiveTokenCount());
        
        // Pickup should reduce count
        String token = locker.depositPackage(Size.LARGE);
        assertEquals(3, locker.getActiveTokenCount());
        
        locker.pickup(token);
        assertEquals(2, locker.getActiveTokenCount());
    }
    
    @Test
    void testGetAvailableCompartmentCount() {
        assertEquals(3, locker.getAvailableCompartmentCount().get(Size.SMALL));
        assertEquals(2, locker.getAvailableCompartmentCount().get(Size.MEDIUM));
        assertEquals(1, locker.getAvailableCompartmentCount().get(Size.LARGE));
    }
    
    @Test
    void testInitialState() {
        assertEquals(0, locker.getActiveTokenCount());
        assertEquals(3, locker.getAvailableCompartmentCount().get(Size.SMALL));
        assertEquals(2, locker.getAvailableCompartmentCount().get(Size.MEDIUM));
        assertEquals(1, locker.getAvailableCompartmentCount().get(Size.LARGE));
        
        // All compartments should be available initially
        for (Compartment compartment : locker.getCompartmentStatus()) {
            assertEquals(CompartmentStatus.AVAILABLE, compartment.getStatus());
        }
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
    
    private Compartment findCompartmentById(String id) {
        return compartments.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
