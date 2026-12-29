package com.bush.skygate.passenger.exception;

import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;
import com.bush.skygate.passenger.PassengerType;

import java.util.UUID;

/**
 * Thrown when a person's age does not match the requested passenger type.
 */
public class PassengerAgeMismatchException extends BusinessRuleException {
    public PassengerAgeMismatchException(UUID publicId, PassengerType type) {
        super(ErrorCode.PASSENGER_AGE_MISMATCH, "Age of person with public id = %s does not match passenger type %s".formatted(publicId, type) );
    }
}
