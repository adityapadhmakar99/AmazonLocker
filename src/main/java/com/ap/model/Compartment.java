package com.ap.model;

import java.util.UUID;

/**
 * Represents a physical compartment in the Amazon Locker system.
 * Each compartment has a unique ID, size, and status.
 */
public class Compartment {
    private final String id;
    private final Size size;
    private CompartmentStatus status;

    /**
     * Creates a new compartment with the specified size.
     * 
     * @param size The size of the compartment
     */
    public Compartment(Size size) {
        this.id = UUID.randomUUID().toString();
        this.size = size;
        this.status = CompartmentStatus.AVAILABLE;
    }

    /**
     * Gets the unique identifier of the compartment.
     * 
     * @return The compartment ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the size of the compartment.
     * 
     * @return The compartment size
     */
    public Size getSize() {
        return size;
    }

    /**
     * Gets the current status of the compartment.
     * 
     * @return The compartment status
     */
    public CompartmentStatus getStatus() {
        return status;
    }

    /**
     * Sets the status of the compartment.
     * 
     * @param status The new status
     */
    public void setStatus(CompartmentStatus status) {
        this.status = status;
    }

    /**
     * Checks if the compartment is available for use.
     * 
     * @return true if available, false otherwise
     */
    public boolean isAvailable() {
        return status == CompartmentStatus.AVAILABLE;
    }

    /**
     * Checks if the compartment is currently occupied.
     * 
     * @return true if occupied, false otherwise
     */
    public boolean isOccupied() {
        return status == CompartmentStatus.OCCUPIED;
    }

    /**
     * Marks the compartment as occupied.
     */
    public void markOccupied() {
        this.status = CompartmentStatus.OCCUPIED;
    }

    /**
     * Marks the compartment as available.
     */
    public void markAvailable() {
        this.status = CompartmentStatus.AVAILABLE;
    }

    /**
     * Marks the compartment as out of service (maintenance).
     */
    public void markOutOfService() {
        this.status = CompartmentStatus.OUT_OF_SERVICE;
    }

    /**
     * Marks the compartment as reserved.
     */
    public void markReserved() {
        this.status = CompartmentStatus.RESERVED;
    }

    /**
     * Simulates opening the compartment door.
     * In a real system, this would interface with hardware.
     */
    public void open() {
        System.out.println("Compartment " + id + " (Size: " + size + ") opened");
        // Hardware interface call would go here
    }

    @Override
    public String toString() {
        return "Compartment{" +
                "id='" + id + '\'' +
                ", size=" + size +
                ", status=" + status +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Compartment that = (Compartment) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
