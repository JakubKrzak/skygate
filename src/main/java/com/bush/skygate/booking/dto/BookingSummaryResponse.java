package com.bush.skygate.booking.dto;

import com.bush.skygate.booking.BookingStatus;

import java.util.UUID;

/**
 * Short booking description nested in other responses. Carries no contact details.
 *
 * @param publicId         public id of the booking
 * @param bookingReference 6-character reference shown to the customer
 * @param status           current state of the booking
 */
public record BookingSummaryResponse(
        UUID publicId,
        String bookingReference,
        BookingStatus status
) {
}
