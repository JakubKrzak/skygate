package com.bush.skygate.person;

import jakarta.persistence.EnumeratedValue;

/**
 * Type of travel document, stored in the database as a single-letter code.
 */
public enum DocumentType {
    PASSPORT("P"),
    ID_CARD("I");

    @EnumeratedValue
    private final String code;

    DocumentType(String code){
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}