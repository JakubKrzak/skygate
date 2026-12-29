package com.bush.skygate.passenger.exception;

import com.bush.skygate.common.error.ResourceNotFoundException;

import java.util.UUID;

/**
 * Thrown when the accompanying passenger (the adult taking care of an infant)
 * cannot be found by their public identifier.
 *
 * <p>Handled as {@code 404 Not Found} like every {@link ResourceNotFoundException}.
 */
public class AccompanyingPassengerNotFoundException extends ResourceNotFoundException {

    /**
     * Creates the exception for a missing accompanying passenger.
     *
     * @param publicId the public identifier that was looked up and not found
     */
    public AccompanyingPassengerNotFoundException(UUID publicId) {
        super("AccompanyingPassenger with public_id=%s not found".formatted(publicId));
    }
}
