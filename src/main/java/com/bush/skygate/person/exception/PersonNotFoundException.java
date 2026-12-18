package com.bush.skygate.person.exception;

import com.bush.skygate.common.error.ResourceNotFoundException;

import java.util.UUID;

/**
 * Thrown when no person exists for the given public id.
 */
public class PersonNotFoundException extends ResourceNotFoundException {
    public PersonNotFoundException(UUID publicId) {
        super("Person with public id = %s not found".formatted(publicId));
    }
}
