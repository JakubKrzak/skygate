package com.bush.skygate.flight.exception;

import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;

import java.util.UUID;

/**
 * Thrown when an operation requires a {@code SCHEDULED} flight, e.g. adding a passenger.
 */
public class FlightNotScheduledException extends BusinessRuleException {
    public FlightNotScheduledException(UUID publicId) {
        super(ErrorCode.FLIGHT_NOT_SCHEDULED, "Flight with public id= %s is not scheduled".formatted(publicId));
    }
}
