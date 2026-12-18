package com.bush.skygate.booking.exception;

import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;

import java.util.UUID;

/**
 * Thrown when an operation requires a confirmed booking but the booking is cancelled.
 */
public class BookingCancelledException extends BusinessRuleException {
    public BookingCancelledException(UUID publicId) {
        super(ErrorCode.BOOKING_CANCELLED, "Booking with public id=%s is canceled".formatted(publicId));
    }
}
