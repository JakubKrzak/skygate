package com.bush.skygate.passenger;

import com.bush.skygate.booking.Booking;
import com.bush.skygate.booking.BookingService;
import com.bush.skygate.booking.exception.BookingCancelledException;
import com.bush.skygate.booking.exception.BookingNotFoundException;
import com.bush.skygate.flight.Flight;
import com.bush.skygate.flight.FlightService;
import com.bush.skygate.flight.exception.FlightNotFoundException;
import com.bush.skygate.flight.exception.FlightNotScheduledException;
import com.bush.skygate.passenger.dto.PassengerCreateRequest;
import com.bush.skygate.passenger.dto.PassengerCreateResponse;
import com.bush.skygate.passenger.exception.AccompanyingPassengerFlightMismatchException;
import com.bush.skygate.passenger.exception.AccompanyingPassengerNotFoundException;
import com.bush.skygate.passenger.exception.PassengerAgeMismatchException;
import com.bush.skygate.passenger.exception.PassengerAlreadyExistsException;
import com.bush.skygate.person.Person;
import com.bush.skygate.person.PersonService;
import com.bush.skygate.person.exception.PersonNotFoundException;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Period;
import java.util.Optional;
import java.util.UUID;

/**
 * Application logic for passengers: registering a person on a flight under a booking.
 */
@Transactional(readOnly = true)
@Service
public class PassengerService {
    private final PassengerRepository passengerRepository;
    private final FlightService flightService;
    private final BookingService bookingService;
    private final PersonService personService;
    private final PassengerMapper mapper;

    public PassengerService(PassengerRepository passengerRepository,
                            FlightService flightService,
                            BookingService bookingService,
                            PersonService personService,
                            PassengerMapper mapper) {
        this.passengerRepository = passengerRepository;
        this.flightService = flightService;
        this.bookingService = bookingService;
        this.personService = personService;
        this.mapper = mapper;
    }


    /**
     * Registers a passenger on a flight.
     * <p>
     * Validates the flight, booking and (for infants) the accompanying adult, then saves the passenger.
     * Nothing is saved when any check fails.
     *
     * @param request data identifying the flight, booking, person and ticket
     * @return the created passenger
     * @throws FlightNotFoundException     if the flight does not exist
     * @throws FlightNotScheduledException if the flight is not in {@code SCHEDULED} status
     * @throws BookingNotFoundException    if the booking does not exist
     * @throws BookingCancelledException   if the booking is not confirmed
     */
    @Transactional
    @Valid
    public PassengerCreateResponse createPassenger(PassengerCreateRequest request) {

        Flight flight = flightService.getScheduledFlight(request.flightId());
        Booking booking = bookingService.getBookingConfirmedOrThrow(request.bookingId());
        Person person = getPersonAndAssertAgeOrThrow(request.personId(), request.passengerType(), flight);

        Passenger accompanyingPassenger = resolveAccompanyingPassenger(request.accompanyingPassengerId(), request.passengerType(), flight);

        Passenger passengerEntity = mapper.toEntity(flight, person, booking, accompanyingPassenger,
                request.ticketNumber(), request.passengerType(), request.cabinClass());

        try {
            Passenger passenger = passengerRepository.saveAndFlush(passengerEntity);
            return mapper.toResponse(passenger);
        } catch (DataIntegrityViolationException e) {
            throw new PassengerAlreadyExistsException();
        }

    }

    @Nullable
    private Passenger resolveAccompanyingPassenger(UUID accompanyingPassengerId, PassengerType passengerType, Flight flight) {
        if (!requiresAccompanyingPassenger(passengerType)) {
            return null;
        }
        Passenger accompanyingPassenger = getAccompanyingPassengerOrThrow(accompanyingPassengerId);
        assertAccompanyingPassengerIsFromTheSameFlight(accompanyingPassenger, flight);
        return accompanyingPassenger;
    }

    private void assertAccompanyingPassengerIsFromTheSameFlight(Passenger accompanyingPassenger, Flight flight){
        if(!accompanyingPassenger.getFlight().getPublicId().equals(flight.getPublicId())){
            throw new AccompanyingPassengerFlightMismatchException(accompanyingPassenger.getPublicId());
        }
    }


    private boolean requiresAccompanyingPassenger(PassengerType passengerType) {
        return passengerType == PassengerType.INF;
    }

    private Passenger getAccompanyingPassengerOrThrow(UUID publicId) {
        Optional<Passenger> accompanyingPassenger = passengerRepository.findByPublicId(publicId);
        if (accompanyingPassenger.isEmpty()) {
            throw new AccompanyingPassengerNotFoundException(publicId);
        }
        return accompanyingPassenger.get();

    }

    private void assertPersonAge(Person person, PassengerType passengerType, Flight flight) {
        int passengerAge = Period.between(person.getDateOfBirth(), flight.getScheduledDepartureDate()).getYears();

        if (!passengerType.matchesAge(passengerAge)) {
            throw new PassengerAgeMismatchException(person.getPublicId(), passengerType);
        }

    }

    /**
     * Loads a person and checks that their age on the departure date matches the passenger type.
     *
     * @throws PersonNotFoundException       if the person does not exist
     * @throws PassengerAgeMismatchException if the age does not match the type
     */
    private Person getPersonAndAssertAgeOrThrow(UUID publicId, PassengerType passengerType, Flight flight) {
        Person person = personService.getPersonOrThrow(publicId);
        assertPersonAge(person, passengerType, flight);
        return person;
    }


}
