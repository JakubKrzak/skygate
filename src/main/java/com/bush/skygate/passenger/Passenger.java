package com.bush.skygate.passenger;

import com.bush.skygate.booking.Booking;
import com.bush.skygate.common.BaseEntity;
import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;
import com.bush.skygate.flight.Flight;
import com.bush.skygate.person.Person;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Objects;

/**
 * A person travelling on a specific flight under a booking.
 * <p>
 * Links a {@link Person} to a {@link Flight} and a {@link Booking}, and carries the ticket number,
 * passenger type and cabin class. An infant must be linked to an adult.
 */
@Getter
@Entity
@Table(name = "passenger")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Passenger extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accompanying_passenger_id")
    private Passenger accompanyingPassenger;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "ticket_number", nullable = false,
            unique = true, length = 13, updatable = false)
    private String ticketNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private PassengerStatus status = PassengerStatus.BOOKED;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "passenger_type", length = 3,
            nullable = false)
    private PassengerType passengerType = PassengerType.ADT;



    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "cabin_class", nullable = false, length = 1)
    private CabinClass cabinClass = CabinClass.ECONOMY;

    /**
     * Creates a passenger and enforces the infant rule.
     *
     * @param ticketNumber          13-digit ticket number, unique across all passengers
     * @param accompanyingPassenger the adult travelling with an infant; may be {@code null} for other types
     * @throws BusinessRuleException with {@code INFANT_REQUIRES_ADULT} if the type is {@code INF}
     *                               and the accompanying passenger is missing or not an adult
     */
    public Passenger(Flight flight,
                     Person person,
                     Booking booking,
                     String ticketNumber,
                     PassengerType passengerType,
                     Passenger accompanyingPassenger,
                     CabinClass cabinClass){
        this.flight = flight;
        this.person = person;
        this.booking = booking;
        this.ticketNumber = ticketNumber;
        this.passengerType = Objects.requireNonNull(passengerType, "passengerType is null");
        this.cabinClass = Objects.requireNonNull(cabinClass, "cabinClass is null");

        if(passengerType == PassengerType.INF){
           if(accompanyingPassenger == null || accompanyingPassenger.getPassengerType() != PassengerType.ADT){
               throw new BusinessRuleException(ErrorCode.INFANT_REQUIRES_ADULT, "infant must be accompanied with an adult");
           }
        }
        this.accompanyingPassenger = accompanyingPassenger;
    }

}
