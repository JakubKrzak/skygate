package com.bush.skygate.flight.dto;

import com.bush.skygate.flight.FlightStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Full flight details as returned by the API.
 *
 * @param publicId externally visible identifier
 * @param capacity number of seats
 * @param status   current state of the flight
 */
public record FlightResponse(
        UUID publicId,
        String flightNumber,
        String origin,
        String destination,
        Short capacity,
        LocalDate scheduledDepartureDate,
        Instant estimatedDepartureAt,
        String gate,
        FlightStatus status,
        Instant gateClosesAt,
        Instant boardingAt
){}