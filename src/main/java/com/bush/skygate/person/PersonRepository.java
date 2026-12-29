package com.bush.skygate.person;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Data access for {@link Person}.
 */
public interface PersonRepository extends JpaRepository<Person, Long> {
    /**
     * Finds a person by its externally visible UUID.
     */
    Optional<Person> findByPublicId(UUID publicId);
}
