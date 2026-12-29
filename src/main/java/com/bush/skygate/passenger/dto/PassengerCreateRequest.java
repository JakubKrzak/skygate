package com.bush.skygate.passenger.dto;

import com.bush.skygate.flight.Flight;
import com.bush.skygate.passenger.CabinClass;
import com.bush.skygate.passenger.PassengerStatus;
import com.bush.skygate.passenger.PassengerType;
import jakarta.validation.constraints.*;

import java.util.UUID;

/**
 * Request to register a passenger.
 *
 * @param flightId                public id of the flight
 * @param personId                public id of the person
 * @param bookingId               public id of the booking
 * @param ticketNumber            13-digit ticket number
 * @param accompanyingPassengerId public id of the adult; required only for infants
 */
public record PassengerCreateRequest(
        @NotNull
        UUID flightId,

        @NotNull
        UUID personId,

        @NotNull
        UUID bookingId,

        UUID accompanyingPassengerId,

        @NotEmpty
        @Pattern(regexp = "\\d{13}")
        String ticketNumber,

        @NotNull
        PassengerType passengerType,

        @NotNull
        CabinClass cabinClass
) {
}
