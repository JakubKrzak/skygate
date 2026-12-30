package com.bush.skygate.passenger.exception;

import com.bush.skygate.common.error.ResourceNotFoundException;

import java.util.UUID;

/**
 * Thrown when no passenger has the given public id.
 */
public class PassengerNotFoundException extends ResourceNotFoundException {
    public PassengerNotFoundException(UUID publicId) {
        super("Passenger with public id = %s not found".formatted(publicId));
    }
}
