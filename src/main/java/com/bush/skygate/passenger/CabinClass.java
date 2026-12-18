package com.bush.skygate.passenger;

import jakarta.persistence.EnumeratedValue;

/**
 * Cabin class, stored in the database as its single-letter airline code.
 */
public enum CabinClass {
    ECONOMY("Y"),
    PREMIUM_ECONOMY("W"),
    BUSINESS("C"),
    FIRST("F");

    @EnumeratedValue
    private final String value;

    CabinClass(String value){
        this.value = value;
    }

    public String getValue(){
        return value;
    }
}
