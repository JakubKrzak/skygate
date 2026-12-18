package com.bush.skygate.passenger.exception;

import com.bush.skygate.common.error.ResourceAlreadyExistsException;

/**
 * Thrown when a passenger with the same unique data, e.g. ticket number, already exists.
 */
public class PassengerAlreadyExistsException extends ResourceAlreadyExistsException {
    public PassengerAlreadyExistsException() {
        super("Passenger already exists");
    }
}
