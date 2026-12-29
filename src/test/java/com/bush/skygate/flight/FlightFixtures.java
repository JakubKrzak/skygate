package com.bush.skygate.flight;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class FlightFixtures {
    public static final UUID PUBLIC_ID = UUID.fromString("3f2b8c1e-5a4d-4e7b-9c6a-1d2e3f4a5b6c");
    public static final UUID PUBLIC_ID_INCORRECT = UUID.fromString("1ab5213e-da0d-47ea-8b1b-db5538c1a1a7");
    public static final String FLIGHT_NUMBER = "LO123";
    public static final Instant ESTIMATED_DEPARTURE_DATE = Instant.parse("2026-12-10T09:00:00Z");
    public static final LocalDate SCHEDULED_DEPARTURE_DATE = LocalDate.of(2026, 12, 10);
    public static final String GATE_NUMBER = "A12";
    public static final String ORIGIN = "WAW";
    public static final String DESTINATION = "JFK";
    public static final short CAPACITY = 180;
    public static final Long ID = 1L;
    public static final Instant CREATED_AT = Instant.parse("2026-12-01T12:00:00Z");

    private FlightFixtures() {
    }

    /**
     * Builds a flight that has not been persisted yet: {@code id} and the timestamps are {@code null},
     * while {@code publicId} is random. Boarding and gate closing times are not set.
     * Use it in repository tests.
     */
    public static Flight createNewFlight() {
        return new Flight(
                FLIGHT_NUMBER,
                ORIGIN,
                DESTINATION,
                CAPACITY,
                SCHEDULED_DEPARTURE_DATE,
                ESTIMATED_DEPARTURE_DATE,
                GATE_NUMBER,
                null,
                null
        );
    }

    /**
     * Builds a flight that looks as if it had been loaded from the database, with fixed
     * {@link #ID}, {@link #PUBLIC_ID} and {@link #CREATED_AT}. Nothing is actually persisted,
     * so use it in unit tests with mocked repositories.
     */
    public static Flight createSavedFlight() {
        Flight flight = createNewFlight();
        ReflectionTestUtils.setField(flight, "id", ID);
        ReflectionTestUtils.setField(flight, "publicId", PUBLIC_ID);
        ReflectionTestUtils.setField(flight, "createdAt", CREATED_AT);
        ReflectionTestUtils.setField(flight, "updatedAt", CREATED_AT);
        return flight;
    }


}
