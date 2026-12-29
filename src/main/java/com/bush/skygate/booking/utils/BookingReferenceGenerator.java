package com.bush.skygate.booking.utils;

/**
 * Generates booking references shown to customers.
 */
public interface BookingReferenceGenerator {
    /**
     * Generates a new booking reference.
     *
     * @return a reference string; uniqueness is not guaranteed and must be enforced by the caller
     */
    String generate();
}
