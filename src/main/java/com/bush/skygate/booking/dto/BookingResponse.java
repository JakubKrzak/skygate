package com.bush.skygate.booking.dto;

import com.bush.skygate.booking.BookingLanguage;
import com.bush.skygate.booking.BookingStatus;

import java.util.UUID;

/**
 * Booking as returned by the API. The database id is never exposed.
 *
 * @param publicId         externally visible identifier
 * @param bookingReference short reference shown to the customer
 * @param channel          sales channel, may be {@code null}
 * @param email            contact e-mail address
 */
public record BookingResponse(
        UUID publicId,
        String bookingReference,
        BookingStatus status,
        String channel,
        String email,
        String contactName,
        String contactPhone,
        BookingLanguage language
) {
}
