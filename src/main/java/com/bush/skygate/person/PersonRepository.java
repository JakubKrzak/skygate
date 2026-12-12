package com.bush.skygate.person;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PersonRepository extends JpaRepository<Person, Long> {
    Optional<Person> findByPublicId(UUID publicId);
}
