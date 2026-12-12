package com.bush.skygate.person.exception;

import com.bush.skygate.common.error.ResourceAlreadyExistsException;

/**
 * A person with the same document number is already registered.
 */
public class PersonAlreadyExistsException extends ResourceAlreadyExistsException {
    public PersonAlreadyExistsException() {
        super("Person already exists");
    }
}
