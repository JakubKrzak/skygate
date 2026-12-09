package com.bush.skygate.person.exception;

public class InvalidDocumentNumber extends IllegalArgumentException {
    public InvalidDocumentNumber() {
        super("Document number must contain 1-20 letters or digits (spaces and dashes are ignored)");
    }
}
