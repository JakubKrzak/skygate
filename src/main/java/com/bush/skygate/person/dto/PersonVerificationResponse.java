package com.bush.skygate.person.dto;

import com.bush.skygate.person.DocumentNumber;
import com.bush.skygate.person.DocumentType;
import com.bush.skygate.person.Gender;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Personal and travel document data used to verify a passenger's identity.
 * <p>
 * Contains the decrypted document number, so it must only be returned to authorized operators.
 * {@link #toString()} exposes the public id only.
 *
 * @param documentNumber the decrypted (plain text) document number
 */
public record PersonVerificationResponse(
        UUID publicId,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Gender gender,
        String nationality,
        DocumentType documentType,
        String documentIssuingCountry,
        LocalDate documentExpiryDate,
        String documentNumber
) {
    @Override
    public String toString(){
        return "PersonVerificationResponse[publicId=%s]".formatted(publicId);
    }
}
