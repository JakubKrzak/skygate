package com.bush.skygate.person.exception;

public class InvalidDocumentNumberException extends IllegalArgumentException {
    public InvalidDocumentNumberException() {
        super("Document number must contain 1-20 letters or digits (spaces and dashes are ignored)");
    }
}
