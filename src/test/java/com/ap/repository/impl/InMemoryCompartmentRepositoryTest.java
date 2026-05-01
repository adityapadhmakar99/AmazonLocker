package com.ap.repository.impl;

import com.ap.model.Compartment;
import com.ap.model.Size;
import com.ap.model.CompartmentStatus;
import com.ap.repository.CompartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for InMemoryCompartmentRepository to verify fallback logic.
 */
public class InMemoryCompartmentRepositoryTest {
    
    private CompartmentRepository repository;
    
    @BeforeEach
    void setUp() {
        repository = new InMemoryCompartmentRepository();
        
        // Create test compartments
        List<Compartment> compartments = Arrays.asList(
            new Compartment(Size.SMALL),
            new Compartment(Size.SMALL),
            new Compartment(Size.MEDIUM),
            new Compartment(Size.MEDIUM),
            new Compartment(Size.LARGE)
        );
        
        repository.initialize(compartments);
    }
    
    @Test
    void testFallbackFromMediumToLarge() {
        // Occupy all medium compartments
        repository.updateStatus(repository.findAvailableCompartment(Size.MEDIUM).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.MEDIUM).getId(), CompartmentStatus.OCCUPIED);
        
        // Try to get medium compartment - should fallback to large
        Compartment compartment = repository.findAvailableCompartmentWithFallback(Size.MEDIUM);
        
        assertNotNull(compartment, "Should find a compartment via fallback");
        assertEquals(Size.LARGE, compartment.getSize(), "Should fallback to LARGE compartment");
    }
    
    @Test
    void testFallbackFromSmallToMedium() {
        // Occupy all small compartments
        repository.updateStatus(repository.findAvailableCompartment(Size.SMALL).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.SMALL).getId(), CompartmentStatus.OCCUPIED);
        
        // Try to get small compartment - should fallback to medium
        Compartment compartment = repository.findAvailableCompartmentWithFallback(Size.SMALL);
        
        assertNotNull(compartment, "Should find a compartment via fallback");
        assertEquals(Size.MEDIUM, compartment.getSize(), "Should fallback to MEDIUM compartment");
    }
    
    @Test
    void testFallbackFromSmallToLarge() {
        // Occupy all small and medium compartments
        repository.updateStatus(repository.findAvailableCompartment(Size.SMALL).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.SMALL).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.MEDIUM).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.MEDIUM).getId(), CompartmentStatus.OCCUPIED);
        
        // Try to get small compartment - should fallback to large
        Compartment compartment = repository.findAvailableCompartmentWithFallback(Size.SMALL);
        
        assertNotNull(compartment, "Should find a compartment via fallback");
        assertEquals(Size.LARGE, compartment.getSize(), "Should fallback to LARGE compartment");
    }
    
    @Test
    void testNoFallbackAvailable() {
        // Occupy all compartments
        repository.updateStatus(repository.findAvailableCompartment(Size.SMALL).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.SMALL).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.MEDIUM).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.MEDIUM).getId(), CompartmentStatus.OCCUPIED);
        repository.updateStatus(repository.findAvailableCompartment(Size.LARGE).getId(), CompartmentStatus.OCCUPIED);
        
        // Try to get any compartment - should return null
        Compartment compartment = repository.findAvailableCompartmentWithFallback(Size.SMALL);
        
        assertNull(compartment, "Should return null when no compartments available");
    }
}
