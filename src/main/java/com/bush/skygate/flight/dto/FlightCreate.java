package com.bush.skygate.flight.dto;

import com.bush.skygate.flight.FlightStatus;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.time.LocalDate;


/**
 * Request to create a flight. Codes are case-insensitive and stored in upper case.
 *
 * @param flightNumber           carrier code and number, e.g. LO123
 * @param origin                 3-letter IATA code of the departure airport
 * @param destination            3-letter IATA code of the arrival airport, must differ from origin
 * @param boardingAt             when boarding opens, optional
 * @param gateClosesAt           when the gate closes, optional, must be after {@code boardingAt}
 * @param scheduledDepartureDate planned departure date
 * @param estimatedDepartureAt   estimated departure time
 * @param capacity               number of seats, at least 1
 * @param gate                   gate, a letter followed by 1 to 3 digits, optional
 */
public record FlightCreate(
        @NotBlank(message = "flight number is required")
        @Pattern(regexp = "(?i)[A-Z0-9]{2}\\d{1,4}", message = "flight number must be 2 letters or digits followed by 1 to 4 digits, e.g. LO123")
        String flightNumber,

        @NotBlank(message = "origin is required")
        @Pattern(regexp = "(?i)[A-Z]{3}", message = "origin must be a 3-letter IATA code, e.g. WAW")
        String origin,

        @NotBlank(message = "destination is required")
        @Pattern(regexp = "(?i)[A-Z]{3}", message = "destination must be a 3-letter IATA code, e.g. WAW")
        String destination,

        @FutureOrPresent(message = "boarding time must not be in the past")
        Instant boardingAt,

        @FutureOrPresent(message = "gate closing time must not be in the past")
        Instant gateClosesAt,

        @NotNull(message = "scheduled departure date is required")
        @FutureOrPresent(message = "scheduled departure date must not be in the past")
        LocalDate scheduledDepartureDate,

        @NotNull(message = "estimated departure time is required")
        @FutureOrPresent(message = "estimated departure time must not be in the past")
        Instant estimatedDepartureAt,

        @NotNull(message = "capacity is required")
        @Min(value = 1, message = "capacity must be at least 1")
        Short capacity,

        @Pattern(regexp = "(?i)[A-Z]\\d{1,3}", message = "gate must be a letter followed by 1 to 3 digits")
        String gate
) {
    /**
     * Bean Validation check: origin and destination must differ. Skipped when either is missing,
     * because the field constraints already report that.
     */
    @AssertTrue(message = "Origin and destination must differ")
    public boolean isOriginNotDestination(){
            if (origin == null || destination == null){
                    return true;
            }
            return !origin.equalsIgnoreCase(destination);
    }

    /**
     * Bean Validation check: the gate must close after boarding starts. Skipped when either time is missing.
     */
    @AssertTrue(message = "gate_closes_at must be > boarding_at")
    public boolean isGateClosesAfterBoardingAt(){
            if(gateClosesAt == null || boardingAt == null){
                    return true;
            }
        return gateClosesAt.isAfter(boardingAt);
    }
}
