package com.bush.skygate.flight;

/**
 * Lifecycle state of a flight, from open for booking to finished or cancelled.
 */
public enum FlightStatus {
    SCHEDULED,
    BOARDING,
    CLOSED,
    DEPARTED,
    CANCELLED
}
