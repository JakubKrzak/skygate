package com.bush.skygate.passenger.dto;

import com.bush.skygate.passenger.*;

import java.util.UUID;

/**
 * Created passenger as returned by the API. Related entities are referenced by their public ids.
 *
 * @param publicId              externally visible identifier
 * @param accompanyingPassenger public id of the adult travelling with an infant, or {@code null}
 */
public record PassengerCreateResponse(
        UUID publicId,
        UUID flightId,
        UUID personId,
        UUID bookingId,
        UUID accompanyingPassenger,
        String ticketNumber,
        PassengerStatus status,
        PassengerType passengerType,
        CabinClass cabinClass
) {
}
