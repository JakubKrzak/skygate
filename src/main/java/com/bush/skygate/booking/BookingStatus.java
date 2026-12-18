package com.bush.skygate.booking;

/**
 * Lifecycle state of a booking. Passengers can only be added to a {@code CONFIRMED} booking.
 */
public enum BookingStatus {
    CONFIRMED,
    CANCELLED
}
