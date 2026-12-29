package com.bush.skygate.common.error;

import com.bush.skygate.passenger.exception.AccompanyingPassengerNotFoundException;
import org.springframework.http.HttpStatus;

/**
 * Machine-readable error codes returned to API clients, each mapped to an HTTP status.
 */
public enum ErrorCode {
    FLIGHT_NOT_SCHEDULED(HttpStatus.CONFLICT),
    FLIGHT_NOT_FOUND(HttpStatus.NOT_FOUND),
    FLIGHT_EXISTS(HttpStatus.CONFLICT),

    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND),
    BOOKING_ALREADY_CANCELLED(HttpStatus.CONFLICT),
    BOOKING_CANCELLED(HttpStatus.CONFLICT),

    VALIDATION_FAILED(HttpStatus.BAD_REQUEST),

    PERSON_ALREADY_EXISTS(HttpStatus.CONFLICT),
    INVALID_DOCUMENT_NUMBER(HttpStatus.BAD_REQUEST),
    PERSON_NOT_FOUND(HttpStatus.NOT_FOUND),

    INFANT_REQUIRES_ADULT(HttpStatus.UNPROCESSABLE_CONTENT),
    PASSENGER_AGE_MISMATCH(HttpStatus.UNPROCESSABLE_CONTENT),
    ACCOMPANYING_PASSENGER_NOT_FOUND(HttpStatus.NOT_FOUND),
    ACCOMPANYING_PASSENGER_FLIGHT_MISMATCH(HttpStatus.UNPROCESSABLE_CONTENT);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
