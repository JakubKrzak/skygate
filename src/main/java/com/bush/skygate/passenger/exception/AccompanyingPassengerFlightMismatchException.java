package com.bush.skygate.passenger.exception;

import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;

import java.util.UUID;

public class AccompanyingPassengerFlightMismatchException extends BusinessRuleException {
    public AccompanyingPassengerFlightMismatchException(UUID accompanyingPassengerPublicId) {
        super(ErrorCode.ACCOMPANYING_PASSENGER_FLIGHT_MISMATCH, "Accompanying passenger flight mismatch");
    }
}
