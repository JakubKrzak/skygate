package com.bush.skygate.passenger;

import org.springframework.data.jpa.repository.JpaRepository;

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

}
