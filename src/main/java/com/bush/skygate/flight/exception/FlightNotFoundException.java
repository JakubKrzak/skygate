package com.bush.skygate.flight.exception;

import com.bush.skygate.common.error.ResourceNotFoundException;

import java.util.UUID;

/**
 * Thrown when no flight exists for the given public id.
 */
public class FlightNotFoundException extends ResourceNotFoundException {
    public FlightNotFoundException(UUID publicId) {
        super("Flight with public id= %s not found".formatted(publicId));
    }
}
