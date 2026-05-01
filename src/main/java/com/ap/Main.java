package com.ap;

import com.ap.exception.InvalidTokenException;
import com.ap.exception.NoAvailableCompartmentException;
import com.ap.model.Compartment;
import com.ap.model.CompartmentStatus;
import com.ap.model.Size;
import com.ap.service.LockerService;

import java.util.ArrayList;
import java.util.List;

/**
 * Main class demonstrating the Amazon Locker system functionality.
 */
public class Main {
    
    public static void main(String[] args) {
        // Initialize locker with compartments
        List<Compartment> compartments = initializeCompartments();
        LockerService locker = new LockerService(compartments);
        
        System.out.println("=== Amazon Locker System Demo ===\n");
        
        // Display initial status
        displayLockerStatus(locker);
        
        try {
            // Demo 1: Normal deposit and pickup
            System.out.println("\n=== Demo 1: Normal Deposit and Pickup ===");
            String token1 = locker.depositPackage(Size.SMALL);
            String token2 = locker.depositPackage(Size.MEDIUM);
            String token3 = locker.depositPackage(Size.LARGE);
            
            displayLockerStatus(locker);
            
            // Pickup packages
            locker.pickup(token1);
            locker.pickup(token2);
            locker.pickup(token3); // Also pick up LARGE to free it for fallback demo
            
            displayLockerStatus(locker);
            
            // Demo 2: Size fallback
            System.out.println("\n=== Demo 2: Size Fallback ===");
            // Occupy all medium compartments
            locker.depositPackage(Size.MEDIUM);
            locker.depositPackage(Size.MEDIUM);
            
            // Try to deposit medium - should fallback to large
            String fallbackToken = locker.depositPackage(Size.MEDIUM);
            System.out.println("Fallback successful with token: " + fallbackToken);
            
            displayLockerStatus(locker);
            
            // Demo 3: Error handling
            System.out.println("\n=== Demo 3: Error Handling ===");
            try {
                locker.depositPackage(Size.SMALL); // Should work
                locker.depositPackage(Size.SMALL); // Should work
                locker.depositPackage(Size.SMALL); // Should fail - no space
            } catch (NoAvailableCompartmentException e) {
                System.out.println("Expected error: " + e.getMessage());
            }
            
            try {
                locker.pickup("999999"); // Invalid token
            } catch (InvalidTokenException e) {
                System.out.println("Expected error: " + e.getMessage());
            }
            
            try {
                locker.pickup(""); // Empty token
            } catch (InvalidTokenException e) {
                System.out.println("Expected error: " + e.getMessage());
            }
            
            // Demo 4: Maintenance operations
            System.out.println("\n=== Demo 4: Maintenance Operations ===");
            List<Compartment> compartmentsList = locker.getCompartmentStatus();
            String compartmentId = compartmentsList.get(0).getId();
            
            // Set compartment out of service
            locker.setCompartmentStatus(compartmentId, CompartmentStatus.OUT_OF_SERVICE);
            displayLockerStatus(locker);
            
            // Put it back in service
            locker.setCompartmentStatus(compartmentId, CompartmentStatus.AVAILABLE);
            displayLockerStatus(locker);
            
            // Demo 5: Expired tokens (simulate by waiting would be too slow, so we'll just show the method)
            System.out.println("\n=== Demo 5: Expired Token Handling ===");
            System.out.println("In a real scenario, tokens expire after 7 days.");
            System.out.println("Staff can call openExpiredCompartments() to handle expired packages.");
            locker.openExpiredCompartments();
            
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n=== Demo Complete ===");
    }
    
    /**
     * Initializes a list of compartments for the demo locker.
     */
    private static List<Compartment> initializeCompartments() {
        List<Compartment> compartments = new ArrayList<>();
        
        // Create 3 small compartments
        for (int i = 0; i < 3; i++) {
            compartments.add(new Compartment(Size.SMALL));
        }
        
        // Create 2 medium compartments
        for (int i = 0; i < 2; i++) {
            compartments.add(new Compartment(Size.MEDIUM));
        }
        
        // Create 1 large compartment
        compartments.add(new Compartment(Size.LARGE));
        
        return compartments;
    }
    
    /**
     * Displays the current status of the locker.
     */
    private static void displayLockerStatus(LockerService locker) {
        System.out.println("\n--- Locker Status ---");
        System.out.println("Active tokens: " + locker.getActiveTokenCount());
        
        System.out.println("Available compartments by size:");
        for (Size size : Size.values()) {
            int count = locker.getAvailableCompartmentCount().get(size);
            System.out.println("  " + size + ": " + count);
        }
        
        System.out.println("\nAll compartments:");
        for (Compartment compartment : locker.getCompartmentStatus()) {
            System.out.println("  " + compartment);
        }
        System.out.println("---------------------");
    }
}
