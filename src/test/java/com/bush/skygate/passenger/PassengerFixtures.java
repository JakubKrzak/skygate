package com.bush.skygate.passenger;

import com.bush.skygate.booking.BookingFixtures;
import com.bush.skygate.booking.BookingStatus;
import com.bush.skygate.booking.dto.BookingSummaryResponse;
import com.bush.skygate.flight.FlightFixtures;
import com.bush.skygate.flight.dto.FlightSummaryResponse;
import com.bush.skygate.passenger.dto.PassengerCreateRequest;
import com.bush.skygate.passenger.dto.PassengerCreateResponse;
import com.bush.skygate.passenger.dto.PassengerDetailResponse;
import com.bush.skygate.person.dto.PersonSummaryResponse;
import com.bush.skygate.person.fixtures.PersonFixtures;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.UUID;

/**
 * Test data for passenger tests. Every factory method returns a new object.
 */
public final class PassengerFixtures {

    private PassengerFixtures() {
    }

    public static final String TICKET_NUMBER = "0801234567890";
    public static final CabinClass CABIN_CLASS_ECONOMY = CabinClass.ECONOMY;
    public static final PassengerType PASSENGER_TYPE_ADULT = PassengerType.ADT;

    public static final UUID FLIGHT_ID = UUID.fromString("7c1e4a90-2b6d-4f3a-8e15-9a0b1c2d3e4f");
    public static final UUID OTHER_FLIGHT_ID = UUID.fromString("9d3b7f15-4a82-4c6e-91d0-3f8a5b2c7e64");
    public static final UUID BOOKING_ID = UUID.fromString("b4d8f2a6-1c3e-4b5a-9f70-6e2d8c4a0b19");

    public static final UUID PASSENGER_PUBLIC_ID = UUID.fromString("e5a9c3d7-8f21-4c6b-b0a4-2d7e9f1a5c83");

    public static final String INFANT_TICKET_NUMBER = "0801234567891"; // ticket_number is unique, so it differs from TICKET_NUMBER
    public static final PassengerType PASSENGER_TYPE_INFANT = PassengerType.INF;
    public static final UUID ACCOMPANYING_PASSENGER_ID = UUID.fromString("3f8b2c6d-9a14-4e7b-a5c0-1d6e8f2b4a97");
    public static final UUID INFANT_PASSENGER_ID = UUID.fromString("6a2d9e4b-7c13-4f85-b1e0-5d8a3c7f9b24");
    public static final Instant CREATED_AT = Instant.parse("2026-01-15T10:00:00Z");


    /**
     * Adult passenger; the person is 31 on the departure date.
     */
    public static Passenger createPassenger() {
        return new Passenger(
                FlightFixtures.createNewFlight(),
                PersonFixtures.createSavedPerson(),
                BookingFixtures.createNewBooking(),
                TICKET_NUMBER,
                PASSENGER_TYPE_ADULT,
                null, // adults have no accompanying passenger
                CABIN_CLASS_ECONOMY);
    }

    /**
     * Adult passenger as loaded from the database, with a saved flight, person and booking.
     * Its public id is {@link #PASSENGER_PUBLIC_ID}.
     */
    public static Passenger createSavedPassenger() {
        Passenger passenger = new Passenger(
                FlightFixtures.createSavedFlight(),
                PersonFixtures.createSavedPerson(),
                BookingFixtures.createSavedBooking(),
                TICKET_NUMBER,
                PASSENGER_TYPE_ADULT,
                null, // adults have no accompanying passenger
                CABIN_CLASS_ECONOMY);
        return asSaved(passenger, 12L, PASSENGER_PUBLIC_ID);
    }

    /**
     * Infant traveling with the given adult. The constructor rejects a null or non-adult guardian.
     */
    public static Passenger createInfantPassenger(Passenger adult) {
        return new Passenger(
                FlightFixtures.createNewFlight(),
                PersonFixtures.createSavedInfantPerson(),
                BookingFixtures.createNewBooking(),
                INFANT_TICKET_NUMBER,
                PASSENGER_TYPE_INFANT,
                adult,
                CABIN_CLASS_ECONOMY);
    }

    /**
     * Infant with a default adult guardian from {@link #createPassenger()}.
     */
    public static Passenger createInfantPassenger() {
        return createInfantPassenger(createPassenger());
    }

    /**
     * Adult guardian as loaded from the database; its public id is {@link #ACCOMPANYING_PASSENGER_ID}.
     */
    public static Passenger createSavedAccompanyingPassenger() {
        return asSaved(createPassenger(), 10L, ACCOMPANYING_PASSENGER_ID);
    }

    /**
     * Infant as loaded from the database, linked to {@link #createSavedAccompanyingPassenger()}.
     */
    public static Passenger createSavedInfantPassenger() {
        return asSaved(createInfantPassenger(createSavedAccompanyingPassenger()), 11L, INFANT_PASSENGER_ID);
    }

    /**
     * Simulates a row read from the database: id, public id and timestamps are set via reflection.
     */
    private static Passenger asSaved(Passenger passenger, Long id, UUID publicId) {
        ReflectionTestUtils.setField(passenger, "id", id);
        ReflectionTestUtils.setField(passenger, "publicId", publicId);
        ReflectionTestUtils.setField(passenger, "createdAt", CREATED_AT);
        ReflectionTestUtils.setField(passenger, "updatedAt", CREATED_AT);
        return passenger;
    }

    /**
     * Valid request registering an infant; the adult is referenced by {@link #ACCOMPANYING_PASSENGER_ID}.
     */
    public static PassengerCreateRequest createInfantPassengerCreateRequest() {
        return new PassengerCreateRequest(
                FLIGHT_ID,
                PersonFixtures.INFANT_PUBLIC_ID,
                BOOKING_ID,
                ACCOMPANYING_PASSENGER_ID,
                INFANT_TICKET_NUMBER,
                PASSENGER_TYPE_INFANT,
                CABIN_CLASS_ECONOMY);
    }

    /**
     * Response matching {@link #createInfantPassengerCreateRequest()}.
     */
    public static PassengerCreateResponse createInfantPassengerCreateResponse() {
        return new PassengerCreateResponse(
                INFANT_PASSENGER_ID,
                FLIGHT_ID,
                PersonFixtures.INFANT_PUBLIC_ID,
                BOOKING_ID,
                ACCOMPANYING_PASSENGER_ID,
                INFANT_TICKET_NUMBER,
                PassengerStatus.BOOKED,
                PASSENGER_TYPE_INFANT,
                CABIN_CLASS_ECONOMY);
    }

    /**
     * Valid request registering the adult from {@link PersonFixtures}.
     */
    public static PassengerCreateRequest createPassengerCreateRequest() {
        return new PassengerCreateRequest(
                FLIGHT_ID,
                PersonFixtures.PUBLIC_ID,
                BOOKING_ID,
                null, // no accompanying passenger for an adult
                TICKET_NUMBER,
                PASSENGER_TYPE_ADULT,
                CABIN_CLASS_ECONOMY);
    }

    /**
     * Response matching {@link #createPassengerCreateRequest()}.
     */
    public static PassengerCreateResponse createPassengerCreateResponse() {
        return new PassengerCreateResponse(
                PASSENGER_PUBLIC_ID,
                FLIGHT_ID,
                PersonFixtures.PUBLIC_ID,
                BOOKING_ID,
                null, // no accompanying passenger
                TICKET_NUMBER,
                PassengerStatus.BOOKED,
                PASSENGER_TYPE_ADULT,
                CABIN_CLASS_ECONOMY);
    }

    /**
     * Detail response of a saved adult passenger, built from the person, flight and booking fixtures.
     */
    public static PassengerDetailResponse createPassengerDetailResponse() {
        return new PassengerDetailResponse(
                PASSENGER_PUBLIC_ID,
                TICKET_NUMBER,
                PassengerStatus.BOOKED,
                PASSENGER_TYPE_ADULT,
                CABIN_CLASS_ECONOMY,
                new PersonSummaryResponse(
                        PersonFixtures.PUBLIC_ID,
                        "Jan",
                        "Kowalski"),
                new FlightSummaryResponse(
                        FlightFixtures.PUBLIC_ID,
                        FlightFixtures.FLIGHT_NUMBER,
                        FlightFixtures.ORIGIN,
                        FlightFixtures.DESTINATION,
                        FlightFixtures.SCHEDULED_DEPARTURE_DATE),
                new BookingSummaryResponse(
                        BookingFixtures.PUBLIC_ID,
                        BookingFixtures.BOOKING_REFERENCE,
                        BookingStatus.CONFIRMED));
    }


}
