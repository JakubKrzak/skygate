package com.bush.skygate.passenger;

import com.bush.skygate.booking.Booking;
import com.bush.skygate.booking.BookingFixtures;
import com.bush.skygate.booking.BookingService;
import com.bush.skygate.flight.Flight;
import com.bush.skygate.flight.FlightFixtures;
import com.bush.skygate.flight.FlightService;
import com.bush.skygate.passenger.dto.PassengerCreateRequest;
import com.bush.skygate.passenger.dto.PassengerCreateResponse;
import com.bush.skygate.passenger.dto.PassengerDetailResponse;
import com.bush.skygate.passenger.exception.AccompanyingPassengerFlightMismatchException;
import com.bush.skygate.passenger.exception.AccompanyingPassengerNotFoundException;
import com.bush.skygate.passenger.exception.PassengerAgeMismatchException;
import com.bush.skygate.passenger.exception.PassengerNotFoundException;
import com.bush.skygate.person.Person;
import com.bush.skygate.person.PersonService;
import com.bush.skygate.person.fixtures.PersonFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static com.bush.skygate.passenger.PassengerFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PassengerServiceTest {

    @Mock
    PassengerRepository passengerRepository;
    @Mock
    PassengerMapper passengerMapper;

    @Mock
    FlightService flightService;
    @Mock
    BookingService bookingService;
    @Mock
    PersonService personService;

    @InjectMocks
    PassengerService passengerService;

    @ParameterizedTest
    @CsvSource({"INF, 0, true", "INF, 1, true", "INF, 2, false", "CHD, 1, false", "CHD, 2, true", "CHD, 11, true", "CHD, 12, false", "ADT, 11, false", "ADT, 12, true"})
    void matchesAge_respectsBounds(PassengerType type, int age, boolean expected) {
        assertThat(type.matchesAge(age)).isEqualTo(expected);
    }

    @Test
    void createPassenger_returnPassengerCreateResponse_whenRequestIsValid() {
        Passenger passenger = createPassenger();
        Flight flight = FlightFixtures.createNewFlight();
        Booking booking = BookingFixtures.createNewBooking();
        Person person = PersonFixtures.createSavedPerson();
        PassengerCreateRequest request = createPassengerCreateRequest();
        PassengerCreateResponse response = createPassengerCreateResponse();

        when(flightService.getScheduledFlight(request.flightId())).thenReturn(flight);
        when(bookingService.getBookingConfirmedOrThrow(request.bookingId())).thenReturn(booking);
        when(personService.getPersonOrThrow(request.personId())).thenReturn(person);
        when(passengerMapper.toEntity(flight, person, booking, null, request.ticketNumber(), request.passengerType(), request.cabinClass())).thenReturn(passenger);
        when(passengerRepository.saveAndFlush(passenger)).thenReturn(passenger);
        when(passengerMapper.toResponse(passenger)).thenReturn(response);

        PassengerCreateResponse result = passengerService.createPassenger(request);
        assertThat(result).isSameAs(response);

    }

    @ParameterizedTest
    @CsvSource({"INF, 2", "CHD, 1", "CHD, 12", "ADT, 11"})
    void createPassenger_throws_whenAgeDoesNotMatchType(PassengerType type, int age) {
        Flight flight = FlightFixtures.createNewFlight();
        Person person = PersonFixtures.createSavedPerson();

        ReflectionTestUtils.setField(person, "dateOfBirth", flight.getScheduledDepartureDate().minusYears(age));
        PassengerCreateRequest request = new PassengerCreateRequest(FLIGHT_ID, PersonFixtures.PUBLIC_ID, BOOKING_ID, null, TICKET_NUMBER, type, CABIN_CLASS_ECONOMY);

        when(flightService.getScheduledFlight(FLIGHT_ID)).thenReturn(flight);
        when(bookingService.getBookingConfirmedOrThrow(BOOKING_ID)).thenReturn(BookingFixtures.createNewBooking());
        when(personService.getPersonOrThrow(PersonFixtures.PUBLIC_ID)).thenReturn(person);

        assertThatThrownBy(() -> passengerService.createPassenger(request)).isInstanceOf(PassengerAgeMismatchException.class);

        verifyNoInteractions(passengerMapper, passengerRepository);
    }

    @Test
    void createPassenger_whenAccompanyingPassengerExists_linksItToPassenger() {
        PassengerCreateRequest request = createInfantPassengerCreateRequest();
        Person infantPerson = PersonFixtures.createSavedInfantPerson();
        Passenger accompanyingPassenger = createSavedAccompanyingPassenger();
        Passenger infantPassenger = createInfantPassenger(accompanyingPassenger);
        Passenger savedInfantPassenger = createSavedInfantPassenger();
        Flight flight = accompanyingPassenger.getFlight();
        Booking booking = BookingFixtures.createNewBooking();
        PassengerCreateResponse response = createInfantPassengerCreateResponse();

        when(flightService.getScheduledFlight(request.flightId())).thenReturn(flight);
        when(bookingService.getBookingConfirmedOrThrow(request.bookingId())).thenReturn(booking);
        when(personService.getPersonOrThrow(request.personId())).thenReturn(infantPerson);
        when(passengerRepository.findByPublicId(request.accompanyingPassengerId())).thenReturn(Optional.of(accompanyingPassenger));
        when(passengerMapper.toEntity(flight, infantPerson, booking, accompanyingPassenger, request.ticketNumber(), request.passengerType(), request.cabinClass())).thenReturn(infantPassenger);
        when(passengerRepository.saveAndFlush(infantPassenger)).thenReturn(savedInfantPassenger);
        when(passengerMapper.toResponse(savedInfantPassenger)).thenReturn(response);

        PassengerCreateResponse result = passengerService.createPassenger(request);
        assertThat(result).isSameAs(response);
        verify(passengerRepository).saveAndFlush(infantPassenger);
    }

    @Test
    void createPassenger_throwAccompanyingPassengerNotFoundException_whenAccompanyingPassengerNotFound() {
        PassengerCreateRequest request = createInfantPassengerCreateRequest();
        Person infantPerson = PersonFixtures.createSavedInfantPerson();
        Flight flight = FlightFixtures.createNewFlight();
        Booking booking = BookingFixtures.createNewBooking();


        when(flightService.getScheduledFlight(request.flightId())).thenReturn(flight);
        when(bookingService.getBookingConfirmedOrThrow(request.bookingId())).thenReturn(booking);
        when(personService.getPersonOrThrow(request.personId())).thenReturn(infantPerson);

        when(passengerRepository.findByPublicId(request.accompanyingPassengerId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passengerService.createPassenger(request)).isInstanceOf(AccompanyingPassengerNotFoundException.class);

        verify(passengerRepository, never()).saveAndFlush(any());

    }

    @Test
    void createPassenger_throwsAccompanyingPassengerFlightMismatchException_whenAccompanyingPassengerIsFromDifferentFlight() {
        PassengerCreateRequest request = createInfantPassengerCreateRequest();
        Person infantPerson = PersonFixtures.createSavedInfantPerson();
        Flight flight = FlightFixtures.createNewFlight();
        ReflectionTestUtils.setField(flight, "publicId", OTHER_FLIGHT_ID);
        Booking booking = BookingFixtures.createNewBooking();
        Passenger accompanyingPassenger = createSavedAccompanyingPassenger();


        when(flightService.getScheduledFlight(request.flightId())).thenReturn(flight);
        when(bookingService.getBookingConfirmedOrThrow(request.bookingId())).thenReturn(booking);
        when(personService.getPersonOrThrow(request.personId())).thenReturn(infantPerson);
        when(passengerRepository.findByPublicId(request.accompanyingPassengerId())).thenReturn(Optional.of(accompanyingPassenger));
        assertThatThrownBy(() -> passengerService.createPassenger(request)).isInstanceOf(AccompanyingPassengerFlightMismatchException.class);
        verify(passengerRepository, never()).saveAndFlush(any());
    }

    @Test
    void getPassengerDetailByPublicId_returnPassengerDetailResponse_whenPassengerExists(){
        Passenger passenger = createPassenger();
        PassengerDetailResponse expected = createPassengerDetailResponse();

        when(passengerRepository.findDetailByPublicId(PASSENGER_PUBLIC_ID)).thenReturn(Optional.of(passenger));
        when(passengerMapper.toDetailResponse(passenger)).thenReturn(expected);

        PassengerDetailResponse result = passengerService.getPassengerDetailByPublicId(PASSENGER_PUBLIC_ID);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void getPassengerDetailByPublicId_thrownPassengerNotFoundException_whenPassengerNotExists(){
        when(passengerRepository.findDetailByPublicId(PASSENGER_PUBLIC_ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> passengerService.getPassengerDetailByPublicId(PASSENGER_PUBLIC_ID))
                .isInstanceOf(PassengerNotFoundException.class);
    }

}
