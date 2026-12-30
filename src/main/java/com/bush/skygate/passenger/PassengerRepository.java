package com.bush.skygate.passenger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

/**
 * Data access for {@link Passenger}.
 */
public interface PassengerRepository extends JpaRepository<Passenger, Long> {
    /**
     * Finds a passenger by its externally visible UUID.
     */
    Optional<Passenger> findByPublicId(UUID publicId);

    /**
     * Finds a passenger by its public id and loads the flight, booking, person and accompanying
     * passenger in the same query. The accompanying passenger is left joined because it is optional.
     */
    @Query("""
           SELECT p FROM Passenger p
           JOIN FETCH p.flight
           JOIN FETCH p.booking
           JOIN FETCH p.person
           LEFT JOIN FETCH p.accompanyingPassenger
           WHERE p.publicId = :publicId
           """)
    Optional<Passenger> findDetailByPublicId(@Param("publicId") UUID publicId);
}
