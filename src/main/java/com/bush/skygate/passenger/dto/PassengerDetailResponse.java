package com.bush.skygate.passenger.dto;

import com.bush.skygate.booking.dto.BookingSummaryResponse;
import com.bush.skygate.flight.dto.FlightSummaryResponse;
import com.bush.skygate.passenger.CabinClass;
import com.bush.skygate.passenger.PassengerStatus;
import com.bush.skygate.passenger.PassengerType;
import com.bush.skygate.person.dto.PersonSummaryResponse;

import java.util.UUID;

/**
 * Details of a single passenger, with short descriptions of the related resources.
 *
 * @param publicId      public id of the passenger
 * @param ticketNumber  13-digit ticket number, unique across all passengers
 * @param status        lifecycle state of the passenger on the flight
 * @param passengerType age category of the passenger
 * @param cabinClass    cabin class the passenger travels in
 * @param person        the person travelling
 * @param flight        the flight the passenger travels on
 * @param booking       the booking the passenger belongs to
 */
public record PassengerDetailResponse(
        UUID publicId,
        String ticketNumber,
        PassengerStatus status,
        PassengerType passengerType,
        CabinClass cabinClass,
        PersonSummaryResponse person,
        FlightSummaryResponse flight,
        BookingSummaryResponse booking
) {}
