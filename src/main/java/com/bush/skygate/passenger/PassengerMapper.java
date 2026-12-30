package com.bush.skygate.passenger;

import com.bush.skygate.booking.Booking;
import com.bush.skygate.flight.Flight;
import com.bush.skygate.passenger.dto.PassengerCreateResponse;
import com.bush.skygate.passenger.dto.PassengerDetailResponse;
import com.bush.skygate.person.Person;
import org.jspecify.annotations.Nullable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;


/**
 * Maps between {@link Passenger} and its DTOs. Related entities are loaded by the service, not here.
 */
@Mapper(componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PassengerMapper{
    /**
     * Builds a new passenger from already loaded entities and request values.
     *
     * @param accompanyingPassenger the adult traveling with an infant, or {@code null}
     */
    @Mapping(target = "flight", source = "flight")
    @Mapping(target="person", source = "person")
    @Mapping(target="booking", source = "booking")
    @Mapping(target="ticketNumber", source = "ticketNumber")
    @Mapping(target="passengerType", source = "passengerType")
    @Mapping(target="cabinClass", source = "cabinClass")
    @Mapping(target="accompanyingPassenger", source = "accompanyingPassenger")
    Passenger toEntity(Flight flight,
                       Person person,
                       Booking booking,
                       @Nullable Passenger accompanyingPassenger,
                       String ticketNumber,
                       PassengerType passengerType,
                       CabinClass cabinClass);

    /**
     * Builds the response; related entities are exposed by their public ids.
     */
    @Mapping(target = "flightId", source = "flight.publicId")
    @Mapping(target="personId", source= "person.publicId")
    @Mapping(target="bookingId", source="booking.publicId")
    @Mapping(target = "accompanyingPassenger", source="accompanyingPassenger.publicId")
    PassengerCreateResponse toResponse(Passenger passenger);

    /**
     * Builds the detail response; the person, flight and booking are mapped to nested summaries,
     * so these relations must be loaded.
     */
    PassengerDetailResponse toDetailResponse(Passenger passenger);
}
