package com.bush.skygate.passenger;

import static com.bush.skygate.booking.BookingFixtures.createNewBooking;
import static com.bush.skygate.flight.FlightFixtures.createNewFlight;
import static com.bush.skygate.person.fixtures.PersonFixtures.createNewPerson;
import static org.assertj.core.api.Assertions.assertThat;

import com.bush.skygate.booking.Booking;
import com.bush.skygate.flight.Flight;
import com.bush.skygate.passenger.dto.PassengerCreateResponse;
import com.bush.skygate.passenger.dto.PassengerDetailResponse;
import com.bush.skygate.person.Person;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static com.bush.skygate.passenger.PassengerFixtures.*;


/**
 * Unit tests of the generated {@link PassengerMapper} implementation, run without Spring.
 */
public class PassengerMapperTest {

    private final PassengerMapper mapper = new PassengerMapperImpl();

    @Test
    void toDetailResponse_returnPassengerDetailResponse(){
        Passenger passenger = createSavedPassenger();
        PassengerDetailResponse expected = createPassengerDetailResponse();

        PassengerDetailResponse result = mapper.toDetailResponse(passenger);
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void toResponse_returnPassengerCreateResponse(){
        Passenger passenger = createSavedPassenger();
        ReflectionTestUtils.setField(passenger.getFlight(), "publicId", FLIGHT_ID);
        ReflectionTestUtils.setField(passenger.getBooking(), "publicId", BOOKING_ID);

        PassengerCreateResponse expected = createPassengerCreateResponse();
        PassengerCreateResponse result = mapper.toResponse(passenger);
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void toEntity_returnPassenger(){
        Flight flight = createNewFlight();
        Person person = createNewPerson();
        Booking booking = createNewBooking();
        Passenger expected = createPassenger();

        Passenger result = mapper.toEntity(flight, person, booking, null, TICKET_NUMBER, PASSENGER_TYPE_ADULT, CABIN_CLASS_ECONOMY);

        assertThat(result.getFlight()).isSameAs(flight);
        assertThat(result.getPerson()).isSameAs(person);
        assertThat(result.getBooking()).isSameAs(booking);
        assertThat(result.getTicketNumber()).isEqualTo(TICKET_NUMBER);
        assertThat(result.getPassengerType()).isEqualTo(PASSENGER_TYPE_ADULT);
        assertThat(result.getCabinClass()).isEqualTo(CABIN_CLASS_ECONOMY);
        assertThat(result.getAccompanyingPassenger()).isNull();
    }

}
