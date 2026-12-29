package com.bush.skygate.person.exception;

/**
 * Thrown when a document number does not match the allowed format.
 */
public class InvalidDocumentNumberException extends IllegalArgumentException {
    public InvalidDocumentNumberException() {
        super("Document number must contain 1-20 letters or digits (spaces and dashes are ignored)");
    }
}
