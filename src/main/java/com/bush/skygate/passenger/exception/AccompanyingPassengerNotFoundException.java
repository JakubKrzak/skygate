package com.bush.skygate.passenger.exception;

import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;

import java.util.UUID;

/**
 * Thrown when an accompanying passenger (an infant or a child travelling
 * under the care of an adult passenger) cannot be found by its public identifier.
 *
 * <p>Mapped to {@link ErrorCode#ACCOMPANYING_PASSENGER_NOT_FOUND} and translated
 * into an HTTP error response by the global exception handler.
 */
public class AccompanyingPassengerNotFoundException extends BusinessRuleException {
    /**
     * Creates the exception for a missing accompanying passenger.
     *
     * @param publicId the public identifier that was looked up and not found
     */
    public AccompanyingPassengerNotFoundException(UUID publicId) {
        super(ErrorCode.ACCOMPANYING_PASSENGER_NOT_FOUND,"AccompanyingPassenger with public_id=%s not found".formatted(publicId));
    }
}
