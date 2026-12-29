package com.bush.skygate.booking.exception;

import com.bush.skygate.common.error.ResourceNotFoundException;

import java.util.UUID;

/**
 * Thrown when no booking exists for the given public id or reference.
 */
public class BookingNotFoundException extends ResourceNotFoundException {
    public BookingNotFoundException(UUID publicId) {
        super("Booking with public id= %s not found".formatted(publicId));
    }
}
