package com.bush.skygate.booking;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.UUID;

public final class BookingFixtures {
    public static final Long ID = 1L;
    public static final UUID PUBLIC_ID = UUID.fromString("7c9e6679-7425-40de-944b-e07fc1f90ae7");
    public static final Instant CREATED_AT = Instant.parse("2026-12-01T12:00:00Z");
    public static final String CHANNEL = "mobile_app";
    public static final String CONTACT_NAME = "Anna Jankowska";
    public static final String EMAIL = "anna@gmail.com";
    public static final String CONTACT_PHONE = "+48927290773";
    public static final BookingLanguage BOOKING_LANGUAGE = BookingLanguage.pl;
    public static final String BOOKING_REFERENCE = "GG2XKW";

    private BookingFixtures(){}

    /**
     * Builds a booking that has not been persisted yet: {@code id} and the timestamps are {@code null},
     * while {@code publicId} is random. Use it in repository tests.
     */
    public static Booking createNewBooking(){
        return new Booking(
                CHANNEL,
                CONTACT_NAME,
                EMAIL,
                CONTACT_PHONE,
                BOOKING_LANGUAGE,
                BOOKING_REFERENCE
        );
    }

    /**
     * Builds a booking that looks as if it had been loaded from the database, with fixed
     * {@link #ID}, {@link #PUBLIC_ID} and {@link #CREATED_AT}. Nothing is actually persisted,
     * so use it in unit tests with mocked repositories.
     */
    public static Booking createSavedBooking(){
        Booking booking = createNewBooking();
        ReflectionTestUtils.setField(booking, "id", ID);
        ReflectionTestUtils.setField(booking, "publicId", PUBLIC_ID);
        ReflectionTestUtils.setField(booking, "createdAt", CREATED_AT);
        ReflectionTestUtils.setField(booking, "updatedAt", CREATED_AT);
        return booking;
    }

}
